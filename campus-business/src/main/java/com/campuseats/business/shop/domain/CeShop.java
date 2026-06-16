package com.campuseats.business.shop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ce_shop")
public class CeShop {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String logo;

    private String cover;

    private String description;

    private String category;

    private Long shopTypeId;

    private String businessHours;

    private String phone;

    private String address;

    private Integer status;

    private String rejectReason;

    private BigDecimal deliveryFee;

    private BigDecimal minOrder;

    private String announcement;

    private String deliveryTime;

    private String extra;

    private BigDecimal avgRating;

    private Integer reviewCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
