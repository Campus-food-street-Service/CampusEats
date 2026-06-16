-- 分类表
CREATE TABLE IF NOT EXISTS `ce_category` (
    `id`          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`        VARCHAR(50)   NOT NULL COMMENT '分类名称',
    `parent_id`   BIGINT(20)    NOT NULL DEFAULT 0 COMMENT '父分类ID, 0=顶级分类',
    `sort_order`  INT(11)       NOT NULL DEFAULT 0 COMMENT '排序(越小越靠前)',
    `icon`        VARCHAR(200)  DEFAULT NULL COMMENT '图标URL',
    `status`      CHAR(1)       DEFAULT '0' COMMENT '状态(0=正常, 1=停用)',
    `del_flag`    CHAR(1)       DEFAULT '0' COMMENT '删除标志(0-正常, 2-删除)',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';
