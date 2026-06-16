-- 通知表
CREATE TABLE IF NOT EXISTS `ce_notification` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id`     BIGINT       DEFAULT NULL COMMENT '用户ID',
    `order_id`    BIGINT       DEFAULT NULL COMMENT '关联订单ID',
    `title`       VARCHAR(200) DEFAULT NULL COMMENT '通知标题',
    `content`     VARCHAR(500) DEFAULT NULL COMMENT '通知内容',
    `type`        VARCHAR(50)  DEFAULT 'ORDER_STATUS' COMMENT '通知类型: ORDER_STATUS 订单状态',
    `is_read`     TINYINT(1)   DEFAULT 0 COMMENT '是否已读: 0未读 1已读',
    `create_time` DATETIME     DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_user_read` (`user_id`, `is_read`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='通知表';
