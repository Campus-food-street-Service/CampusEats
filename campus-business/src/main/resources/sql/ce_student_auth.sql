-- 学生学号认证表
CREATE TABLE IF NOT EXISTS `ce_student_auth` (
    `auth_id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '认证ID',
    `user_id`       BIGINT       NOT NULL                COMMENT '关联系统用户ID（sys_user.user_id）',
    `student_no`    VARCHAR(50)  NOT NULL                COMMENT '学号',
    `real_name`     VARCHAR(50)  DEFAULT NULL             COMMENT '真实姓名',
    `auth_status`   CHAR(1)      DEFAULT '0'              COMMENT '认证状态（0已认证）',
    `del_flag`      CHAR(1)      DEFAULT '0'              COMMENT '删除标志（0代表存在 2代表删除）',
    `create_by`     VARCHAR(64)  DEFAULT NULL             COMMENT '创建者',
    `create_time`   DATETIME     DEFAULT NULL             COMMENT '创建时间',
    `update_by`     VARCHAR(64)  DEFAULT NULL             COMMENT '更新者',
    `update_time`   DATETIME     DEFAULT NULL             COMMENT '更新时间',
    `remark`        VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (`auth_id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_student_no` (`student_no`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='学生学号认证表';
