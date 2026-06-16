-- ============================================
-- 分类重构: ShopType + ProductType + MenuGroup
-- ce-074
-- ============================================

-- 1. 店铺类型表 (从 ce_category 演化)
CREATE TABLE IF NOT EXISTS `ce_shop_type` (
    `id`          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '类型ID',
    `name`        VARCHAR(50)   NOT NULL COMMENT '类型名称',
    `icon`        VARCHAR(200)  DEFAULT NULL COMMENT '图标URL',
    `sort_order`  INT(11)       NOT NULL DEFAULT 0 COMMENT '排序(越小越靠前)',
    `status`      CHAR(1)       DEFAULT '0' COMMENT '状态(0=正常, 1=停用)',
    `del_flag`    CHAR(1)       DEFAULT '0' COMMENT '删除标志(0-正常, 2-删除)',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺类型表';


-- 2. 商品类型表 (共享池, 不绑定 shopId)
CREATE TABLE IF NOT EXISTS `ce_product_type` (
    `id`          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '类型ID',
    `name`        VARCHAR(50)   NOT NULL COMMENT '类型名称',
    `icon`        VARCHAR(200)  DEFAULT NULL COMMENT '图标URL',
    `sort`        INT(11)       NOT NULL DEFAULT 0 COMMENT '排序',
    `status`      CHAR(1)       DEFAULT '0' COMMENT '状态(0=正常, 1=停用)',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品类型表(共享池)';


-- 3. 菜单分组表 (从 ce_product_category 演化)
CREATE TABLE IF NOT EXISTS `ce_menu_group` (
    `id`          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '分组ID',
    `shop_id`     BIGINT(20)    NOT NULL COMMENT '所属店铺ID',
    `name`        VARCHAR(50)   NOT NULL COMMENT '分组名称',
    `sort`        INT(11)       NOT NULL DEFAULT 0 COMMENT '排序',
    `icon`        VARCHAR(200)  DEFAULT NULL COMMENT '图标URL',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单分组表';


-- ============================================
-- 迁移: ce_product.category_id → ce_product.menu_group_id + 新增 product_type_id
-- ============================================
ALTER TABLE `ce_product` CHANGE COLUMN `category_id` `menu_group_id` BIGINT(20) DEFAULT NULL COMMENT '所属菜单分组ID';
ALTER TABLE `ce_product` ADD COLUMN `product_type_id` BIGINT(20) DEFAULT NULL COMMENT '商品类型ID' AFTER `menu_group_id`;
ALTER TABLE `ce_product` ADD KEY `idx_menu_group_id` (`menu_group_id`);
ALTER TABLE `ce_product` ADD KEY `idx_product_type_id` (`product_type_id`);


-- ============================================
-- 迁移: ce_shop 新增 shop_type_id
-- ============================================
ALTER TABLE `ce_shop` ADD COLUMN `shop_type_id` BIGINT(20) DEFAULT NULL COMMENT '店铺类型ID' AFTER `category`;


-- ============================================
-- 测试数据: ce_shop_type
-- ============================================
INSERT INTO `ce_shop_type` (`id`, `name`, `icon`, `sort_order`, `status`, `del_flag`) VALUES
(1, '快餐简餐', NULL, 1, '0', '0'),
(2, '奶茶饮品', NULL, 2, '0', '0'),
(3, '烧烤炸串', NULL, 3, '0', '0'),
(4, '水果生鲜', NULL, 4, '0', '0'),
(5, '甜品烘焙', NULL, 5, '0', '0'),
(6, '面食粥点', NULL, 6, '0', '0'),
(7, '麻辣烫冒菜', NULL, 7, '0', '0'),
(8, '汉堡披萨', NULL, 8, '0', '0');


-- ============================================
-- 测试数据: ce_product_type
-- ============================================
INSERT INTO `ce_product_type` (`id`, `name`, `icon`, `sort`, `status`) VALUES
(1, '主食', NULL, 1, '0'),
(2, '小食', NULL, 2, '0'),
(3, '饮品', NULL, 3, '0'),
(4, '甜品', NULL, 4, '0'),
(5, '套餐', NULL, 5, '0'),
(6, '加料', NULL, 6, '0');


-- ============================================
-- 测试数据: ce_menu_group (为已有店铺创建默认分组)
-- ============================================
INSERT INTO `ce_menu_group` (`shop_id`, `name`, `sort`, `icon`)
SELECT s.id, '热销推荐', 1, NULL
FROM `ce_shop` s
WHERE NOT EXISTS (
    SELECT 1 FROM `ce_menu_group` mg WHERE mg.shop_id = s.id
);

INSERT INTO `ce_menu_group` (`shop_id`, `name`, `sort`, `icon`)
SELECT s.id, '招牌菜品', 2, NULL
FROM `ce_shop` s
WHERE NOT EXISTS (
    SELECT 1 FROM `ce_menu_group` mg WHERE mg.shop_id = s.id AND mg.name = '招牌菜品'
);
