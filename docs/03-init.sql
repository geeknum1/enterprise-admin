-- =============================================================================
-- enterprise-admin 数据库初始化脚本
-- 适用版本：MySQL 8.0
-- 字符集：utf8mb4 / utf8mb4_0900_ai_ci
-- 内容：建库、建表、初始化数据（管理员、角色、菜单、部门）
-- 说明：脚本可重复执行，执行前会删除同名表，请勿在生产已有数据时直接运行
-- =============================================================================

CREATE DATABASE IF NOT EXISTS `enterprise_admin`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `enterprise_admin`;

SET NAMES utf8mb4;

-- -----------------------------------------------------------------------------
-- 1. 系统用户表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `username`        VARCHAR(20)  NOT NULL                           COMMENT '登录账号，4~20位字母/数字/下划线，创建后不可修改',
  `password`        VARCHAR(100) NOT NULL                           COMMENT '登录密码，BCrypt 密文',
  `nickname`        VARCHAR(20)  NOT NULL                           COMMENT '用户姓名',
  `mobile`          VARCHAR(20)  DEFAULT NULL                       COMMENT '手机号',
  `email`           VARCHAR(100) DEFAULT NULL                       COMMENT '邮箱',
  `dept_id`         BIGINT       DEFAULT NULL                       COMMENT '所属部门ID，关联 sys_dept.id',
  `status`          TINYINT      NOT NULL DEFAULT 1                 COMMENT '状态：1-启用，0-停用',
  `remark`          VARCHAR(200) DEFAULT NULL                       COMMENT '备注',
  `last_login_time` DATETIME     DEFAULT NULL                       COMMENT '最后登录时间',
  `last_login_ip`   VARCHAR(64)  DEFAULT NULL                       COMMENT '最后登录IP',
  `token_version`   INT          NOT NULL DEFAULT 0                 COMMENT 'Token版本号，递增即可使该用户全部已登录会话失效',
  `create_by`       BIGINT       DEFAULT NULL                       COMMENT '创建人ID',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`       BIGINT       DEFAULT NULL                       COMMENT '更新人ID',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         TINYINT      NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`, `deleted`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统用户表';

