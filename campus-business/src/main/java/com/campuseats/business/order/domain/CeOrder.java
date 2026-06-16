package com.campuseats.business.order.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单
 */
@Data
@TableName("ce_order")
public class CeOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("user_id")
    private Long userId;

    @TableField("shop_id")
    private Long shopId;

    @TableField("shop_name")
    private String shopName;

    @TableField("shop_logo")
    private String shopLogo;

    /** 地址快照字段 */
    @TableField("address_id")
    private Long addressId;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("delivery_address")
    private String deliveryAddress;

    /** 商品总金额 */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /** 实付金额 */
    @TableField("pay_amount")
    private BigDecimal payAmount;

    /** 配送费 */
    @TableField("delivery_fee")
    private BigDecimal deliveryFee;

    /** 优惠金额 */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /**
     * 订单状态: 0=待支付, 1=已支付, 2=商家接单, 3=配送中, 4=已完成, 5=已取消, 6=已退款
     */
    private String status;

    private String remark;

    @TableField("pay_time")
    private LocalDateTime payTime;

    @TableField("cancel_time")
    private LocalDateTime cancelTime;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
