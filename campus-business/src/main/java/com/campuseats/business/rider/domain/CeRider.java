package com.campuseats.business.rider.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 骑手
 */
@Data
@TableName("ce_rider")
public class CeRider {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的系统用户ID（sys_user.id） */
    @TableField("user_id")
    private Long userId;

    /** 骑手真实姓名 */
    @TableField("real_name")
    private String realName;

    /** 手机号 */
    private String phone;

    /**
     * 骑手状态: 0=在线, 1=忙碌, 2=离线, 3=休息中
     */
    private String status;

    /** 当前位置纬度 */
    private Double latitude;

    /** 当前位置经度 */
    private Double longitude;

    /** 删除标志（0代表存在 2代表删除） */
    @TableField("del_flag")
    private String delFlag;

    /** 创建者 */
    @TableField("create_by")
    private String createBy;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新者 */
    @TableField("update_by")
    private String updateBy;

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /** 备注 */
    private String remark;
}
