package com.campuseats.business.payment.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ce_refund_record")
public class CeRefundRecord {
    @TableId(value = "refund_id", type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private String refundNo;
    private String payMethod;
    private BigDecimal refundAmount;
    private String reason;
    private String refundStatus;
    private String mockFlag;
    private String outRefundNo;
    private String failReason;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
