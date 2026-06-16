package com.ruoyi.web.controller.student;

import com.campuseats.business.community.domain.CeComment;
import com.campuseats.business.community.service.CommentService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student/community")
public class PostCommentController extends BaseController {

    private final CommentService commentService;

    public PostCommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/post/{id}/comments")
    public AjaxResult listComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<CeComment> comments = commentService.getCommentsByPost(id, pageNum, pageSize);
        Long total = commentService.countCommentsByPost(id);
        return AjaxResult.success(new PageResponse<>(comments, total));
    }

    @PostMapping("/post/{id}/comment")
    public AjaxResult createComment(@PathVariable Long id, @RequestBody CommentCreateRequest request) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error("请先登录");
        }
        try {
            CeComment comment = commentService.createComment(
                    id, userId,
                    request.getContent(),
                    request.getParentId(),
                    request.getReplyToUserId()
            );
            return AjaxResult.success(comment);
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @DeleteMapping("/comment/{id}")
    public AjaxResult deleteComment(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error("请先登录");
        }
        boolean isAdmin = SecurityUtils.isAdmin();
        try {
            boolean deleted = commentService.deleteComment(id, userId, isAdmin);
            return deleted ? AjaxResult.success("删除成功") : AjaxResult.error("评论不存在");
        } catch (SecurityException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    public static class CommentCreateRequest {
        private String content;
        private Long parentId;
        private Long replyToUserId;

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public Long getParentId() {
            return parentId;
        }

        public void setParentId(Long parentId) {
            this.parentId = parentId;
        }

        public Long getReplyToUserId() {
            return replyToUserId;
        }

        public void setReplyToUserId(Long replyToUserId) {
            this.replyToUserId = replyToUserId;
        }
    }

    public static class PageResponse<T> {
        private List<T> list;
        private Long total;

        public PageResponse() {
        }

        public PageResponse(List<T> list, Long total) {
            this.list = list;
            this.total = total;
        }

        public List<T> getList() {
            return list;
        }

        public void setList(List<T> list) {
            this.list = list;
        }

        public Long getTotal() {
            return total;
        }

        public void setTotal(Long total) {
            this.total = total;
        }
    }
}
