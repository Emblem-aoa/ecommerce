-- ============================================================
-- 电商系统编程实验作业（二）
-- 用户安全认证与权限控制管理  建表脚本 + 测试数据
-- 数据库：ry-vue    端口：3307
-- ============================================================

USE `ry-vue`;

-- ------------------------------------------------------------
-- 用户表 t_user
-- password 字段存储 BCrypt 密文（形如 $2a$10$...），严禁明文
-- role 字段存储 ADMIN / USER 两级角色
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
    `id`          bigint       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    varchar(50)  NOT NULL COMMENT '登录名',
    `password`    varchar(100) NOT NULL COMMENT 'BCrypt 加密后的密文',
    `nickname`    varchar(50)  DEFAULT NULL COMMENT '昵称',
    `phone`       varchar(20)  DEFAULT NULL COMMENT '手机号',
    `email`       varchar(100) DEFAULT NULL COMMENT '邮箱',
    `role`        varchar(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN / USER',
    `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    `create_time` datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 测试数据：1 个 ADMIN 账号 + 1 个普通 USER 账号
-- 两个账号的明文密码均为：123456
-- 下列 password 为 BCryptPasswordEncoder 生成的真实密文（已用 matches 校验通过）
-- ------------------------------------------------------------
INSERT INTO `t_user`
(`username`, `password`, `nickname`, `phone`, `email`, `role`, `status`, `create_time`, `update_time`)
VALUES
('admin',    '$2a$10$ezigc4wJtYrDvlZTvvZYnudAl29ev428Id9yV7c50yY7Dem7U/bFC', '系统管理员', '13800138000', 'admin@qq.com',    'ADMIN', 1, NOW(), NOW()),
('zhangsan', '$2a$10$Q2z81LvdJVvih5Ce5f6Zs.CrSkUPT13CZG9m98YQP0/jVzLIjGYqG', '张三',       '13912345678', 'zhangsan@qq.com', 'USER',  1, NOW(), NOW());

-- ------------------------------------------------------------
-- 验证
-- ------------------------------------------------------------
-- SELECT id, username, LEFT(password, 7) AS pwd_prefix, nickname, phone, email, role, status FROM t_user;
-- 期望：两行，pwd_prefix 均为 $2a$10$，admin 的 role 为 ADMIN，zhangsan 的 role 为 USER
