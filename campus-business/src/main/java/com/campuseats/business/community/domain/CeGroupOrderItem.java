package com.campuseats.business.community.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ce_group_order_item")
public class CeGroupOrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupOrderId;

    private Long userId;

    private String userName;

    private Long productId;
    private String productName;
    private String productImage;
    private Long skuId;
    private String skuName;
    private String specCombination;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;

    @TableField("order_id")
    private Long orderId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