-- -----------------------------------------------------------------------------
-- 2. 系统角色表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `role_name`   VARCHAR(20)  NOT NULL                           COMMENT '角色名称，2~20个字符，全局唯一',
  `role_code`   VARCHAR(50)  NOT NULL                           COMMENT '角色编码，大写字母/数字/下划线，全局唯一，创建后不可修改',
  `sort`        INT          NOT NULL DEFAULT 0                 COMMENT '排序值，升序排列',
  `status`      TINYINT      NOT NULL DEFAULT 1                 COMMENT '状态：1-启用，0-停用',
  `built_in`    TINYINT      NOT NULL DEFAULT 0                 COMMENT '是否内置：1-内置（不可删除），0-普通',
  `remark`      VARCHAR(200) DEFAULT NULL                       COMMENT '备注',
  `create_by`   BIGINT       DEFAULT NULL                       COMMENT '创建人ID',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`   BIGINT       DEFAULT NULL                       COMMENT '更新人ID',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_name` (`role_name`, `deleted`),
  UNIQUE KEY `uk_role_code` (`role_code`, `deleted`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统角色表';

-- -----------------------------------------------------------------------------
-- 3. 系统菜单表（目录/菜单/按钮）
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `parent_id`       BIGINT       NOT NULL DEFAULT 0                 COMMENT '上级菜单ID，顶级为0',
  `menu_name`       VARCHAR(50)  NOT NULL                           COMMENT '菜单名称',
  `menu_type`       CHAR(1)      NOT NULL                           COMMENT '菜单类型：M-目录，C-菜单，B-按钮',
  `path`            VARCHAR(200) DEFAULT NULL                       COMMENT '路由路径，目录/菜单必填',
  `component`       VARCHAR(200) DEFAULT NULL                       COMMENT '前端组件路径，仅菜单类型填写',
  `permission_code` VARCHAR(100) DEFAULT NULL                       COMMENT '权限标识，如 system:user:create，按钮必填',
  `icon`            VARCHAR(50)  DEFAULT NULL                       COMMENT '菜单图标',
  `sort`            INT          NOT NULL DEFAULT 0                 COMMENT '排序值，升序排列',
  `visible`         TINYINT      NOT NULL DEFAULT 1                 COMMENT '是否显示：1-显示，0-隐藏（按钮无意义）',
  `status`          TINYINT      NOT NULL DEFAULT 1                 COMMENT '状态：1-启用，0-停用',
  `create_by`       BIGINT       DEFAULT NULL                       COMMENT '创建人ID',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`       BIGINT       DEFAULT NULL                       COMMENT '更新人ID',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         TINYINT      NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`, `deleted`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统菜单表';

-- -----------------------------------------------------------------------------
-- 4. 系统部门表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `parent_id`   BIGINT       NOT NULL DEFAULT 0                 COMMENT '上级部门ID，顶级为0',
  `dept_name`   VARCHAR(50)  NOT NULL                           COMMENT '部门名称，同层级内唯一',
  `ancestors`   VARCHAR(255) NOT NULL DEFAULT '0'               COMMENT '祖级路径，逗号分隔，如 0,1,3',
  `leader`      VARCHAR(20)  DEFAULT NULL                       COMMENT '负责人姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL                       COMMENT '联系电话',
  `sort`        INT          NOT NULL DEFAULT 0                 COMMENT '排序值，升序排列',
  `status`      TINYINT      NOT NULL DEFAULT 1                 COMMENT '状态：1-启用，0-停用',
  `create_by`   BIGINT       DEFAULT NULL                       COMMENT '创建人ID',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`   BIGINT       DEFAULT NULL                       COMMENT '更新人ID',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_parent_dept_name` (`parent_id`, `dept_name`, `deleted`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统部门表';

-- -----------------------------------------------------------------------------
-- 5. 用户-角色关联表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `user_id`     BIGINT   NOT NULL                           COMMENT '用户ID，关联 sys_user.id',
  `role_id`     BIGINT   NOT NULL                           COMMENT '角色ID，关联 sys_role.id',
  `create_by`   BIGINT   DEFAULT NULL                       COMMENT '创建人ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`   BIGINT   DEFAULT NULL                       COMMENT '更新人ID',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT  NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`, `deleted`),
  KEY `idx_role_id` (`role_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表';

-- -----------------------------------------------------------------------------
-- 6. 角色-菜单关联表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `role_id`     BIGINT   NOT NULL                           COMMENT '角色ID，关联 sys_role.id',
  `menu_id`     BIGINT   NOT NULL                           COMMENT '菜单ID，关联 sys_menu.id',
  `create_by`   BIGINT   DEFAULT NULL                       COMMENT '创建人ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`   BIGINT   DEFAULT NULL                       COMMENT '更新人ID',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT  NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`, `deleted`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色菜单关联表';

-- -----------------------------------------------------------------------------
-- 7. 操作日志表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_op_log`;
CREATE TABLE `sys_op_log` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `module`           VARCHAR(50)  NOT NULL                           COMMENT '操作模块，如：用户管理',
  `operation_type`   VARCHAR(20)  NOT NULL                           COMMENT '操作类型：新增/编辑/删除/启停/授权/重置密码',
  `operator_id`      BIGINT       DEFAULT NULL                       COMMENT '操作人ID',
  `operator_name`    VARCHAR(50)  DEFAULT NULL                       COMMENT '操作人姓名（冗余保存，防止用户改名或删除后无法追溯）',
  `dept_name`        VARCHAR(50)  DEFAULT NULL                       COMMENT '操作人所属部门名称（冗余保存）',
  `request_method`   VARCHAR(10)  DEFAULT NULL                       COMMENT '请求方式：GET/POST/PUT/DELETE/PATCH',
  `request_url`      VARCHAR(500) DEFAULT NULL                       COMMENT '请求地址',
  `request_param`    TEXT                                            COMMENT '请求参数（JSON，密码等敏感字段已脱敏为******）',
  `response_summary` TEXT                                            COMMENT '响应摘要',
  `ip`               VARCHAR(64)  DEFAULT NULL                       COMMENT '操作IP',
  `user_agent`       VARCHAR(500) DEFAULT NULL                       COMMENT '浏览器 User-Agent',
  `status`           TINYINT      NOT NULL DEFAULT 1                 COMMENT '操作状态：1-成功，0-失败',
  `error_msg`        TEXT                                            COMMENT '异常信息，失败时记录',
  `cost_ms`          INT          DEFAULT 0                          COMMENT '耗时（毫秒）',
  `create_by`        BIGINT       DEFAULT NULL                       COMMENT '创建人ID',
  `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（即操作时间）',
  `update_by`        BIGINT       DEFAULT NULL                       COMMENT '更新人ID',
  `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          TINYINT      NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_operator_id` (`operator_id`),
  KEY `idx_module` (`module`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志表';

-- -----------------------------------------------------------------------------
-- 8. 登录日志表
-- -----------------------------------------------------------------------------
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT            COMMENT '主键ID',
  `username`    VARCHAR(20)  NOT NULL                           COMMENT '登录用户名',
  `ip`          VARCHAR(64)  DEFAULT NULL                       COMMENT '登录IP',
  `location`    VARCHAR(100) DEFAULT NULL                       COMMENT '登录地点（可选，一期可留空）',
  `browser`     VARCHAR(100) DEFAULT NULL                       COMMENT '浏览器',
  `os`          VARCHAR(100) DEFAULT NULL                       COMMENT '操作系统',
  `status`      TINYINT      NOT NULL DEFAULT 1                 COMMENT '登录状态：1-成功，0-失败',
  `message`     VARCHAR(200) DEFAULT NULL                       COMMENT '结果描述，如：登录成功/密码错误/账号停用/账号锁定/退出登录',
  `login_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  `create_by`   BIGINT       DEFAULT NULL                       COMMENT '创建人ID',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`   BIGINT       DEFAULT NULL                       COMMENT '更新人ID',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      NOT NULL DEFAULT 0                 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_login_time` (`login_time`),
  KEY `idx_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '登录日志表';

-- =============================================================================
-- 初始化数据
-- =============================================================================

-- 部门：总部（顶级，ID=1）及两个示例子部门
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_name`, `ancestors`, `leader`, `phone`, `sort`, `status`, `create_by`, `update_by`)
VALUES
  (1, 0, '总部', '0', '管理员', '13800000000', 1, 1, 1, 1),
  (2, 1, '研发部', '0,1', '张三', '13800000001', 1, 1, 1, 1),
  (3, 1, '人事部', '0,1', '李四', '13800000002', 2, 1, 1, 1);

-- 角色：超级管理员（内置）、普通用户（内置示例角色）
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `sort`, `status`, `built_in`, `remark`, `create_by`, `update_by`)
VALUES
  (1, '超级管理员', 'SUPER_ADMIN', 1, 1, 1, '系统内置角色，拥有全部权限，不可删除、停用或修改编码', 1, 1),
  (2, '普通用户', 'USER', 2, 1, 1, '系统内置示例角色，默认仅首页与个人中心权限', 1, 1);

-- 管理员账号 admin，密码明文 admin123（BCrypt cost 10 密文，可直接登录）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `mobile`, `email`, `dept_id`, `status`, `remark`, `token_version`, `create_by`, `update_by`)
VALUES
  (1, 'admin', '$2b$10$ys5EaEPihbF1Wcpn.EL8Mu0gcFDHpe4ExX6pQ8OM5OKjmXLpSyNqa', '超级管理员', '13800000000', 'admin@example.com', 1, 1, '系统内置超级管理员账号，首次登录后请修改密码', 0, 1, 1);

