-- E05-T06: order receipt confirmation and auto-completion support.

CREATE TABLE IF NOT EXISTS `ce_order` (
    `order_id`        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`        VARCHAR(64)  NOT NULL COMMENT '订单编号',
    `user_id`         BIGINT       NOT NULL COMMENT '学生用户ID',
    `student_id`      BIGINT       DEFAULT NULL COMMENT '学生ID',
    `shop_id`         BIGINT       DEFAULT NULL COMMENT '店铺ID',
    `order_status`    VARCHAR(32)  NOT NULL DEFAULT 'CREATED' COMMENT '订单状态',
    `pay_status`      VARCHAR(32)  DEFAULT NULL COMMENT '支付状态',
    `delivery_status` VARCHAR(32)  DEFAULT NULL COMMENT '配送状态',
    `delivered_time`  DATETIME     DEFAULT NULL COMMENT '送达时间',
    `complete_time`   DATETIME     DEFAULT NULL COMMENT '完成时间',
    `del_flag`        CHAR(1)      DEFAULT '0' COMMENT '删除标志（0存在 2删除）',
    `create_by`       VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by`       VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark`          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`order_id`),
    UNIQUE KEY `uk_ce_order_no` (`order_no`),
    KEY `idx_ce_order_user_status` (`user_id`, `order_status`),
    KEY `idx_ce_order_auto_complete` (`order_status`, `delivered_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE IF NOT EXISTS `ce_order_item` (
    `item_id`    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
    `order_id`   BIGINT       NOT NULL COMMENT '订单ID',
    `goods_id`   BIGINT       DEFAULT NULL COMMENT '商品ID',
    `sku_id`     BIGINT       DEFAULT NULL COMMENT 'SKU ID',
    `goods_name` VARCHAR(128) DEFAULT NULL COMMENT '商品名称',
    `sku_name`   VARCHAR(128) DEFAULT NULL COMMENT 'SKU名称',
    `quantity`   INT          NOT NULL DEFAULT 1 COMMENT '购买数量',
    PRIMARY KEY (`item_id`),
    KEY `idx_ce_order_item_order` (`order_id`),
    KEY `idx_ce_order_item_goods` (`goods_id`),
    KEY `idx_ce_order_item_sku` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

ALTER TABLE `ce_goods`
    ADD COLUMN IF NOT EXISTS `monthly_sales` INT NOT NULL DEFAULT 0 COMMENT '月销量';

ALTER TABLE `ce_goods_sku`
    ADD COLUMN IF NOT EXISTS `monthly_sales` INT NOT NULL DEFAULT 0 COMMENT '月销量';
