-- ============================================
-- 基本鉴权模块初始化脚本
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(128) NOT NULL COMMENT '密码（BCrypt）',
    `nickname`    VARCHAR(64)  DEFAULT '' COMMENT '昵称',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `role_key`    VARCHAR(64) NOT NULL COMMENT '角色标识',
    `role_name`   VARCHAR(64) NOT NULL COMMENT '角色名称',
    `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1-正常 0-禁用',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户-角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `role_id`     BIGINT   NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联表';

-- 权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `perm_key`    VARCHAR(128) NOT NULL COMMENT '权限标识',
    `perm_name`   VARCHAR(128) NOT NULL COMMENT '权限名称',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT     NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_perm_key` (`perm_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 角色-权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT,
    `role_id`       BIGINT   NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT   NOT NULL COMMENT '权限ID',
    `create_time`   DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time`   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限关联表';

-- ============================================
-- 初始数据
-- ============================================

-- 管理员角色
INSERT INTO `sys_role` (`id`, `role_key`, `role_name`) VALUES (1, 'admin', '管理员');
-- 普通用户角色
INSERT INTO `sys_role` (`id`, `role_key`, `role_name`) VALUES (2, 'user', '普通用户');

-- 基础权限
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (1, 'system:user:list', '用户列表');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (2, 'system:user:add', '新增用户');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (3, 'system:user:edit', '编辑用户');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (4, 'system:user:delete', '删除用户');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (5, 'system:role:list', '角色列表');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (6, 'system:role:add', '新增角色');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (7, 'system:role:edit', '编辑角色');
INSERT INTO `sys_permission` (`id`, `perm_key`, `perm_name`) VALUES (8, 'system:role:delete', '删除角色');

-- admin 角色拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 1);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 2);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 3);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 4);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 5);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 6);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 7);
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 8);

-- admin 用户（密码: admin123，BCrypt 加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`) VALUES (1, 'admin', '$2a$10$nNUOFhfl7wYxI7vDfX9aUOsws/vU4mye5Nut92A4O5sZg/5BnQGJq', '管理员');

-- admin 用户绑定 admin 角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);
