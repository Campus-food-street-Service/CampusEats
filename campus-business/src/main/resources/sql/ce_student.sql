-- 学生表
CREATE TABLE IF NOT EXISTS `ce_student` (
    `student_id`    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    `user_id`       BIGINT       NOT NULL                COMMENT '关联系统用户ID（sys_user.user_id）',
    `open_id`       VARCHAR(128) DEFAULT NULL             COMMENT '微信openId（模拟）',
    `phone`         VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
    `student_name`  VARCHAR(50)  DEFAULT NULL             COMMENT '学生姓名',
    `student_no`    VARCHAR(50)  DEFAULT NULL             COMMENT '学号',
    `status`        CHAR(1)      DEFAULT '0'              COMMENT '状态（0正常 1停用）',
    `del_flag`      CHAR(1)      DEFAULT '0'              COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT NULL             COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT NULL             COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (`student_id`),
    UNIQUE KEY `idx_open_id` (`open_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='学生表';
