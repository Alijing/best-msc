-- =============================================================================
-- cobweb_dev 初始化脚本（由本地库导出）
-- 说明：
--   1. 全量表结构
--   2. novel_* / video_* / sys_oper_log / sys_department / work_overtime 仅建表
--   3. 字典、菜单、角色、管理员用户及必要关联附带初始化数据
-- =============================================================================
SET
    NAMES utf8mb4;

SET
    FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------------
-- 建表
-- ---------------------------------------------------------------------------
-- sys_department
CREATE TABLE IF NOT EXISTS `sys_department`
(
    `id`            bigint unsigned  NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `parent_id`     bigint           NOT NULL COMMENT '上级Id',
    `name`          varchar(64) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci    DEFAULT NULL COMMENT '部门名称',
    `status`        tinyint unsigned NOT NULL DEFAULT '0' COMMENT '状态，0：启用，1禁用',
    `remarks`       varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci    DEFAULT NULL COMMENT '备注',
    `creator_id`    bigint           NOT NULL COMMENT '创建人Id',
    `create_time`   datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviser_id`    bigint           NOT NULL COMMENT '修改人Id',
    `revision_time` datetime         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `logic_del`     int              NOT NULL DEFAULT '0' COMMENT '数据逻辑标识（0：正常，1：已删除）默认：0',
    `version`       int              NOT NULL DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC;

-- sys_dict
CREATE TABLE IF NOT EXISTS `sys_dict`
(
    `id`            bigint unsigned        NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `code`          varchar(50) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典编码',
    `type`          tinyint unsigned       NOT NULL COMMENT '字典类型，0：系统类，1：业务类',
    `structure`     tinyint unsigned       NOT NULL DEFAULT '0' COMMENT '数据结构，0：列表，1：树形',
    `desc`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci          DEFAULT NULL COMMENT '字典描述',
    `creator_id`    bigint                 NOT NULL COMMENT '创建人Id',
    `create_time`   datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviser_id`    bigint                 NOT NULL COMMENT '修改人Id',
    `revision_time` datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `logic_del`     int                    NOT NULL DEFAULT '0' COMMENT '数据逻辑标识（0：正常，1：已删除）默认：0',
    `version`       int                    NOT NULL DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = DYNAMIC COMMENT = '系统字典表';

-- sys_dict_item
CREATE TABLE IF NOT EXISTS `sys_dict_item`
(
    `id`        bigint unsigned            NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `dict_id`   bigint unsigned            NOT NULL COMMENT '字典Id',
    `parent_id` bigint unsigned            NOT NULL DEFAULT '0' COMMENT '父级字典项Id，0表示根节点',
    `val`       varchar(32)                NOT NULL COMMENT '字典项值',
    `name`      varchar(20) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '字典项名称',
    `desc`      varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci          DEFAULT NULL COMMENT '字典项描述',
    `sort`      decimal(4, 2) unsigned              DEFAULT NULL COMMENT '排序',
    `allow_mdf` tinyint unsigned           NOT NULL DEFAULT '0' COMMENT '是否允许修改，0：不能修改，1：允许修改',
    `allow_del` tinyint unsigned           NOT NULL DEFAULT '0' COMMENT '是否允许删除，0：不能删除，1：允许删除',
    `logic_del` tinyint unsigned           NOT NULL DEFAULT '0' COMMENT '逻辑删除标记（0：默认未删除，1：已删除）',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `IDX_DICT_VAL_UNIQUE` (`dict_id`, `val`, `name`) USING BTREE COMMENT '字典的字典项唯一索引',
    KEY `idx_dict_item_parent` (`dict_id`, `parent_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = DYNAMIC COMMENT = '系统字典-字典项信息表';

-- sys_menu
CREATE TABLE IF NOT EXISTS `sys_menu`
(
    `id`            bigint unsigned        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`     bigint unsigned        NOT NULL COMMENT '上级菜单Id，当该节点为根节点时该字段值为0',
    `type`          int                    NOT NULL DEFAULT '2' COMMENT '菜单类型：1目录 2菜单 3按钮(预留)',
    `name`          varchar(64) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '路由的名字，一定要填写不然使用<keep-alive>时会出现各种问题',
    `path`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单路径',
    `redirect`      varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT 'noredirect，当设置 noredirect 的时候该路由在面包屑导航中不可被点击',
    `component`     varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '前端组件地址',
    `title`         varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '路由在侧边栏和面包屑中展示的名字',
    `hidden`        tinyint unsigned                DEFAULT '0' COMMENT '当设置 true 的时候该路由不会再侧边栏出现 如404，login等页面(默认 false)',
    `always_show`   tinyint unsigned                DEFAULT '0' COMMENT '当你一个路由下面的 children 声明的路由大于1个时，自动会变成嵌套的模式，只有一个时，会将那个子路由当做根路由显示在侧边栏，若你想不管路由下面的 children 声明的个数都显示你的根路由， 你可以设置 alwaysShow: true，这样它就会忽略之前定义的规则，\r\n一直显示根路由(默认 false)',
    `icon`          varchar(128) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '路由的图标',
    `no_cache`      tinyint unsigned                DEFAULT '0' COMMENT '如果设置为true，则不会被 <keep-alive> 缓存(默认 false)',
    `breadcrumb`    tinyint unsigned                DEFAULT '1' COMMENT '如果设置为false，则不会在breadcrumb面包屑中显示(默认 true)',
    `affix`         tinyint unsigned                DEFAULT '0' COMMENT '如果设置为true，则会一直固定在tag项中(默认 false)',
    `no_tags_view`  tinyint unsigned                DEFAULT '0' COMMENT '如果设置为true，则不会出现在tag中(默认 false)',
    `active_menu`   varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '显示高亮的路由路径',
    `can_to`        tinyint unsigned                DEFAULT '0' COMMENT '设置为true即使hidden为true，也依然可以进行路由跳转(默认 false)',
    `permission`    json                            DEFAULT NULL COMMENT '[''edit'',''add'', ''delete'']    设置该路由的权限',
    `perm_key`      varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限key',
    `status`        tinyint unsigned       NOT NULL DEFAULT '1' COMMENT '状态：1启用 0禁用',
    `sort`          double unsigned                 DEFAULT '0' COMMENT '排序',
    `creator_id`    bigint                 NOT NULL COMMENT '创建人Id',
    `create_time`   datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviser_id`    bigint                 NOT NULL COMMENT '修改人Id',
    `revision_time` datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `logic_del`     int                    NOT NULL DEFAULT '0' COMMENT '数据逻辑标识（0：正常，1：已删除）默认：0',
    `version`       int                    NOT NULL DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC COMMENT = '系统权限信息表';

-- sys_menu_name
CREATE TABLE IF NOT EXISTS `sys_menu_name`
(
    `id`      bigint unsigned              NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `menu_id` bigint unsigned              NOT NULL COMMENT '菜单Id',
    `i18n_id` tinyint unsigned             NOT NULL DEFAULT '0' COMMENT '国际化',
    `name`    varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '菜单名称',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = DYNAMIC;

-- sys_oper_log（仅结构）
CREATE TABLE IF NOT EXISTS `sys_oper_log`
(
    `id`             bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `module`         varchar(64)   DEFAULT NULL COMMENT '业务模块',
    `title`          varchar(255)  DEFAULT NULL COMMENT '操作描述',
    `business_type`  int           DEFAULT '0' COMMENT '业务类型：0其它 1新增 2修改 3删除 4查询 5导出 6导入',
    `method`         varchar(255)  DEFAULT NULL COMMENT '调用方法',
    `request_method` varchar(16)   DEFAULT NULL COMMENT '请求方式',
    `oper_url`       varchar(512)  DEFAULT NULL COMMENT '请求URL',
    `oper_name`      varchar(64)   DEFAULT NULL COMMENT '操作人',
    `user_id`        bigint        DEFAULT NULL COMMENT '用户ID',
    `oper_ip`        varchar(64)   DEFAULT NULL COMMENT '操作IP',
    `request_param`  text COMMENT '请求参数',
    `json_result`    text COMMENT '响应结果',
    `status`         tinyint       DEFAULT '0' COMMENT '状态：0成功 1失败',
    `error_msg`      varchar(2000) DEFAULT NULL COMMENT '错误信息',
    `cost_time`      bigint        DEFAULT NULL COMMENT '耗时毫秒',
    `oper_time`      datetime      DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_oper_time` (`oper_time`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志';

-- sys_role
CREATE TABLE IF NOT EXISTS `sys_role`
(
    `id`            bigint unsigned        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
    `code`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色编码',
    `status`        tinyint unsigned       NOT NULL DEFAULT '0' COMMENT '状态：0：可用，1：禁用',
    `remark`        varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '备注',
    `creator_id`    bigint                 NOT NULL COMMENT '创建人Id',
    `create_time`   datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviser_id`    bigint                 NOT NULL COMMENT '修改人Id',
    `revision_time` datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `logic_del`     int                    NOT NULL DEFAULT '0' COMMENT '数据逻辑标识（0：正常，1：已删除）默认：0',
    `version`       int                    NOT NULL DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `SYS_ROLE_CODE_UNIQUE` (`code`) USING BTREE COMMENT '角色编码唯一'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC COMMENT = '系统角色信息表';

-- sys_role_menu_permission
CREATE TABLE IF NOT EXISTS `sys_role_menu_permission`
(
    `id`         bigint NOT NULL,
    `role_id`    bigint NOT NULL,
    `menu_id`    bigint NOT NULL,
    `permission` json DEFAULT NULL COMMENT '操作权限 JSON 数组，如 ["query","add"]；null/[] 表示仅可见',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- sys_spider
CREATE TABLE IF NOT EXISTS `sys_spider`
(
    `id`              bigint               NOT NULL AUTO_INCREMENT COMMENT '主键',
    `account`         varchar(32) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
    `name`            varchar(32) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
    `password`        varchar(64) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录密码',
    `phone`           varchar(20) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci                    DEFAULT NULL COMMENT '联系电话',
    `avatar`          varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '头像',
    `status`          tinyint(1)                              DEFAULT '1' COMMENT '状态：1正常，0禁用',
    `last_login_time` datetime                                DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip`   varchar(50) COLLATE utf8mb4_general_ci  DEFAULT NULL COMMENT '最后登录IP',
    `pwd_lock_until`  datetime                                DEFAULT NULL COMMENT '密码锁定截止时间',
    `logic_del`       int                  NOT NULL           DEFAULT '0' COMMENT '数据逻辑标识（0：正常，1：已删除）默认：0',
    `version`         int                  NOT NULL           DEFAULT '0' COMMENT '乐观锁',
    `creator_id`      bigint               NOT NULL COMMENT '创建人Id',
    `create_time`     datetime             NOT NULL           DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `reviser_id`      bigint               NOT NULL COMMENT '修改人Id',
    `revision_time`   datetime             NOT NULL           DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `IDX_SPIDER_ACCOUNT_UNIQUE` (`account`) USING BTREE COMMENT '登录账号唯一'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC COMMENT = '平台用户信息';

-- sys_spider_department_ref
CREATE TABLE IF NOT EXISTS `sys_spider_department_ref`
(
    `id`            bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `spider_id`     bigint          NOT NULL COMMENT '用户Id',
    `department_id` bigint unsigned NOT NULL COMMENT '部门Id',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = DYNAMIC COMMENT = '用户与部门关联表';

-- sys_spider_role_ref
CREATE TABLE IF NOT EXISTS `sys_spider_role_ref`
(
    `id`        bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `spider_id` bigint          NOT NULL COMMENT '用户Id',
    `role_id`   bigint unsigned NOT NULL COMMENT '角色Id',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC COMMENT = '系统用户与角色关联表';

-- novel_info（仅结构）
CREATE TABLE IF NOT EXISTS `novel_info`
(
    `id`            bigint unsigned        NOT NULL AUTO_INCREMENT,
    `name`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '名称',
    `path`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '地址',
    `creator_id`    bigint                 NOT NULL COMMENT '创建人用户Id',
    `create_time`   datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `revision_time` datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `logic_del`     tinyint unsigned       NOT NULL DEFAULT '0' COMMENT '数据逻辑标识（0：正常，1：已删除）默认：0',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC;

-- novel_chapter（仅结构）
CREATE TABLE IF NOT EXISTS `novel_chapter`
(
    `id`            bigint unsigned        NOT NULL AUTO_INCREMENT,
    `novel_id`      bigint                 NOT NULL,
    `name`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `path`          varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `content_style` varchar(255) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL,
    `status`        tinyint unsigned       NOT NULL DEFAULT '0' COMMENT '章节内容状态（0：未拉取，1：已拉取）',
    `create_time`   datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `modify_time`   datetime               NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC;

-- novel_content（仅结构）
CREATE TABLE IF NOT EXISTS `novel_content`
(
    `id`          bigint unsigned          NOT NULL AUTO_INCREMENT,
    `chapter_id`  bigint unsigned          NOT NULL,
    `content`     longtext CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `create_time` datetime                 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `modify_time` datetime                 NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `IDX_CONTENT_CHAPTER_UNIQUE` (`chapter_id`) USING BTREE COMMENT '章节唯一索引'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  ROW_FORMAT = DYNAMIC;

-- video_performer（仅结构）
CREATE TABLE IF NOT EXISTS `video_performer`
(
    `id`           bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `name`         varchar(128)    NOT NULL COMMENT '姓名',
    `zh_cn_name`   varchar(128)            DEFAULT NULL COMMENT '中文名',
    `en_us_name`   varchar(128)            DEFAULT NULL COMMENT '英文名',
    `birthday`     date                    DEFAULT NULL COMMENT '出生日期',
    `debut_date`   date                    DEFAULT NULL COMMENT '出道日期',
    `height`       int                     DEFAULT NULL COMMENT '身高',
    `bust`         double unsigned         DEFAULT NULL COMMENT '胸围',
    `waist`        double unsigned         DEFAULT NULL COMMENT '腰围',
    `hips`         double unsigned         DEFAULT NULL COMMENT '臀围',
    `cup`          char(2) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '罩杯',
    `hobby`        varchar(255)            DEFAULT NULL COMMENT '爱好',
    `remark`       varchar(255)            DEFAULT NULL COMMENT '备注',
    `gmt_creator`  bigint                  DEFAULT NULL COMMENT '创建者用户Id',
    `gmt_create`   datetime                DEFAULT NULL COMMENT '创建时间',
    `gmt_modified` datetime                DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `VIDEO_PERFORMER_NAME_UNIQUE_IDX` (`name`) USING BTREE COMMENT '演员姓名唯一'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT = '演员信息表';

-- video_taste（仅结构）
CREATE TABLE IF NOT EXISTS `video_taste`
(
    `id`           bigint unsigned         NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `number`       varchar(32) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci          DEFAULT NULL COMMENT '车牌号',
    `name`         varchar(128) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '名称',
    `release_date` date                             DEFAULT NULL COMMENT '发行时间',
    `rating`       tinyint unsigned                 DEFAULT NULL COMMENT '评分',
    `magnet_uri`   varchar(2048) CHARACTER
        SET
        utf8mb4 COLLATE utf8mb4_0900_ai_ci          DEFAULT NULL COMMENT 'BT链接或下载口令',
    `status`       tinyint unsigned        NOT NULL DEFAULT '0' COMMENT '状态，0：未下载，1：已下载，2：已观看',
    `preview_img`  json                             DEFAULT NULL COMMENT '视频图片预览',
    `gmt_creator`  bigint                  NOT NULL COMMENT '创建者用户Id',
    `gmt_create`   datetime                NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` datetime                NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `IDX_TASTE_NUMBER_UNIQUE` (`number`) USING BTREE COMMENT '车牌号唯一'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = DYNAMIC COMMENT = '视频 - 情趣视频表';

-- video_taste_performer_ref（仅结构）
CREATE TABLE IF NOT EXISTS `video_taste_performer_ref`
(
    `id`           bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `taste_id`     bigint unsigned NOT NULL COMMENT '视频Id',
    `performer_id` bigint unsigned NOT NULL COMMENT '演员Id',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- work_overtime
CREATE TABLE IF NOT EXISTS `work_overtime`
(
    `id`           bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `start_time`   datetime        NOT NULL COMMENT '开始时间',
    `end_time`     datetime        NOT NULL COMMENT '结束时间',
    `duration`     int             NOT NULL COMMENT '加班时长，单位：小时',
    `project_code` varchar(255) DEFAULT NULL COMMENT '项目编码',
    `project`      varchar(255) DEFAULT NULL COMMENT '项目名称',
    `work`         varchar(255) DEFAULT NULL COMMENT '工作内容',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 初始化数据
-- ---------------------------------------------------------------------------
-- sys_dict
INSERT INTO `sys_dict` (`id`, `code`, `type`, `structure`, `desc`, `creator_id`, `create_time`, `reviser_id`,
                        `revision_time`, `logic_del`, `version`)
VALUES (1, 'sys_menu_permission', 0, 0, '菜单权限字典字典数据', -1, '2024-08-21 10:44:12', -1, '2026-11-13 09:52:07', 0,
        0);

-- sys_dict_item
INSERT INTO `sys_dict_item` (`id`, `dict_id`, `parent_id`, `val`, `name`, `desc`, `sort`, `allow_mdf`, `allow_del`,
                             `logic_del`)
VALUES (1, 1, 0, 'query', '查询', NULL, 1.00, 0, 0, 0),
       (2, 1, 0, 'add', '新增', NULL, 1.00, 0, 0, 0),
       (3, 1, 0, 'modify', '修改', NULL, 1.00, 0, 0, 0),
       (4, 1, 0, 'delete', '删除', NULL, 1.00, 0, 0, 0);

-- sys_menu
INSERT INTO `sys_menu` (`id`, `parent_id`, `type`, `name`, `path`, `redirect`, `component`, `title`, `hidden`,
                        `always_show`, `icon`, `no_cache`, `breadcrumb`, `affix`, `no_tags_view`, `active_menu`,
                        `can_to`, `permission`, `perm_key`, `status`, `sort`, `creator_id`, `create_time`, `reviser_id`,
                        `revision_time`, `logic_del`, `version`)
VALUES (101, 0, 2, '仪表盘', '/dashboard', NULL, NULL, NULL, 0, 0,
        'i-lucide-layout-dashboard', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'dashboard:', 1, 2, -1, '2026-03-20 16:23:18', -1, '2026-12-10 16:57:06', 0, 0),
       (102, 0, 2, '数据分析', '/analytics', NULL, NULL, NULL, 0, 0, 'i-lucide-chart-spline', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'analysis:', 1, 3, -1, '2026-03-20 16:23:17', -1, '2026-12-10 16:57:06', 0, 0),
       (103, 0, 1, '书籍', '/book', NULL, NULL, NULL, 0, 0, 'i-lucide-book', 0, 1, 0, 0, NULL, 0, '[]', '', 1, 4, -1,
        '2026-03-20 16:23:17', -1, '2026-12-10 16:57:06', 0, 0),
       (104, 0, 1, '视频', '/video', NULL, NULL, NULL, 0, 0, 'i-lucide-file-video-camera', 0, 1, 0, 0, NULL, 0, '[]',
        '', 1, 5, -1, '2026-03-20 16:23:17', -1, '2026-12-10 16:57:06', 0, 0),
       (105, 0, 2, '系统设置', '/settings', NULL, NULL, NULL, 0, 0, 'i-lucide-settings', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'sys:setting', 1, 6, -1, '2026-03-20 16:23:18', -1, '2026-12-10 16:57:06', 0, 0),
       (106, 0, 1, '系统管理', '/system', NULL, NULL, NULL, 0, 0, 'i-heroicons-squares-plus', 0, 1, 0, 0, NULL, 0, '[]',
        '', 1, 7, -1, '2026-04-14 14:38:23', -1, '2026-12-10 16:57:06', 0, 0),
       (100000, 103, 2, '小说列表', '/book/novel', NULL, NULL, NULL, 0, 0,
        'i-lucide-book-text', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'novel:list', 1, 1, -1, '2026-03-20 16:23:18', -1, '2026-12-10 16:57:06', 0, 0),
       (100001, 103, 2, '网页数据采集', '/crawl/webpage', NULL, NULL, NULL, 0, 0,
        'i-lucide-settings', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'book:collect', 1, 2, -1, '2026-10-20 11:19:54', -1, '2026-12-10 16:57:06', 0, 0),
       (100002, 104, 2, '情趣', '/video/taste', NULL, NULL, NULL, 0, 0,
        'i-lucide-clapperboard', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'video:list', 1, 1, -1, '2026-03-20 16:23:18', -1, '2026-12-10 16:57:06', 0, 0),
       (100003, 104, 2, '演员', '/video/performer', NULL, NULL, NULL, 0, 0,
        'i-lucide-users-round', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'video:performer', 1, 2, -1, '2026-03-20 16:23:18', -1, '2026-12-10 16:57:06', 0, 0),
       (100004, 106, 2, '用户管理', '/system/user', NULL, NULL, NULL, 0, 0,
        'i-heroicons-users', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'sys:user:mgt', 1, 2, -1, '2026-03-20 16:23:17', -1, '2026-12-10 16:57:06', 0, 0),
       (100005, 106, 2, '角色管理', '/system/role', NULL, NULL, NULL, 0, 0,
        'i-heroicons-user-group', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'sys:role:mgt', 1, 1, -1, '2026-03-20 16:23:17', -1, '2026-12-10 16:57:06', 0, 0),
       (100006, 106, 2, '菜单管理', '/system/menu', NULL, NULL, NULL, 0, 0,
        'i-heroicons-adjustments-horizontal', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'sys:menu:mgt', 1, 3, -1, '2026-03-20 16:23:17', -1, '2026-12-10 16:57:06', 0, 0),
       (100007, 106, 2, '字典管理', '/system/dict', NULL, NULL, NULL, 0, 0,
        'i-lucide-settings', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'sys:dict:mgt', 1, 5, -1, '2026-11-04 17:08:23', -1, '2026-12-10 16:57:06', 0, 0),
       (100008, 106, 2, '部门管理', '/system/department', NULL, NULL, NULL, 0, 0,
        'i-heroicons-building-library', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]', 'sys:department:mgt', 1, 4, -1, '2026-11-05 11:13:15', -1, '2026-12-10 16:57:06', 0, 0),
       (100009, 106, 2, '操作日志', '/system/oper-log', NULL, NULL, NULL, 0, 0,
        'i-heroicons-clipboard-document-list', 0, 1, 0, 0, NULL, 0,
        '[
          \"query\",
          \"delete\"
        ]', 'sys:operlog:mgt', 1, 6, -1, '2026-12-11 16:00:15', -1, '2026-12-11 16:00:15', 0, 0);

-- sys_menu_name
INSERT INTO `sys_menu_name` (`id`, `menu_id`, `i18n_id`, `name`)
VALUES (1810569687193424056, 100004, 0, '用户管理'),
       (1810569687193424057, 100004, 1, 'User Management'),
       (1810569687193424058, 100005, 0, '角色管理'),
       (1810569687193424059, 100005, 1, 'Role Management'),
       (1810569687193424060, 100006, 0, '菜单管理'),
       (1810569687193424061, 100006, 1, 'Menu Management'),
       (1810569687193424062, 103, 0, '书籍'),
       (1810569687193424063, 103, 1, 'Books'),
       (1810569687193424064, 104, 0, '视频'),
       (1810569687193424065, 104, 1, 'Videos'),
       (1810569687193424066, 102, 0, '数据分析'),
       (1810569687193424067, 102, 1, 'Analytics'),
       (1810569687193424068, 105, 0, '系统设置'),
       (1810569687193424069, 105, 1, 'System Settings'),
       (1810569687193424070, 100000, 0, '小说列表'),
       (1810569687193424071, 100000, 1, 'Novels'),
       (1810569687193424072, 100002, 0, '情趣'),
       (1810569687193424073, 100002, 1, 'Tastes'),
       (1810569687193424074, 101, 0, '仪表盘'),
       (1810569687193424075, 101, 1, 'Dashboard'),
       (1810569687193424076, 100003, 0, '演员'),
       (1810569687193424077, 100003, 1, 'Performer'),
       (1810569687193424078, 106, 0, '系统管理'),
       (1810569687193424079, 106, 1, 'System Management'),
       (2112384067118260226, 100001, 0, '网页数据采集'),
       (2112384067185369090, 100001, 1, 'Web Page Data Collect'),
       (2117909088678866945, 100007, 0, '字典管理'),
       (2117909088678866946, 100007, 1, 'Dict Management'),
       (2118179809145643010, 100008, 0, '部门管理'),
       (2118179809145643011, 100008, 1, 'Department Management'),
       (2200000000000000001, 100009, 0, '操作日志'),
       (2200000000000000002, 100009, 1, 'Operation Log');

-- sys_role
INSERT INTO `sys_role` (`id`, `name`, `code`, `status`, `remark`, `creator_id`, `create_time`, `reviser_id`,
                        `revision_time`, `logic_del`, `version`)
VALUES (1, '管理员', 'ADMIN', 0, '不可删除，不可修改。', -1, '2023-07-21 16:43:05', -1, '2024-11-27 11:04:49', 0, 0),
       (2, '普通用户', 'NORMAL_USER', 0, '不可删除，不可修改。', -1, '2023-07-21 16:44:04', -1, '2024-11-28 17:36:15', 0,
        0);

-- sys_role_menu_permission
INSERT INTO `sys_role_menu_permission` (`id`, `role_id`, `menu_id`, `permission`)
VALUES (2130928427212054529, 1, 101,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660353, 1, 102,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660354, 1, 103, NULL),
       (2130928429858660355, 1, 100000,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660356, 1, 100001,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660357, 1, 104, NULL),
       (2130928429858660358, 1, 100002,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660359, 1, 100003,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660360, 1, 105,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660361, 1, 106, NULL),
       (2130928429858660362, 1, 100005,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660363, 1, 100004,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660364, 1, 100006,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660365, 1, 100008,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2130928429858660366, 1, 100007,
        '[
          \"query\",
          \"add\",
          \"modify\",
          \"delete\"
        ]'),
       (2131204654464323585, 2, 101, NULL),
       (2131204654464323586, 2, 102, NULL),
       (2131204654464323587, 2, 103, NULL),
       (2131204654464323588, 2, 100000, NULL),
       (2131204654464323589, 2, 104, NULL),
       (2131204654464323590, 2, 100002, NULL),
       (2200000000000000003, 1, 100009,
        '[
          \"query\",
          \"delete\"
        ]');

-- sys_spider
INSERT INTO `sys_spider` (`id`, `account`, `name`, `password`, `phone`, `avatar`, `status`, `last_login_time`,
                          `last_login_ip`, `pwd_lock_until`, `logic_del`, `version`, `creator_id`, `create_time`,
                          `reviser_id`, `revision_time`)
VALUES (-1, 'admin', '超级管理员', '$2a$10$y78YNdVaRvrUTRYkoE7b3OAjoI6m5z7Gt8yJmLmR10qFvlL4tFkPm', '18545963210', NULL,
        1, '2026-12-15 10:13:33', '192.168.0.191', NULL, 0, 0, -1, '2021-04-23 14:52:36', -1, '2026-12-15 10:13:32');

-- sys_spider_department_ref（部门初始化数据已清空，暂无关联）

-- sys_spider_role_ref
INSERT INTO `sys_spider_role_ref` (`id`, `spider_id`, `role_id`)
VALUES (1858808035934248964, -1, 1);

SET
    FOREIGN_KEY_CHECKS = 1;