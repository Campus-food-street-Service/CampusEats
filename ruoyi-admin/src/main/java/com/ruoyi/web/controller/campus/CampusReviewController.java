package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.review.domain.CeReview;
import com.campuseats.business.review.service.CeReviewService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/campus/review")
public class CampusReviewController extends BaseController {

    @Autowired
    private CeReviewService reviewService;

    @GetMapping("/list")
    public TableDataInfo list(
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) Integer rating) {
        startPage();
        LambdaQueryWrapper<CeReview> qw = new LambdaQueryWrapper<CeReview>()
                .orderByDesc(CeReview::getCreateTime);
        if (shopId != null) qw.eq(CeReview::getShopId, shopId);
        if (rating != null) qw.eq(CeReview::getRating, rating);
        List<CeReview> list = reviewService.list(qw);
        return getDataTable(list);
    }

    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        return toAjax(reviewService.removeById(id));
    }
}
