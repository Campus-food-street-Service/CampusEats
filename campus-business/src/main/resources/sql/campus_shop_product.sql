-- ============================================
-- CampusEats: 店铺/商品/分类 模块数据库表
-- ============================================

-- 1. 店铺表
DROP TABLE IF EXISTS ce_shop;
CREATE TABLE ce_shop (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '店铺ID',
    user_id         BIGINT          NOT NULL                    COMMENT '商家用户ID',
    name            VARCHAR(100)    NOT NULL                    COMMENT '店铺名称',
    logo            VARCHAR(255)                                COMMENT '店铺Logo',
    description     TEXT                                        COMMENT '店铺描述',
    business_hours  VARCHAR(100)                                COMMENT '营业时间',
    phone           VARCHAR(20)                                 COMMENT '联系电话',
    address         VARCHAR(255)                                COMMENT '店铺地址',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 1-营业中, 0-休息中',
    delivery_fee    DECIMAL(10,2)   DEFAULT 0.00                COMMENT '配送费',
    min_order       DECIMAL(10,2)   DEFAULT 0.00                COMMENT '最低起送金额',
    announcement    TEXT                                        COMMENT '店铺公告',
    delivery_time   VARCHAR(50)                                 COMMENT '预计送达时间(分钟)',
    extra           JSON                                        COMMENT '扩展信息(JSON)',
    reject_reason   VARCHAR(500)                                COMMENT '拒绝原因',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺表';


-- 2. 商品分类表
DROP TABLE IF EXISTS ce_product_category;
CREATE TABLE ce_product_category (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '分类ID',
    shop_id         BIGINT          NOT NULL                    COMMENT '所属店铺ID',
    name            VARCHAR(50)     NOT NULL                    COMMENT '分类名称',
    sort            INT             DEFAULT 0                   COMMENT '排序',
    icon            VARCHAR(255)                                COMMENT '分类图标',
    extra           JSON                                        COMMENT '扩展信息(JSON)',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';


-- 3. 商品表
DROP TABLE IF EXISTS ce_product;
CREATE TABLE ce_product (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '商品ID',
    shop_id         BIGINT          NOT NULL                    COMMENT '所属店铺ID',
    category_id     BIGINT                                      COMMENT '所属分类ID',
    name            VARCHAR(100)    NOT NULL                    COMMENT '商品名称',
    image           VARCHAR(255)                                COMMENT '商品主图',
    description     TEXT                                        COMMENT '商品描述',
    price           DECIMAL(10,2)   NOT NULL                    COMMENT '商品价格(默认SKU价格)',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 1-上架, 0-下架',
    specs           JSON                                        COMMENT '规格定义(JSON)',
    sort            INT             DEFAULT 0                   COMMENT '排序',
    monthly_sales   INT             DEFAULT 0                   COMMENT '月销量',
    extra           JSON                                        COMMENT '扩展信息(JSON)',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_shop_id (shop_id),
    KEY idx_category_id (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';


-- 4. 规格表
DROP TABLE IF EXISTS ce_spec;
CREATE TABLE ce_spec (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '规格ID',
    product_id      BIGINT          NOT NULL                    COMMENT '所属商品ID',
    name            VARCHAR(50)     NOT NULL                    COMMENT '规格名称(如: 份量, 口味)',
    sort            INT             DEFAULT 0                   COMMENT '排序',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='规格表';


-- 5. SKU表
DROP TABLE IF EXISTS ce_sku;
CREATE TABLE ce_sku (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT 'SKU ID',
    product_id      BIGINT          NOT NULL                    COMMENT '所属商品ID',
    spec_values     JSON            NOT NULL                    COMMENT '规格值(JSON), 如: {"份量":"大份","口味":"微辣"}',
    price           DECIMAL(10,2)   NOT NULL                    COMMENT 'SKU价格',
    stock           INT             DEFAULT 0                   COMMENT '库存',
    image           VARCHAR(255)                                COMMENT 'SKU图片',
    code            VARCHAR(50)                                 COMMENT 'SKU编码',
    status          TINYINT         DEFAULT 1                   COMMENT '状态: 1-启用, 0-禁用',
    extra           JSON                                        COMMENT '扩展信息(JSON)',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='SKU表';
