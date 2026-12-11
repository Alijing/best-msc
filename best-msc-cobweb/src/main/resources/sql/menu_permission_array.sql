-- 菜单按钮权限改为 JSON 数组方案：初始化叶子菜单默认可配置操作
-- type=2 菜单默认全量操作；目录统一为空数组

UPDATE sys_menu
SET permission = CAST('["query","add","modify","delete"]' AS JSON)
WHERE logic_del = 0
  AND type = 2;

UPDATE sys_menu
SET permission = CAST('[]' AS JSON)
WHERE logic_del = 0
  AND type = 1;

UPDATE sys_menu
SET permission = CAST('[]' AS JSON)
WHERE logic_del = 0
  AND permission IS NULL;
