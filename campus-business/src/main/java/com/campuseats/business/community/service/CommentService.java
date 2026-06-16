package com.campuseats.business.community.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.community.domain.CeComment;
import com.campuseats.business.community.mapper.CeCommentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentService extends ServiceImpl<CeCommentMapper, CeComment> {

    public CommentService() {
    }

    @Transactional(rollbackFor = Exception.class)
    public CeComment createComment(Long postId, Long userId, String content, Long parentId, Long replyToUserId) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        if (content.length() > 500) {
            throw new IllegalArgumentException("评论内容不能超过500字");
        }

        if (parentId != null) {
            CeComment parent = getById(parentId);
            if (parent == null || !"0".equals(parent.getDelFlag())) {
                throw new IllegalArgumentException("父评论不存在");
            }
            if (!parent.getPostId().equals(postId)) {
                throw new IllegalArgumentException("父评论不属于该帖子");
            }
            if (parent.getParentId() != null) {
                parentId = parent.getParentId();
            }
            if (replyToUserId == null) {
                replyToUserId = parent.getUserId();
            }
        }

        CeComment comment = new CeComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content.trim());
        comment.setParentId(parentId);
        comment.setReplyToUserId(replyToUserId);
        comment.setDelFlag("0");
        comment.setCreateTime(LocalDateTime.now());
        save(comment);
        return comment;
    }

    public List<CeComment> getCommentsByPost(Long postId, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<CeComment> topLevelComments = baseMapper.selectTopLevelComments(postId, offset, pageSize);

        if (!topLevelComments.isEmpty()) {
            List<Long> parentIds = topLevelComments.stream()
                    .map(CeComment::getId)
                    .collect(Collectors.toList());

            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CeComment> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.in(CeComment::getParentId, parentIds)
                   .eq(CeComment::getDelFlag, "0")
                   .orderByAsc(CeComment::getCreateTime);
            List<CeComment> allReplies = list(wrapper);

            Map<Long, List<CeComment>> repliesMap = allReplies.stream()
                    .collect(Collectors.groupingBy(CeComment::getParentId));

            for (CeComment comment : topLevelComments) {
                comment.setReplies(repliesMap.getOrDefault(comment.getId(), new ArrayList<>()));
            }
        }

        return topLevelComments;
    }

    public Long countCommentsByPost(Long postId) {
        return baseMapper.countTopLevelComments(postId);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long commentId, Long userId, boolean isAdmin) {
        CeComment comment = getById(commentId);
        if (comment == null || !"0".equals(comment.getDelFlag())) {
            return false;
        }
        if (!isAdmin && !comment.getUserId().equals(userId)) {
            throw new SecurityException("只能删除自己的评论");
        }
        return baseMapper.softDeleteById(commentId) > 0;
    }
}
