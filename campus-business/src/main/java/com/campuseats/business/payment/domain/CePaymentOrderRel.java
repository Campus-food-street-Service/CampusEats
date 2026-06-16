package com.campuseats.business.payment.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 支付单-订单关联表 ce_payment_order_rel
 */
@Data
@TableName("ce_payment_order_rel")
public class CePaymentOrderRel {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("payment_order_id")
    private Long paymentOrderId;

    @TableField("order_id")
    private Long orderId;
}
