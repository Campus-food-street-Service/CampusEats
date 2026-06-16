package com.campuseats.business.shop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ce_product")
public class CeProduct {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private Long menuGroupId;

    private Long productTypeId;

    private String name;

    private String image;

    private String description;

    private BigDecimal price;

    private Integer status;

    private String specs;

    private Integer sort;

    private Integer monthlySales;

    private String extra;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
