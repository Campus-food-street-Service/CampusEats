package com.campuseats.business.community.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.community.domain.CePostComment;
import com.campuseats.business.community.mapper.CePostCommentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PostCommentService extends ServiceImpl<CePostCommentMapper, CePostComment> {

    @Transactional(rollbackFor = Exception.class)
    public CePostComment createComment(Long postId, Long userId, String content, Long parentId, Long replyUserId) {
        CePostComment comment = new CePostComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setDelFlag("0");
        comment.setCreateTime(LocalDateTime.now());

        if (parentId != null) {
            CePostComment parent = getById(parentId);
            if (parent == null || !"0".equals(parent.getDelFlag())) {
                throw new IllegalArgumentException("回复的评论不存在");
            }
            if (parent.getParentId() != null) {
                parentId = parent.getParentId();
            }
            comment.setParentId(parentId);
            comment.setReplyUserId(replyUserId != null ? replyUserId : parent.getUserId());
        }

        save(comment);
        return getById(comment.getId());
    }

    public List<CePostComment> getCommentsByPostId(Long postId) {
        List<CePostComment> topComments = baseMapper.selectCommentsByPostId(postId);

        if (topComments.isEmpty()) {
            return topComments;
        }

        List<Long> parentIds = topComments.stream()
                .map(CePostComment::getId)
                .collect(Collectors.toList());

        List<CePostComment> replies = baseMapper.selectRepliesByParentIds(parentIds);

        Map<Long, List<CePostComment>> repliesMap = replies.stream()
                .collect(Collectors.groupingBy(CePostComment::getParentId));

        for (CePostComment top : topComments) {
            top.setReplies(repliesMap.getOrDefault(top.getId(), new ArrayList<>()));
        }

        return topComments;
    }

    public int countByPostId(Long postId) {
        return baseMapper.countByPostId(postId);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long commentId, Long userId, boolean isAdmin) {
        CePostComment comment = getById(commentId);
        if (comment == null) {
            return false;
        }
        if (!isAdmin && !comment.getUserId().equals(userId)) {
            throw new SecurityException("只能删除自己的评论");
        }
        return baseMapper.softDeleteById(commentId) > 0;
    }
}
