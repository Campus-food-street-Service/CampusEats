-- 帖子评论表 (支持两级: 顶级评论 + 回复)
CREATE TABLE IF NOT EXISTS `ce_post_comment` (
    `id`            BIGINT(20)      NOT NULL AUTO_INCREMENT  COMMENT '评论ID',
    `post_id`       BIGINT(20)      NOT NULL                 COMMENT '帖子ID',
    `user_id`       BIGINT(20)      NOT NULL                 COMMENT '评论用户ID',
    `content`       TEXT            NOT NULL                 COMMENT '评论内容',
    `parent_id`     BIGINT(20)      DEFAULT NULL             COMMENT '父评论ID (NULL=顶级评论)',
    `reply_user_id` BIGINT(20)      DEFAULT NULL             COMMENT '回复目标用户ID',
    `del_flag`      CHAR(1)         DEFAULT '0'              COMMENT '删除标志(0-正常, 2-删除)',
    `create_time`   DATETIME        DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子评论表';