-- admin 绑定超级管理员角色
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`, `create_by`, `update_by`)
VALUES
  (1, 1, 1, 1, 1);

-- 菜单树：目录(M) / 菜单(C) / 按钮(B)
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `permission_code`, `icon`, `sort`, `visible`, `status`, `create_by`, `update_by`)
VALUES
  -- 一级菜单
  (1,   0,   '首页',       'C', '/dashboard',    'dashboard/index',       'dashboard:view',                'HomeFilled',     1,  1, 1, 1, 1),
  (2,   0,   '个人中心',   'C', '/profile',      'profile/index',         'profile:view',                  'User',           2,  0, 1, 1, 1),
  (100, 0,   '系统管理',   'M', '/system',       NULL,                    NULL,                            'Setting',        10, 1, 1, 1, 1),
  (200, 0,   '日志管理',   'M', '/log',          NULL,                    NULL,                            'Document',       20, 1, 1, 1, 1),

  -- 系统管理子菜单
  (101, 100, '用户管理',   'C', '/system/user',  'system/user/index',     'system:user:list',              'User',           1,  1, 1, 1, 1),
  (102, 100, '角色管理',   'C', '/system/role',  'system/role/index',     'system:role:list',              'Avatar',         2,  1, 1, 1, 1),
  (103, 100, '菜单管理',   'C', '/system/menu',  'system/menu/index',     'system:menu:list',              'Menu',           3,  1, 1, 1, 1),
  (104, 100, '部门管理',   'C', '/system/dept',  'system/dept/index',     'system:dept:list',              'OfficeBuilding', 4,  1, 1, 1, 1),

  -- 日志管理子菜单
  (201, 200, '操作日志',   'C', '/log/operation', 'log/operation/index',  'monitor:operation-log:list',    'Tickets',        1,  1, 1, 1, 1),
  (202, 200, '登录日志',   'C', '/log/login',     'log/login/index',      'monitor:login-log:list',        'Monitor',        2,  1, 1, 1, 1),

  -- 个人中心按钮
  (21,  2,   '修改密码',   'B', NULL,             NULL,                   'profile:password',              NULL,             1,  1, 1, 1, 1),

  -- 用户管理按钮
  (1011, 101, '用户新增',   'B', NULL, NULL, 'system:user:create',        NULL, 1, 1, 1, 1, 1),
  (1012, 101, '用户编辑',   'B', NULL, NULL, 'system:user:update',        NULL, 2, 1, 1, 1, 1),
  (1013, 101, '用户删除',   'B', NULL, NULL, 'system:user:delete',        NULL, 3, 1, 1, 1, 1),
  (1014, 101, '用户启停',   'B', NULL, NULL, 'system:user:status',        NULL, 4, 1, 1, 1, 1),
  (1015, 101, '重置密码',   'B', NULL, NULL, 'system:user:reset-password', NULL, 5, 1, 1, 1, 1),

  -- 角色管理按钮
  (1021, 102, '角色新增',   'B', NULL, NULL, 'system:role:create',        NULL, 1, 1, 1, 1, 1),
  (1022, 102, '角色编辑',   'B', NULL, NULL, 'system:role:update',        NULL, 2, 1, 1, 1, 1),
  (1023, 102, '角色删除',   'B', NULL, NULL, 'system:role:delete',        NULL, 3, 1, 1, 1, 1),
  (1024, 102, '角色启停',   'B', NULL, NULL, 'system:role:status',        NULL, 4, 1, 1, 1, 1),
  (1025, 102, '分配菜单权限', 'B', NULL, NULL, 'system:role:assign',      NULL, 5, 1, 1, 1, 1),

  -- 菜单管理按钮
  (1031, 103, '菜单新增',   'B', NULL, NULL, 'system:menu:create',        NULL, 1, 1, 1, 1, 1),
  (1032, 103, '菜单编辑',   'B', NULL, NULL, 'system:menu:update',        NULL, 2, 1, 1, 1, 1),
  (1033, 103, '菜单删除',   'B', NULL, NULL, 'system:menu:delete',        NULL, 3, 1, 1, 1, 1),

  -- 部门管理按钮
  (1041, 104, '部门新增',   'B', NULL, NULL, 'system:dept:create',        NULL, 1, 1, 1, 1, 1),
  (1042, 104, '部门编辑',   'B', NULL, NULL, 'system:dept:update',        NULL, 2, 1, 1, 1, 1),
  (1043, 104, '部门删除',   'B', NULL, NULL, 'system:dept:delete',        NULL, 3, 1, 1, 1, 1),
  (1044, 104, '部门启停',   'B', NULL, NULL, 'system:dept:status',        NULL, 4, 1, 1, 1, 1),

  -- 操作日志按钮
  (2011, 201, '日志清理',   'B', NULL, NULL, 'monitor:operation-log:clean', NULL, 1, 1, 1, 1, 1);

-- 超级管理员显式绑定全部菜单（实际鉴权时超管直接放行，此数据便于权限树回显）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`)
SELECT 1, `id`, 1, 1 FROM `sys_menu`;

