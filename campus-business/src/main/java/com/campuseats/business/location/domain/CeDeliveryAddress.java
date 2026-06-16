package com.campuseats.business.location.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收货地址表 ce_delivery_address
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ce_delivery_address")
public class CeDeliveryAddress {

    /** 地址ID */
    @TableId(type = IdType.AUTO)
    private Long addressId;

    /** 用户ID */
    private Long userId;

    /** 校区ID */
    private Long campusId;

    /** 楼栋ID */
    private Long buildingId;

    /** 房间号 */
    private String roomNumber;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String contactPhone;

    /** 是否默认地址（0否 1是） */
    private String isDefault;

    /** 删除标志（0代表存在 2代表删除） */
    @TableLogic
    private String delFlag;

    /** 创建者 */
    @TableField("create_by")
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private Date createTime;

    /** 更新者 */
    @TableField("update_by")
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("update_time")
    private Date updateTime;

    /** 备注 */
    private String remark;
}
