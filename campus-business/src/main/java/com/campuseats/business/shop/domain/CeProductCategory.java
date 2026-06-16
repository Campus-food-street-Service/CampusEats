package com.campuseats.business.shop.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ce_product_category")
public class CeProductCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private String name;

    private Integer sort;

    private String icon;

    private String extra;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
