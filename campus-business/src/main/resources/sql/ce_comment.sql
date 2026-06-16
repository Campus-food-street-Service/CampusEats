-- 评论表
CREATE TABLE IF NOT EXISTS `ce_comment` (
    `id`               BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `post_id`          BIGINT(20)   NOT NULL COMMENT '帖子ID',
    `user_id`          BIGINT(20)   NOT NULL COMMENT '评论用户ID',
    `parent_id`        BIGINT(20)   DEFAULT NULL COMMENT '父评论ID(NULL为顶级评论)',
    `reply_to_user_id` BIGINT(20)   DEFAULT NULL COMMENT '被回复的用户ID',
    `content`          TEXT         NOT NULL COMMENT '评论内容',
    `del_flag`         CHAR(1)      DEFAULT '0' COMMENT '删除标志(0-正常, 2-删除)',
    `create_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';
