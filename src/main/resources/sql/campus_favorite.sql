-- 用户店铺收藏表
DROP TABLE IF EXISTS favorite;
CREATE TABLE favorite (
    id          BIGINT      AUTO_INCREMENT PRIMARY KEY  COMMENT '收藏ID',
    user_id     BIGINT      NOT NULL                    COMMENT '用户ID',
    shop_id     BIGINT      NOT NULL                    COMMENT '店铺ID',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP   COMMENT '收藏时间',
    UNIQUE KEY uk_user_shop (user_id, shop_id),
    KEY idx_user_id (user_id),
    KEY idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户店铺收藏表';
