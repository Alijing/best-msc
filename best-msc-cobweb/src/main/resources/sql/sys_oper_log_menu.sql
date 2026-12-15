-- =============================================================================
-- 操作日志菜单初始化（幂等）
-- 父级：系统管理 id=106
-- path：/system/oper-log
-- permKey：sys:operlog:mgt
-- permission：["query","delete"]
-- =============================================================================

-- 1. 菜单
INSERT INTO `sys_menu` (
    `id`, `parent_id`, `type`, `name`, `path`, `redirect`, `component`, `title`,
    `hidden`, `always_show`, `icon`, `no_cache`, `breadcrumb`, `affix`, `no_tags_view`,
    `active_menu`, `can_to`, `permission`, `perm_key`, `status`, `sort`,
    `creator_id`, `create_time`, `reviser_id`, `revision_time`, `logic_del`, `version`
)
SELECT
    100009,
    106,
    2,
    '操作日志',
    '/system/oper-log',
    NULL,
    NULL,
    NULL,
    0,
    0,
    'i-heroicons-clipboard-document-list',
    0,
    1,
    0,
    0,
    NULL,
    0,
    CAST('["query","delete"]' AS JSON),
    'sys:operlog:mgt',
    1,
    6,
    -1,
    NOW(),
    -1,
    NOW(),
    0,
    0
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_menu`
    WHERE `path` = '/system/oper-log' AND `logic_del` = 0
);

-- 2. 菜单多语言名称（0=中文，1=英文）
INSERT INTO `sys_menu_name` (`id`, `menu_id`, `i18n_id`, `name`)
SELECT 2200000000000000001, m.`id`, 0, '操作日志'
FROM `sys_menu` m
WHERE m.`path` = '/system/oper-log' AND m.`logic_del` = 0
  AND NOT EXISTS (
      SELECT 1 FROM `sys_menu_name` n
      WHERE n.`menu_id` = m.`id` AND n.`i18n_id` = 0
  );

INSERT INTO `sys_menu_name` (`id`, `menu_id`, `i18n_id`, `name`)
SELECT 2200000000000000002, m.`id`, 1, 'Operation Log'
FROM `sys_menu` m
WHERE m.`path` = '/system/oper-log' AND m.`logic_del` = 0
  AND NOT EXISTS (
      SELECT 1 FROM `sys_menu_name` n
      WHERE n.`menu_id` = m.`id` AND n.`i18n_id` = 1
  );

-- 3. 授权给管理员角色（role_id = 1 / ADMIN）
INSERT INTO `sys_role_menu_permission` (`id`, `role_id`, `menu_id`, `permission`)
SELECT
    2200000000000000003,
    1,
    m.`id`,
    CAST('["query","delete"]' AS JSON)
FROM `sys_menu` m
WHERE m.`path` = '/system/oper-log' AND m.`logic_del` = 0
  AND NOT EXISTS (
      SELECT 1 FROM `sys_role_menu_permission` r
      WHERE r.`role_id` = 1 AND r.`menu_id` = m.`id`
  );
