package com.campuseats.business.shoptype.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ce_shop_type")
public class CeShopType {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String icon;

    private Integer sortOrder;

    private String status;

    private String delFlag;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
