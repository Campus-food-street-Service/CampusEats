package com.campuseats.business.chat.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单聊天消息
 */
@Data
@TableName("ce_chat_message")
public class CeChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("sender_id")
    private Long senderId;

    @TableField("sender_type")
    private String senderType;

    @TableField("sender_name")
    private String senderName;

    @TableField("content")
    private String content;

    @TableField("create_time")
    private LocalDateTime createTime;
}
