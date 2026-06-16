package com.campuseats.business.menugroup.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ce_menu_group")
public class CeMenuGroup {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private String name;

    private Integer sort;

    private String icon;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
