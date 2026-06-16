package com.campuseats.business.community.service;

import com.campuseats.business.community.domain.CeCommunityPostLike;
import com.campuseats.business.community.mapper.CeCommunityPostLikeMapper;
import com.campuseats.business.community.mapper.CeCommunityPostMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class RedisLikeService {

    private static final Logger log = LoggerFactory.getLogger(RedisLikeService.class);

    private static final String LIKE_KEY_PREFIX = "post:like:";
    private static final String LIKE_COUNT_PREFIX = "post:like:count:";
    private static final long TTL_HOURS = 24;

    private final StringRedisTemplate redisTemplate;
    private final CeCommunityPostMapper postMapper;
    private final CeCommunityPostLikeMapper postLikeMapper;

    public RedisLikeService(StringRedisTemplate redisTemplate,
                            CeCommunityPostMapper postMapper,
                            CeCommunityPostLikeMapper postLikeMapper) {
        this.redisTemplate = redisTemplate;
        this.postMapper = postMapper;
        this.postLikeMapper = postLikeMapper;
    }

    public boolean toggleLike(Long postId, Long userId) {
        String likeKey = LIKE_KEY_PREFIX + postId;
        String countKey = LIKE_COUNT_PREFIX + postId;
        String userIdStr = userId.toString();

        // 确保 count key 从数据库初始化（防止 increment 从 0 开始）
        ensureCountLoaded(postId);

        Boolean isMember = redisTemplate.opsForSet().isMember(likeKey, userIdStr);
        boolean dbLiked = postLikeMapper.existsLike(postId, userId) > 0;
        boolean wasLiked = Boolean.TRUE.equals(isMember) || dbLiked;

        if (wasLiked) {
            redisTemplate.opsForSet().remove(likeKey, userIdStr);
            redisTemplate.opsForValue().decrement(countKey);
            redisTemplate.expire(likeKey, TTL_HOURS, TimeUnit.HOURS);
            redisTemplate.expire(countKey, TTL_HOURS, TimeUnit.HOURS);
            syncUnlikeToDb(postId, userId);
            return false;
        } else {
            redisTemplate.opsForSet().add(likeKey, userIdStr);
            redisTemplate.opsForValue().increment(countKey);
            redisTemplate.expire(likeKey, TTL_HOURS, TimeUnit.HOURS);
            redisTemplate.expire(countKey, TTL_HOURS, TimeUnit.HOURS);
            syncLikeToDb(postId, userId);
            return true;
        }
    }

    private void ensureCountLoaded(Long postId) {
        String countKey = LIKE_COUNT_PREFIX + postId;
        if (redisTemplate.opsForValue().get(countKey) == null) {
            // 从 ce_community_post.like_count 读取（已包含历史数据）
            getLikeCount(postId);
        }
    }

    public boolean isLiked(Long postId, Long userId) {
        String likeKey = LIKE_KEY_PREFIX + postId;
        Boolean isMember = redisTemplate.opsForSet().isMember(likeKey, userId.toString());
        if (Boolean.TRUE.equals(isMember)) {
            return true;
        }
        return postLikeMapper.existsLike(postId, userId) > 0;
    }

    public int getLikeCount(Long postId) {
        String countKey = LIKE_COUNT_PREFIX + postId;
        String countStr = redisTemplate.opsForValue().get(countKey);
        if (countStr != null) {
            return Integer.parseInt(countStr);
        }
        // 从 ce_community_post.like_count 读（包含初始化数据）
        com.campuseats.business.community.domain.CeCommunityPost post = postMapper.selectById(postId);
        int dbCount = post != null && post.getLikeCount() != null ? post.getLikeCount() : 0;
        redisTemplate.opsForValue().set(countKey, String.valueOf(dbCount), TTL_HOURS, TimeUnit.HOURS);
        return dbCount;
    }

    public Set<Long> getLikedPostIds(List<Long> postIds, Long userId) {
        if (postIds == null || postIds.isEmpty()) {
            return Collections.emptySet();
        }
        String likeKeyPrefix = LIKE_KEY_PREFIX;
        return postIds.stream()
                .filter(postId -> isLiked(postId, userId))
                .collect(Collectors.toSet());
    }

    public void syncLikeCountToDb(Long postId) {
        String countKey = LIKE_COUNT_PREFIX + postId;
        String countStr = redisTemplate.opsForValue().get(countKey);
        if (countStr == null) {
            return;
        }
        long redisCount = Long.parseLong(countStr);
        long dbCount = postLikeMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CeCommunityPostLike>()
                        .eq(CeCommunityPostLike::getPostId, postId));
        long diff = redisCount - dbCount;
        if (diff > 0) {
            for (int i = 0; i < diff; i++) {
                postMapper.incrementLikeCount(postId);
            }
        } else if (diff < 0) {
            for (int i = 0; i < -diff; i++) {
                postMapper.decrementLikeCount(postId);
            }
        }
    }

    private void syncLikeToDb(Long postId, Long userId) {
        try {
            if (postLikeMapper.existsLike(postId, userId) > 0) {
                return;
            }
            CeCommunityPostLike like = new CeCommunityPostLike();
            like.setPostId(postId);
            like.setUserId(userId);
            like.setCreateTime(LocalDateTime.now());
            postLikeMapper.insert(like);
            postMapper.incrementLikeCount(postId);
        } catch (Exception e) {
            log.warn("syncLikeToDb failed: postId={}, userId={}", postId, userId, e);
        }

    }

    private void syncUnlikeToDb(Long postId, Long userId) {
        try {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CeCommunityPostLike> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(CeCommunityPostLike::getPostId, postId)
                   .eq(CeCommunityPostLike::getUserId, userId);
            int deleted = postLikeMapper.delete(wrapper);
            if (deleted > 0) {
                postMapper.decrementLikeCount(postId);
            }
        } catch (Exception e) {
            log.warn("syncUnlikeToDb failed: postId={}, userId={}", postId, userId, e);
        }
    }
}
