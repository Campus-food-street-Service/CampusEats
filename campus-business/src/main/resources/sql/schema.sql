-- CampusEats schema initialization
-- Run this script to set up initial data

CREATE DATABASE IF NOT EXISTS campus_eats
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_eats;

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
