package com.ruoyi.web.controller.student;

import com.campuseats.business.coupon.domain.CeCoupon;
import com.campuseats.business.coupon.domain.CeUserCoupon;
import com.campuseats.business.coupon.service.CouponService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupon")
public class CouponController extends BaseController {

    @Autowired
    private CouponService couponService;

    @GetMapping("/available")
    public AjaxResult available() {
        List<CeCoupon> list = couponService.getAvailableCoupons();
        return success(list);
    }

    @GetMapping("/my")
    public AjaxResult my(@RequestParam(required = false) String status) {
        List<CeUserCoupon> list = couponService.getUserCoupons(SecurityUtils.getUserId(), status);
        return success(list);
    }

    @PostMapping("/{couponId}/claim")
    public AjaxResult claim(@PathVariable Long couponId) {
        try {
            CeUserCoupon userCoupon = couponService.claimCoupon(SecurityUtils.getUserId(), couponId);
            return success(userCoupon);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public AjaxResult verify(@RequestBody Map<String, Object> params) {
        Long userCouponId = params.get("userCouponId") != null
                ? Long.valueOf(params.get("userCouponId").toString()) : null;
        BigDecimal orderAmount = params.get("orderAmount") != null
                ? new BigDecimal(params.get("orderAmount").toString()) : null;

        if (userCouponId == null || orderAmount == null) {
            return error("参数不完整");
        }

        try {
            BigDecimal discount = couponService.verifyCoupon(
                    SecurityUtils.getUserId(), userCouponId, orderAmount);
            return success().put("discount", discount);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }
}
