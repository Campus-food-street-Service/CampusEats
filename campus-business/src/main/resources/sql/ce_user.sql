-- C端用户表（区别于 RuoYi 的 sys_user）
CREATE TABLE IF NOT EXISTS `ce_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `user_name`   VARCHAR(30)  DEFAULT ''               COMMENT '用户账号',
    `nick_name`   VARCHAR(30)  DEFAULT ''               COMMENT '用户昵称',
    `phone`       VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
    `avatar`      VARCHAR(500) DEFAULT ''               COMMENT '头像地址',
    `password`    VARCHAR(100) DEFAULT ''               COMMENT '密码',
    `role`        VARCHAR(20)  DEFAULT 'user'           COMMENT '角色（user/merchant/rider）',
    `email`       VARCHAR(50)  DEFAULT ''               COMMENT '邮箱',
    `sex`         CHAR(1)      DEFAULT '0'              COMMENT '性别（0男 1女 2未知）',
    `status`      CHAR(1)      DEFAULT '0'              COMMENT '帐号状态（0正常 1停用）',
    `create_by`   VARCHAR(64)  DEFAULT ''               COMMENT '创建者',
    `create_time` DATETIME     DEFAULT NULL             COMMENT '创建时间',
    `update_by`   VARCHAR(64)  DEFAULT ''               COMMENT '更新者',
    `update_time` DATETIME     DEFAULT NULL             COMMENT '更新时间',
    `remark`      VARCHAR(500) DEFAULT NULL             COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='C端用户表';
