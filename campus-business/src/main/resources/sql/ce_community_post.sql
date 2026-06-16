-- 社区帖子表
CREATE TABLE IF NOT EXISTS `ce_community_post` (
    `id`          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
    `user_id`     BIGINT(20)    NOT NULL COMMENT '发帖用户ID',
    `content`     TEXT          NOT NULL COMMENT '帖子内容',
    `images`      JSON          DEFAULT NULL COMMENT '图片列表(最多9张), JSON数组',
    `view_count`  INT(11)       NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `like_count`  INT(11)       NOT NULL DEFAULT 0 COMMENT '点赞数',
    `status`      VARCHAR(20)   NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态: PUBLISHED-已发布, DELETED-已删除',
    `del_flag`    CHAR(1)       DEFAULT '0' COMMENT '删除标志(0-正常, 2-删除)',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区帖子表';

-- 帖子点赞记录表
CREATE TABLE IF NOT EXISTS `ce_community_post_like` (
    `id`          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `post_id`     BIGINT(20)    NOT NULL COMMENT '帖子ID',
    `user_id`     BIGINT(20)    NOT NULL COMMENT '用户ID',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞记录表';
