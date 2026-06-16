package com.campuseats.business.community.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

@Data
@TableName("ce_group_order_member")
public class CeGroupOrderMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupOrderId;

    private Long userId;

    private String userName;

    private Integer isCreator;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private List<CeGroupOrderItem> items;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private BigDecimal itemAmount;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private BigDecimal deliveryFeeShare;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private BigDecimal payAmount;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Long orderId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime joinTime;
}
