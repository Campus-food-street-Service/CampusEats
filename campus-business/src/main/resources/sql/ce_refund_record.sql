-- 退款记录表
CREATE TABLE IF NOT EXISTS `ce_refund_record` (
    `refund_id`     BIGINT         NOT NULL AUTO_INCREMENT COMMENT '退款记录ID',
    `order_id`      BIGINT         NOT NULL COMMENT '订单ID',
    `order_no`      VARCHAR(64)    DEFAULT NULL COMMENT '订单编号',
    `refund_no`     VARCHAR(64)    NOT NULL COMMENT '退款单号',
    `pay_method`    VARCHAR(20)    DEFAULT NULL COMMENT '支付方式',
    `refund_amount` DECIMAL(10,2)  NOT NULL COMMENT '退款金额',
    `reason`        VARCHAR(500)   DEFAULT NULL COMMENT '退款原因',
    `refund_status` VARCHAR(20)    NOT NULL COMMENT '退款状态',
    `mock_flag`     CHAR(1)        DEFAULT '1' COMMENT '是否模拟退款（0否 1是）',
    `out_refund_no` VARCHAR(128)   DEFAULT NULL COMMENT '第三方退款交易号',
    `fail_reason`   VARCHAR(500)   DEFAULT NULL COMMENT '失败原因',
    `create_by`     VARCHAR(64)    DEFAULT NULL COMMENT '创建者',
    `create_time`   DATETIME       DEFAULT NULL COMMENT '创建时间',
    `update_by`     VARCHAR(64)    DEFAULT NULL COMMENT '更新者',
    `update_time`   DATETIME       DEFAULT NULL COMMENT '更新时间',
    `remark`        VARCHAR(500)   DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`refund_id`),
    UNIQUE KEY `idx_refund_no` (`refund_no`),
    UNIQUE KEY `idx_order_id` (`order_id`),
    KEY `idx_refund_status` (`refund_status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='退款记录表';
