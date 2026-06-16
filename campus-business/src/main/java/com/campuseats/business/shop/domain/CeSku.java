package com.campuseats.business.shop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ce_sku")
public class CeSku {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;

    private String specValues;

    private BigDecimal price;

    private Integer stock;

    private String image;

    private String code;

    private Integer status;

    private String extra;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
