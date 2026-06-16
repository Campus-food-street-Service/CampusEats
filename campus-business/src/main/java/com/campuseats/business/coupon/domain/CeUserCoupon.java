package com.campuseats.business.coupon.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券（领取记录）
 */
@Data
@TableName("ce_user_coupon")
public class CeUserCoupon {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 优惠券ID */
    @TableField("coupon_id")
    private Long couponId;

    /** 状态(1=未使用, 2=已使用, 3=已过期) */
    private String status;

    /** 领取时间 */
    @TableField("receive_time")
    private LocalDateTime receiveTime;

    /** 使用时间 */
    @TableField("use_time")
    private LocalDateTime useTime;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /** 优惠券名称（虚拟字段） */
    @TableField(exist = false)
    private String couponName;

    /** 券类型（虚拟字段） */
    @TableField(exist = false)
    private String couponType;

    /** 优惠值（虚拟字段） */
    @TableField(exist = false)
    private BigDecimal couponDiscountValue;

    /** 最低消费（虚拟字段） */
    @TableField(exist = false)
    private BigDecimal couponMinAmount;

    /** 有效期结束（虚拟字段） */
    @TableField(exist = false)
    private LocalDateTime couponEndTime;
}
