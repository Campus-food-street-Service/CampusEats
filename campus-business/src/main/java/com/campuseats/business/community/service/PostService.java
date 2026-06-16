package com.campuseats.business.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.community.domain.CeCommunityPost;
import com.campuseats.business.community.domain.CeCommunityPostLike;
import com.campuseats.business.community.mapper.CeCommunityPostLikeMapper;
import com.campuseats.business.community.mapper.CeCommunityPostMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService extends ServiceImpl<CeCommunityPostMapper, CeCommunityPost> {

    private static final int MAX_IMAGES = 9;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final CeCommunityPostLikeMapper postLikeMapper;

    public PostService(CeCommunityPostLikeMapper postLikeMapper) {
        this.postLikeMapper = postLikeMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public CeCommunityPost createPost(Long userId, String content, String images) {
        if (images != null && !images.isEmpty()) {
            try {
                List<String> imageList = objectMapper.readValue(images, new TypeReference<List<String>>() {});
                if (imageList.size() > MAX_IMAGES) {
                    throw new IllegalArgumentException("图片最多" + MAX_IMAGES + "张");
                }
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalArgumentException("图片格式不正确");
            }
        }

        CeCommunityPost post = new CeCommunityPost();
        post.setUserId(userId);
        post.setContent(content);
        post.setImages(images);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setStatus("PUBLISHED");
        post.setDelFlag("0");
        post.setCreateTime(LocalDateTime.now());
        save(post);
        return post;
    }

    public List<CeCommunityPost> getFeedHot(Integer pageNum, Integer pageSize, Long currentUserId) {
        int offset = (pageNum - 1) * pageSize;
        List<CeCommunityPost> posts = baseMapper.selectFeedHot(offset, pageSize);
        fillLikedStatus(posts, currentUserId);
        return posts;
    }

    public List<CeCommunityPost> getFeed(Integer pageNum, Integer pageSize, Long currentUserId) {
        int offset = (pageNum - 1) * pageSize;
        List<CeCommunityPost> posts = baseMapper.selectFeed(offset, pageSize);

        fillLikedStatus(posts, currentUserId);
        return posts;
    }

    private void fillLikedStatus(List<CeCommunityPost> posts, Long currentUserId) {
        if (currentUserId != null && !posts.isEmpty()) {
            Set<Long> postIds = posts.stream().map(CeCommunityPost::getId).collect(Collectors.toSet());
            String postIdsStr = postIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            List<Long> likedPostIds = postLikeMapper.selectLikedPostIds(currentUserId, postIdsStr);
            Set<Long> likedSet = likedPostIds != null ? Set.copyOf(likedPostIds) : Collections.emptySet();
            for (CeCommunityPost post : posts) {
                post.setLiked(likedSet.contains(post.getId()));
            }
        } else {
            for (CeCommunityPost post : posts) {
                post.setLiked(false);
            }
        }
    }

    public Long countFeed() {
        return baseMapper.countFeed();
    }

    public CeCommunityPost getPostDetail(Long postId, Long currentUserId) {
        CeCommunityPost post = getById(postId);
        if (post == null || !"PUBLISHED".equals(post.getStatus()) || "2".equals(post.getDelFlag())) {
            return null;
        }
        baseMapper.incrementViewCount(postId);
        post.setViewCount(post.getViewCount() != null ? post.getViewCount() + 1 : 1);

        if (currentUserId != null) {
            int exists = postLikeMapper.existsLike(postId, currentUserId);
            post.setLiked(exists > 0);
        } else {
            post.setLiked(false);
        }
        return post;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deletePost(Long postId, Long userId, boolean isAdmin) {
        CeCommunityPost post = getById(postId);
        if (post == null) {
            return false;
        }
        if (!isAdmin && !post.getUserId().equals(userId)) {
            throw new SecurityException("只能删除自己的帖子");
        }
        return baseMapper.softDeleteById(postId) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean likePost(Long postId, Long userId) {
        int exists = postLikeMapper.existsLike(postId, userId);
        if (exists > 0) {
            return true;
        }

        CeCommunityPostLike like = new CeCommunityPostLike();
        like.setPostId(postId);
        like.setUserId(userId);
        like.setCreateTime(LocalDateTime.now());
        postLikeMapper.insert(like);

        baseMapper.incrementLikeCount(postId);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean unlikePost(Long postId, Long userId) {
        LambdaQueryWrapper<CeCommunityPostLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeCommunityPostLike::getPostId, postId)
               .eq(CeCommunityPostLike::getUserId, userId);
        int deleted = postLikeMapper.delete(wrapper);

        if (deleted > 0) {
            baseMapper.decrementLikeCount(postId);
        }
        return true;
    }
}
