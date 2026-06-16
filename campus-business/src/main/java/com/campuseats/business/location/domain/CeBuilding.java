package com.campuseats.business.location.domain;

import java.math.BigDecimal;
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
 * 楼栋表 ce_building
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ce_building")
public class CeBuilding {

    /** 楼栋ID */
    @TableId(type = IdType.AUTO)
    private Long buildingId;

    /** 所属校区ID */
    private Long campusId;

    /** 所属校区名称（非DB字段） */
    @TableField(exist = false)
    private String campusName;

    /** 楼栋名称 */
    private String buildingName;

    /** 楼栋编码 */
    private String buildingCode;

    /** 楼栋类型（0宿舍 1教学楼 2食堂 3图书馆 4行政楼 9其他） */
    private String buildingType;

    /** 楼层数 */
    private Integer floors;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 状态（0正常 1停用） */
    private String status;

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
