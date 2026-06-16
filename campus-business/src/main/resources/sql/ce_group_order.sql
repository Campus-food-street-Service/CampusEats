-- ============================================
-- CampusEats: 拼单模块数据库表
-- ============================================

-- 1. 拼单表
DROP TABLE IF EXISTS ce_group_order;
CREATE TABLE ce_group_order (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '拼单ID',
    shop_id         BIGINT          NOT NULL                    COMMENT '店铺ID',
    creator_id      BIGINT          NOT NULL                    COMMENT '发起人用户ID',
    creator_name    VARCHAR(50)                                 COMMENT '发起人姓名',
    type            VARCHAR(20)     NOT NULL                    COMMENT '类型: food/drink/shopping/other',
    title           VARCHAR(100)    NOT NULL                    COMMENT '拼单标题',
    description     TEXT                                        COMMENT '拼单描述',
    destination     VARCHAR(200)                                COMMENT '目的地',
    target_count    INT             NOT NULL DEFAULT 2          COMMENT '目标人数',
    current_count   INT             NOT NULL DEFAULT 1          COMMENT '当前人数',
    deadline_time   DATETIME        NOT NULL                    COMMENT '截止时间',
    status          CHAR(1)         DEFAULT '0'                 COMMENT '状态: 0-进行中, 1-已完成, 2-已关闭',
    order_ids       VARCHAR(500)                                COMMENT '拼满后生成的订单ID列表',
    create_time     DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time     DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_shop_id (shop_id),
    KEY idx_creator_id (creator_id),
    KEY idx_status (status),
    KEY idx_deadline_time (deadline_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼单表';

-- 2. 拼单成员表
DROP TABLE IF EXISTS ce_group_order_member;
CREATE TABLE ce_group_order_member (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '记录ID',
    group_order_id  BIGINT          NOT NULL                    COMMENT '拼单ID',
    user_id         BIGINT          NOT NULL                    COMMENT '成员用户ID',
    user_name       VARCHAR(50)                                 COMMENT '成员姓名',
    is_creator      TINYINT         NOT NULL DEFAULT 0          COMMENT '是否发起人: 0-否, 1-是',
    join_time       DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '加入时间',
    UNIQUE KEY uk_group_user (group_order_id, user_id),
    KEY idx_group_order_id (group_order_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼单成员表';

-- 3. 拼单成员选菜表
DROP TABLE IF EXISTS ce_group_order_item;
CREATE TABLE ce_group_order_item (
    id                BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '记录ID',
    group_order_id    BIGINT          NOT NULL                    COMMENT '拼单ID',
    user_id           BIGINT          NOT NULL                    COMMENT '成员用户ID',
    user_name         VARCHAR(50)                                 COMMENT '成员姓名',
    product_id        BIGINT          NOT NULL                    COMMENT '商品ID',
    product_name      VARCHAR(100)    NOT NULL                    COMMENT '商品名称快照',
    product_image     VARCHAR(500)                                COMMENT '商品图片快照',
    sku_id            BIGINT                                      COMMENT 'SKU ID',
    sku_name          VARCHAR(200)                                COMMENT 'SKU名称快照',
    spec_combination  VARCHAR(500)                                COMMENT '规格组合快照',
    quantity          INT             NOT NULL DEFAULT 1          COMMENT '数量',
    unit_price        DECIMAL(10,2)   NOT NULL DEFAULT 0.00       COMMENT '单价快照',
    total_price       DECIMAL(10,2)   NOT NULL DEFAULT 0.00       COMMENT '小计',
    order_id          BIGINT                                      COMMENT '拼满后生成的订单ID',
    create_time       DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '创建时间',
    update_time       DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_group_user (group_order_id, user_id),
    KEY idx_product_id (product_id),
    KEY idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='拼单成员选菜表';
