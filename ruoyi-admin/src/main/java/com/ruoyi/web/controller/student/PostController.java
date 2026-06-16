package com.ruoyi.web.controller.student;

import com.campuseats.business.community.domain.CeCommunityPost;
import com.campuseats.business.community.service.PostService;
import com.campuseats.business.community.service.RedisLikeService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student/community")
public class PostController extends BaseController {

    private final PostService postService;
    private final RedisLikeService redisLikeService;

    public PostController(PostService postService, RedisLikeService redisLikeService) {
        this.postService = postService;
        this.redisLikeService = redisLikeService;
    }

    @PostMapping("/post")
    public AjaxResult createPost(@RequestBody PostCreateRequest request) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error("请先登录");
        }
        try {
            CeCommunityPost post = postService.createPost(userId, request.getContent(), request.getImages());
            return AjaxResult.success(post);
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @GetMapping("/feed")
    public TableDataInfo feed(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "latest") String sort) {
        Long currentUserId = SecurityUtils.getUserId();
        List<CeCommunityPost> posts = "hot".equals(sort)
                ? postService.getFeedHot(pageNum, pageSize, currentUserId)
                : postService.getFeed(pageNum, pageSize, currentUserId);

        // 点赞状态和计数统一从数据库读（PostService.fillLikedStatus已处理）

        Long total = postService.countFeed();
        TableDataInfo rspData = new TableDataInfo(posts, total);
        rspData.setCode(200);
        rspData.setMsg("查询成功");
        return rspData;
    }

    @GetMapping("/post/{id}")
    public AjaxResult getPostDetail(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getUserId();
        CeCommunityPost post = postService.getPostDetail(id, currentUserId);
        if (post == null) {
            return AjaxResult.error("帖子不存在");
        }
        // 点赞状态从数据库读（PostService.getPostDetail已处理）
        return AjaxResult.success(post);
    }

    @DeleteMapping("/post/{id}")
    public AjaxResult deletePost(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error("请先登录");
        }
        boolean isAdmin = SecurityUtils.isAdmin();
        try {
            boolean deleted = postService.deletePost(id, userId, isAdmin);
            return deleted ? AjaxResult.success("删除成功") : AjaxResult.error("帖子不存在");
        } catch (SecurityException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    public static class PostCreateRequest {
        private String content;
        private String images;

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getImages() {
            return images;
        }

        public void setImages(String images) {
            this.images = images;
        }
    }
}
