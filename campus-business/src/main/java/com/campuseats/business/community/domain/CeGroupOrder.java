package com.campuseats.business.community.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("ce_group_order")
public class CeGroupOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long groupOrderId;

    private Long shopId;

    @TableField(exist = false)
    private String shopName;

    private Long creatorId;

    private String creatorName;

    private String type;

    private String title;

    private String description;

    private String destination;

    private Integer targetCount;

    private Integer currentCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineTime;

    private String status;

    private String orderIds;

    @TableField(exist = false)
    private List<CeGroupOrderMember> members;

    @TableField(exist = false)
    private Long currentUserId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
