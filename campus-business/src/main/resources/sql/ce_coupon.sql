-- 优惠券表
CREATE TABLE IF NOT EXISTS `ce_coupon` (
    `id`                 BIGINT         NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
    `name`               VARCHAR(100)   NOT NULL COMMENT '优惠券名称',
    `description`        VARCHAR(500)   DEFAULT NULL COMMENT '描述',
    `type`               VARCHAR(20)    NOT NULL COMMENT '券类型: FULL_REDUCTION=满减, DISCOUNT=折扣, NO_THRESHOLD=无门槛',
    `discount_value`     DECIMAL(10,2)  NOT NULL COMMENT '优惠值(满减金额/折扣率/无门槛金额)',
    `min_amount`         DECIMAL(10,2)  DEFAULT 0.00 COMMENT '最低消费金额(满减券必填)',
    `total_quantity`     INT            DEFAULT 0 COMMENT '总发行量',
    `remaining_quantity` INT            DEFAULT 0 COMMENT '剩余数量',
    `start_time`         DATETIME       DEFAULT NULL COMMENT '有效期开始',
    `end_time`           DATETIME       DEFAULT NULL COMMENT '有效期结束',
    `status`             CHAR(1)        DEFAULT '1' COMMENT '状态(0=停用, 1=启用)',
    `del_flag`           CHAR(1)        DEFAULT '0' COMMENT '删除标志(0=存在, 2=删除)',
    `create_time`        DATETIME       DEFAULT NULL COMMENT '创建时间',
    `update_time`        DATETIME       DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_start_end` (`start_time`, `end_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券表（领取记录）
CREATE TABLE IF NOT EXISTS `ce_user_coupon` (
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id`      BIGINT      NOT NULL COMMENT '用户ID',
    `coupon_id`    BIGINT      NOT NULL COMMENT '优惠券ID',
    `status`       CHAR(1)     DEFAULT '1' COMMENT '状态(1=未使用, 2=已使用, 3=已过期)',
    `receive_time` DATETIME    DEFAULT NULL COMMENT '领取时间',
    `use_time`     DATETIME    DEFAULT NULL COMMENT '使用时间',
    `create_time`  DATETIME    DEFAULT NULL COMMENT '创建时间',
    `update_time`  DATETIME    DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';
