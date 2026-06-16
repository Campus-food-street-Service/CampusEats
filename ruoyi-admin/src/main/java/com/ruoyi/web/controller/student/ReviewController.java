package com.ruoyi.web.controller.student;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campuseats.business.common.dto.ReviewCreateRequest;
import com.campuseats.business.common.dto.ReviewResponse;
import com.campuseats.business.review.service.CeReviewService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/review")
public class ReviewController extends BaseController {

    @Autowired
    private CeReviewService reviewService;

    @PostMapping
    public AjaxResult submit(@RequestBody ReviewCreateRequest request) {
        Long userId = SecurityUtils.getUserId();
        ReviewResponse response = reviewService.submitReview(
                userId, request.getOrderId(), request.getRating(),
                request.getContent(), request.getImages());
        return AjaxResult.success(response);
    }

    @GetMapping("/order/{orderId}")
    public AjaxResult getByOrder(@PathVariable Long orderId) {
        Long userId = SecurityUtils.getUserId();
        ReviewResponse response = reviewService.getOrderReview(userId, orderId);
        return AjaxResult.success(response);
    }

    @GetMapping("/shop/{shopId}")
    public AjaxResult listByShop(@PathVariable Long shopId,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        Page<ReviewResponse> page = reviewService.listShopReviews(shopId, pageNum, pageSize);
        return AjaxResult.success(page);
    }

    @GetMapping("/list")
    public AjaxResult listMine(@RequestParam(defaultValue = "1") int pageNum,
                               @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = SecurityUtils.getUserId();
        Page<ReviewResponse> page = reviewService.listUserReviews(userId, pageNum, pageSize);
        return AjaxResult.success(page);
    }
}
