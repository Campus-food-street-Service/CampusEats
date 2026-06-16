-- 评价表
CREATE TABLE IF NOT EXISTS `ce_review` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `order_id`      BIGINT         NOT NULL COMMENT '订单ID',
    `user_id`       BIGINT         NOT NULL COMMENT '学生用户ID',
    `shop_id`       BIGINT         NOT NULL COMMENT '店铺ID',
    `rating`        TINYINT        NOT NULL COMMENT '评分(1-5)',
    `content`       VARCHAR(500)   DEFAULT NULL COMMENT '评价内容',
    `images`        TEXT           DEFAULT NULL COMMENT '评价图片(JSON数组,最多9张)',
    `create_time`   DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- 店铺表新增评价统计字段
ALTER TABLE `ce_shop` ADD COLUMN `avg_rating` DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分' AFTER `extra`;
ALTER TABLE `ce_shop` ADD COLUMN `review_count` INT DEFAULT 0 COMMENT '评价数量' AFTER `avg_rating`;
