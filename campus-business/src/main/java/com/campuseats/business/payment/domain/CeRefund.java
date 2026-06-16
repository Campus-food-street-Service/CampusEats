package com.campuseats.business.payment.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 退款记录表 ce_refund
 */
@Data
@TableName("ce_refund")
public class CeRefund {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String orderNo;
    private Long paymentId;
    private String refundNo;
    private String thirdRefundNo;
    private String payMethod;
    private BigDecimal refundAmount;
    /** 退款状态：0处理中 1成功 2失败 */
    private String status;
    private String reason;
    private String failReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refundTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
