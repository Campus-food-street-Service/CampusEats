-- CampusEats 合并支付单表
CREATE TABLE IF NOT EXISTS `ce_payment_order` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '支付单ID',
    `payment_no`   VARCHAR(64)   NOT NULL                COMMENT '支付单号',
    `user_id`      BIGINT        NOT NULL                COMMENT '用户ID',
    `total_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00   COMMENT '合计金额',
    `status`       TINYINT       NOT NULL DEFAULT 0      COMMENT '状态（0待支付 1已支付 2已取消）',
    `expire_time`  DATETIME      DEFAULT NULL            COMMENT '过期时间',
    `pay_time`     DATETIME      DEFAULT NULL            COMMENT '支付时间',
    `create_time`  DATETIME      DEFAULT NULL            COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合并支付单表';

-- 支付单-订单关联表
CREATE TABLE IF NOT EXISTS `ce_payment_order_rel` (
    `id`               BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    `payment_order_id` BIGINT NOT NULL                COMMENT '支付单ID',
    `order_id`         BIGINT NOT NULL                COMMENT '订单ID',
    PRIMARY KEY (`id`),
    KEY `idx_payment_order_id` (`payment_order_id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付单-订单关联表';
