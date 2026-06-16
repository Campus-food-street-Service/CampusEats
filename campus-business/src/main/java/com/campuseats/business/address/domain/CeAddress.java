package com.campuseats.business.address.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户地址表 address
 */
@Data
@TableName("ce_address")
public class CeAddress {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 楼栋ID */
    private Long buildingId;

    /** 详细地址 */
    private String detail;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String phone;

    /** 是否默认地址 */
    private Boolean isDefault;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
