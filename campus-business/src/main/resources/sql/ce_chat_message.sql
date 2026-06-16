-- 聊天消息表
CREATE TABLE IF NOT EXISTS `ce_chat_message` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `order_id`     BIGINT       NOT NULL COMMENT '订单ID',
    `sender_id`    BIGINT       NOT NULL COMMENT '发送者ID',
    `sender_type`  VARCHAR(20)  NOT NULL COMMENT '发送者类型: STUDENT/MERCHANT/RIDER',
    `sender_name`  VARCHAR(64)  DEFAULT NULL COMMENT '发送者名称',
    `content`      TEXT         NOT NULL COMMENT '消息内容',
    `create_time`  DATETIME     DEFAULT NULL COMMENT '发送时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_create` (`order_id`, `create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';
