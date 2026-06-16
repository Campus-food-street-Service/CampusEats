package com.campuseats.business.coupon.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.coupon.domain.CeCoupon;
import com.campuseats.business.coupon.domain.CeUserCoupon;
import com.campuseats.business.coupon.mapper.CeCouponMapper;
import com.campuseats.business.coupon.mapper.CeUserCouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CouponService extends ServiceImpl<CeCouponMapper, CeCoupon> {

    @Autowired
    private CeUserCouponMapper userCouponMapper;

    public Page<CeCoupon> pageList(Integer pageNum, Integer pageSize, String name, String type, String status) {
        LambdaQueryWrapper<CeCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeCoupon::getDelFlag, "0");
        if (name != null && !name.isEmpty()) {
            wrapper.like(CeCoupon::getName, name);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(CeCoupon::getType, type);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CeCoupon::getStatus, status);
        }
        wrapper.orderByDesc(CeCoupon::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addCoupon(CeCoupon coupon) {
        coupon.setDelFlag("0");
        if (coupon.getStatus() == null) {
            coupon.setStatus("1");
        }
        coupon.setRemainingQuantity(coupon.getTotalQuantity());
        coupon.setCreateTime(LocalDateTime.now());
        return save(coupon);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateCoupon(CeCoupon coupon) {
        CeCoupon existing = getById(coupon.getId());
        if (existing == null) {
            return false;
        }
        if (coupon.getTotalQuantity() != null
                && !coupon.getTotalQuantity().equals(existing.getTotalQuantity())) {
            int delta = coupon.getTotalQuantity() - existing.getTotalQuantity();
            int newRemaining = existing.getRemainingQuantity() + delta;
            coupon.setRemainingQuantity(Math.max(newRemaining, 0));
        }
        coupon.setUpdateTime(LocalDateTime.now());
        return updateById(coupon);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(Long[] ids) {
        for (Long id : ids) {
            CeCoupon coupon = new CeCoupon();
            coupon.setId(id);
            coupon.setDelFlag("2");
            coupon.setUpdateTime(LocalDateTime.now());
            updateById(coupon);
        }
        return true;
    }

    public List<CeCoupon> getAvailableCoupons() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<CeCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeCoupon::getDelFlag, "0")
                .eq(CeCoupon::getStatus, "1")
                .gt(CeCoupon::getRemainingQuantity, 0)
                .le(CeCoupon::getStartTime, now)
                .ge(CeCoupon::getEndTime, now);
        return list(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public CeUserCoupon claimCoupon(Long userId, Long couponId) {
        LocalDateTime now = LocalDateTime.now();
        CeCoupon coupon = getById(couponId);
        if (coupon == null || "2".equals(coupon.getDelFlag())) {
            throw new RuntimeException("优惠券不存在");
        }
        if (!"1".equals(coupon.getStatus())) {
            throw new RuntimeException("优惠券已停用");
        }
        if (coupon.getRemainingQuantity() <= 0) {
            throw new RuntimeException("优惠券已领完");
        }
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new RuntimeException("优惠券尚未开始发放");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            throw new RuntimeException("优惠券已过期");
        }

        LambdaQueryWrapper<CeUserCoupon> userCouponWrapper = new LambdaQueryWrapper<>();
        userCouponWrapper.eq(CeUserCoupon::getUserId, userId)
                .eq(CeUserCoupon::getCouponId, couponId);
        if (userCouponMapper.selectCount(userCouponWrapper) > 0) {
            throw new RuntimeException("已领取过该优惠券");
        }

        coupon.setRemainingQuantity(coupon.getRemainingQuantity() - 1);
        updateById(coupon);

        CeUserCoupon userCoupon = new CeUserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus("1");
        userCoupon.setReceiveTime(now);
        userCoupon.setCreateTime(now);
        userCouponMapper.insert(userCoupon);

        userCoupon.setCouponName(coupon.getName());
        userCoupon.setCouponType(coupon.getType());
        userCoupon.setCouponDiscountValue(coupon.getDiscountValue());
        userCoupon.setCouponMinAmount(coupon.getMinAmount());
        userCoupon.setCouponEndTime(coupon.getEndTime());

        return userCoupon;
    }

    public List<CeUserCoupon> getUserCoupons(Long userId, String status) {
        LambdaQueryWrapper<CeUserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeUserCoupon::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CeUserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(CeUserCoupon::getCreateTime);
        List<CeUserCoupon> list = userCouponMapper.selectList(wrapper);
        for (CeUserCoupon uc : list) {
            CeCoupon coupon = getById(uc.getCouponId());
            if (coupon != null) {
                uc.setCouponName(coupon.getName());
                uc.setCouponType(coupon.getType());
                uc.setCouponDiscountValue(coupon.getDiscountValue());
                uc.setCouponMinAmount(coupon.getMinAmount());
                uc.setCouponEndTime(coupon.getEndTime());
            }
        }
        return list;
    }

    public BigDecimal verifyCoupon(Long userId, Long userCouponId, BigDecimal orderAmount) {
        CeUserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || !userCoupon.getUserId().equals(userId)) {
            throw new RuntimeException("优惠券不存在");
        }
        if (!"1".equals(userCoupon.getStatus())) {
            throw new RuntimeException("优惠券不可用");
        }

        CeCoupon coupon = getById(userCoupon.getCouponId());
        if (coupon == null || "2".equals(coupon.getDelFlag())) {
            throw new RuntimeException("优惠券已失效");
        }
        if (!"1".equals(coupon.getStatus())) {
            throw new RuntimeException("优惠券已停用");
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            userCoupon.setStatus("3");
            userCoupon.setUpdateTime(now);
            userCouponMapper.updateById(userCoupon);
            throw new RuntimeException("优惠券已过期");
        }

        return calculateDiscount(coupon, orderAmount);
    }

    private BigDecimal calculateDiscount(CeCoupon coupon, BigDecimal orderAmount) {
        String type = coupon.getType();
        BigDecimal discountValue = coupon.getDiscountValue();
        BigDecimal minAmount = coupon.getMinAmount() != null ? coupon.getMinAmount() : BigDecimal.ZERO;

        switch (type) {
            case "NO_THRESHOLD":
                return discountValue;
            case "FULL_REDUCTION":
                if (orderAmount.compareTo(minAmount) < 0) {
                    throw new RuntimeException("未达到满减门槛（满" + minAmount + "元可用）");
                }
                return discountValue;
            case "DISCOUNT":
                if (minAmount.compareTo(BigDecimal.ZERO) > 0
                        && orderAmount.compareTo(minAmount) < 0) {
                    throw new RuntimeException("未达到使用门槛（满" + minAmount + "元可用）");
                }
                BigDecimal discountRate = discountValue.divide(new BigDecimal("10"), 2, RoundingMode.HALF_UP);
                BigDecimal discount = orderAmount.multiply(
                        new BigDecimal("1").subtract(discountRate));
                return discount.setScale(2, RoundingMode.HALF_UP);
            default:
                throw new RuntimeException("不支持的优惠券类型: " + type);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void useCoupon(Long userId, Long userCouponId) {
        CeUserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null || !userCoupon.getUserId().equals(userId)) {
            throw new RuntimeException("优惠券不存在");
        }
        if (!"1".equals(userCoupon.getStatus())) {
            throw new RuntimeException("优惠券不可用");
        }
        userCoupon.setStatus("2");
        userCoupon.setUseTime(LocalDateTime.now());
        userCoupon.setUpdateTime(LocalDateTime.now());
        userCouponMapper.updateById(userCoupon);
    }
}
