package com.campuseats.business.student.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 学生学号认证表 ce_student_auth
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ce_student_auth")
public class CeStudentAuth {

    /** 认证ID */
    @TableId(type = IdType.AUTO)
    private Long authId;

    /** 关联的系统用户ID（sys_user.user_id） */
    private Long userId;

    /** 学号 */
    private String studentNo;

    /** 真实姓名 */
    private String realName;

    /** 认证状态（0已认证） */
    private String authStatus;

    /** 删除标志（0代表存在 2代表删除） */
    @TableField("del_flag")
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
