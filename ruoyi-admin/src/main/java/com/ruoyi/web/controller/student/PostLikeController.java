package com.ruoyi.web.controller.student;

import com.campuseats.business.community.service.RedisLikeService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student/community")
public class PostLikeController extends BaseController {

    private final RedisLikeService redisLikeService;

    public PostLikeController(RedisLikeService redisLikeService) {
        this.redisLikeService = redisLikeService;
    }

    @PostMapping("/post/{id}/like")
    public AjaxResult toggleLike(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error("请先登录");
        }
        boolean liked = redisLikeService.toggleLike(id, userId);
        return liked ? AjaxResult.success("点赞成功") : AjaxResult.success("取消点赞");
    }

    @GetMapping("/post/{id}/like/status")
    public AjaxResult likeStatus(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.success("未登录", false);
        }
        boolean liked = redisLikeService.isLiked(id, userId);
        return AjaxResult.success(String.valueOf(liked), liked);
    }

    @GetMapping("/post/{id}/like/count")
    public AjaxResult likeCount(@PathVariable Long id) {
        int count = redisLikeService.getLikeCount(id);
        return AjaxResult.success(count);
    }
}
