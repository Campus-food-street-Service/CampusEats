package com.campuseats.business.coupon.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券
 */
@Data
@TableName("ce_coupon")
public class CeCoupon {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 优惠券名称 */
    private String name;

    /** 描述 */
    private String description;

    /**
     * 券类型: FULL_REDUCTION=满减, DISCOUNT=折扣, NO_THRESHOLD=无门槛
     */
    private String type;

    /** 优惠值（满减金额 / 折扣率 / 无门槛金额） */
    @TableField("discount_value")
    private BigDecimal discountValue;

    /** 最低消费金额（满减券必填） */
    @TableField("min_amount")
    private BigDecimal minAmount;

    /** 总发行量 */
    @TableField("total_quantity")
    private Integer totalQuantity;

    /** 剩余数量 */
    @TableField("remaining_quantity")
    private Integer remainingQuantity;

    /** 有效期开始 */
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /** 有效期结束 */
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /** 状态(0=停用, 1=启用) */
    private String status;

    /** 删除标志 */
    @TableField("del_flag")
    private String delFlag;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