-- 普通用户角色默认权限：首页、个人中心、修改密码
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`, `create_by`, `update_by`)
VALUES
  (2, 1, 1, 1),
  (2, 2, 1, 1),
  (2, 21, 1, 1);

-- =============================================================================
-- 表用途说明
-- =============================================================================
-- sys_user       系统用户表：保存登录账号、BCrypt 密码、姓名、联系方式、所属部门、
--                启用状态、最后登录信息、token_version（用于会话失效）等。
-- sys_role       系统角色表：保存角色名称、编码、排序、状态、是否内置，RBAC 中的角色主体。
-- sys_menu       系统菜单表：目录/菜单/按钮三级结构，保存路由、组件、权限标识、图标、
--                排序、显隐与状态，是前端动态路由与按钮权限的数据来源。
-- sys_user_role  用户角色关联表：用户与角色的多对多关系，一个用户可绑定多个角色。
-- sys_role_menu  角色菜单关联表：角色与菜单/按钮的多对多关系，决定角色拥有的页面与操作权限。
-- sys_dept       系统部门表：树形组织结构，ancestors 保存祖级路径，支持“含下级”查询。
-- sys_op_log     操作日志表：记录所有写操作的模块、类型、操作人、请求信息、IP、耗时、
--                结果与异常，用于审计追溯，默认保留 90 天。
-- sys_login_log  登录日志表：记录登录成功/失败/退出的用户名、IP、浏览器、系统、
--                结果描述与时间，同时用于连续失败锁定判断。
-- =============================================================================
