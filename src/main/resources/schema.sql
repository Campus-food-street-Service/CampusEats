-- CampusEats schema initialization
-- Run this script to set up initial data

CREATE DATABASE IF NOT EXISTS campus_eats
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_eats;

-- 订单表
CREATE TABLE IF NOT EXISTS ce_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    shop_id BIGINT NOT NULL,
    shop_name VARCHAR(100) NOT NULL,
    shop_logo VARCHAR(500),
    address_id BIGINT NOT NULL,
    contact_name VARCHAR(50) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    delivery_address VARCHAR(300) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    pay_amount DECIMAL(10,2) NOT NULL,
    delivery_fee DECIMAL(10,2) DEFAULT 0.00,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    status VARCHAR(1) NOT NULL DEFAULT '0',
    remark VARCHAR(500),
    pay_time DATETIME,
    accept_time DATETIME,
    complete_time DATETIME,
    cancel_time DATETIME,
    expire_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_shop_id (shop_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 订单明细表
CREATE TABLE IF NOT EXISTS ce_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    product_image VARCHAR(500),
    sku_id BIGINT,
    sku_name VARCHAR(100),
    spec_combination VARCHAR(500),
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 校区数据
INSERT IGNORE INTO campus (id, name, created_at, updated_at) VALUES
(1, '主校区', NOW(), NOW()),
(2, '南校区', NOW(), NOW()),
(3, '东校区', NOW(), NOW());

-- 楼栋数据
INSERT IGNORE INTO building (id, name, campus_id, created_at, updated_at) VALUES
(1, '1号宿舍楼', 1, NOW(), NOW()),
(2, '2号宿舍楼', 1, NOW(), NOW()),
(3, '3号宿舍楼', 2, NOW(), NOW()),
(4, '4号宿舍楼', 2, NOW(), NOW()),
(5, '5号宿舍楼', 3, NOW(), NOW());
