-- 骑手表
CREATE TABLE IF NOT EXISTS `ce_rider` (
    `rider_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '骑手ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联的系统用户ID',
    `rider_name` VARCHAR(50) NOT NULL COMMENT '骑手姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `status` CHAR(1) DEFAULT '0' COMMENT '状态（0在线 1忙碌 2离线 3休息中）',
    `current_lng` DECIMAL(10,6) DEFAULT 116.397128 COMMENT '当前经度',
    `current_lat` DECIMAL(10,6) DEFAULT 39.916527 COMMENT '当前纬度',
    `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`rider_id`),
    KEY `idx_rider_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='骑手表';

-- 配送任务表
CREATE TABLE IF NOT EXISTS `ce_delivery_task` (
    `task_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配送任务ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `rider_id` BIGINT NOT NULL COMMENT '骑手ID',
    `status` CHAR(1) DEFAULT '1' COMMENT '配送状态（0待分配 1待取餐 2配送中 3已送达）',
    `shop_lng` DECIMAL(10,6) DEFAULT NULL COMMENT '店铺经度',
    `shop_lat` DECIMAL(10,6) DEFAULT NULL COMMENT '店铺纬度',
    `dest_lng` DECIMAL(10,6) DEFAULT NULL COMMENT '目的地经度',
    `dest_lat` DECIMAL(10,6) DEFAULT NULL COMMENT '目的地纬度',
    `current_lng` DECIMAL(10,6) DEFAULT NULL COMMENT '当前经度',
    `current_lat` DECIMAL(10,6) DEFAULT NULL COMMENT '当前纬度',
    `progress` INT DEFAULT 0 COMMENT '轨迹进度（0-100）',
    `dispatch_time` DATETIME DEFAULT NULL COMMENT '接单时间',
    `pickup_time` DATETIME DEFAULT NULL COMMENT '取餐时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '送达时间',
    `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建者',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT NULL COMMENT '更新者',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`task_id`),
    KEY `idx_delivery_order` (`order_id`),
    KEY `idx_delivery_rider` (`rider_id`),
    KEY `idx_delivery_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='配送任务表';

-- 骑手配送记录表（用于满足E05数据表契约，当前任务轨迹写入ce_delivery_task）
CREATE TABLE IF NOT EXISTS `ce_delivery_rider` (
    `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `task_id` BIGINT NOT NULL COMMENT '配送任务ID',
    `rider_id` BIGINT NOT NULL COMMENT '骑手ID',
    `status` CHAR(1) DEFAULT '0' COMMENT '记录状态',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`record_id`),
    KEY `idx_record_task` (`task_id`),
    KEY `idx_record_rider` (`rider_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='骑手配送记录表';

INSERT INTO `ce_rider` (`rider_id`, `rider_name`, `phone`, `status`, `current_lng`, `current_lat`, `del_flag`, `create_by`, `create_time`)
SELECT 1, '模拟骑手', '13800000001', '0', 116.397128, 39.916527, '0', 'system', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `ce_rider` WHERE `rider_id` = 1);
