package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.coupon.domain.CeCoupon;
import com.campuseats.business.coupon.service.CouponService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/campus/coupon")
public class CampusCouponController extends BaseController {

    @Autowired
    private CouponService couponService;

    @PreAuthorize("@ss.hasPermi('campus:coupon:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeCoupon coupon) {
        startPage();
        LambdaQueryWrapper<CeCoupon> qw = new LambdaQueryWrapper<>();
        qw.eq(CeCoupon::getDelFlag, "0");
        qw.like(StringUtils.isNotEmpty(coupon.getName()), CeCoupon::getName, coupon.getName());
        qw.eq(StringUtils.isNotEmpty(coupon.getType()), CeCoupon::getType, coupon.getType());
        qw.eq(StringUtils.isNotEmpty(coupon.getStatus()), CeCoupon::getStatus, coupon.getStatus());
        qw.orderByDesc(CeCoupon::getCreateTime);
        List<CeCoupon> list = couponService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:coupon:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(couponService.getById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:coupon:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeCoupon coupon) {
        return toAjax(couponService.addCoupon(coupon));
    }

    @PreAuthorize("@ss.hasPermi('campus:coupon:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeCoupon coupon) {
        return toAjax(couponService.updateCoupon(coupon));
    }

    @PreAuthorize("@ss.hasPermi('campus:coupon:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(couponService.deleteByIds(ids));
    }
}
