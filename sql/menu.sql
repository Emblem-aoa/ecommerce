-- ============================================================
-- 电商运营系统 菜单配置脚本
-- 数据库：ry-vue    端口：3307
-- 作用：在侧边栏新增「电商管理」目录，下挂 5 个业务菜单及 25 个按钮权限
-- 说明：本脚本只操作 sys_menu 与 sys_role_menu，不改动任何业务表数据
-- 编号规划：
--   2000            一级目录「电商管理」
--   2001 ~ 2005     五个二级菜单
--   3x01 ~ 3x05     各模块的按钮权限（x 对应二级菜单序号）
-- ============================================================

USE `ry-vue`;

SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 一、清理旧的同名菜单（可重复执行，避免主键冲突）
--     仅清理本脚本创建的 2000~2005、2101~2105、2201~2205、
--     2301~2305、2401~2405、2501~2505，不影响 RuoYi 原有菜单
-- ------------------------------------------------------------
DELETE FROM `sys_role_menu` WHERE `menu_id` IN (
    2000, 2001, 2002, 2003, 2004, 2005,
    2101, 2102, 2103, 2104, 2105,
    2201, 2202, 2203, 2204, 2205,
    2301, 2302, 2303, 2304, 2305,
    2401, 2402, 2403, 2404, 2405,
    2501, 2502, 2503, 2504, 2505
);
DELETE FROM `sys_menu` WHERE `menu_id` IN (
    2000, 2001, 2002, 2003, 2004, 2005,
    2101, 2102, 2103, 2104, 2105,
    2201, 2202, 2203, 2204, 2205,
    2301, 2302, 2303, 2304, 2305,
    2401, 2402, 2403, 2404, 2405,
    2501, 2502, 2503, 2504, 2505
);

-- ------------------------------------------------------------
-- 二、一级目录：电商管理
--     menu_type = M（目录），parent_id = 0（顶级）
-- ------------------------------------------------------------
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2000, '电商管理', 0, 5, 'ecommerce', NULL, 1, 0, 'M', '0', '0', '', 'shopping', 'admin', SYSDATE(), '电商运营系统一级目录');

-- ------------------------------------------------------------
-- 三、二级菜单（menu_type = C）
--     组件路径与前端 views 目录严格对应，页面无需任何改动：
--       views/good/good/index.vue        -> good/good/index
--       views/good/type/index.vue        -> good/type/index
--       views/order/main/index.vue       -> order/main/index
--       views/order/item/index.vue       -> order/item/index
--       views/qcluser/qcluser/index.vue  -> qcluser/qcluser/index
-- ------------------------------------------------------------
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `route_name`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2001, '商品管理', 2000, 1, 'good',      'good/good/index',       'Good',      1, 0, 'C', '0', '0', 'good:good:list',       'list',     'admin', SYSDATE(), '商品管理菜单'),
(2002, '商品分类', 2000, 2, 'goodtype',  'good/type/index',       'GoodType',  1, 0, 'C', '0', '0', 'good:type:list',       'tree',     'admin', SYSDATE(), '商品分类菜单'),
(2003, '订单管理', 2000, 3, 'ordermain', 'order/main/index',      'OrderMain', 1, 0, 'C', '0', '0', 'order:main:list',      'form',     'admin', SYSDATE(), '订单主表菜单'),
(2004, '订单明细', 2000, 4, 'orderitem', 'order/item/index',      'OrderItem', 1, 0, 'C', '0', '0', 'order:item:list',      'documentation', 'admin', SYSDATE(), '订单明细菜单'),
(2005, '用户管理', 2000, 5, 'qcluser',   'qcluser/qcluser/index', 'QclUser',   1, 0, 'C', '0', '0', 'qcluser:qcluser:list', 'peoples',  'admin', SYSDATE(), '电商用户菜单');

-- ------------------------------------------------------------
-- 四、按钮权限（menu_type = F）
-- ------------------------------------------------------------

-- 商品管理按钮（父级 2001）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`create_by`,`create_time`) VALUES
(2101, '商品查询', 2001, 1, '', NULL, 1, 0, 'F', '0', '0', 'good:good:query',  'admin', SYSDATE()),
(2102, '商品新增', 2001, 2, '', NULL, 1, 0, 'F', '0', '0', 'good:good:add',    'admin', SYSDATE()),
(2103, '商品修改', 2001, 3, '', NULL, 1, 0, 'F', '0', '0', 'good:good:edit',   'admin', SYSDATE()),
(2104, '商品删除', 2001, 4, '', NULL, 1, 0, 'F', '0', '0', 'good:good:remove', 'admin', SYSDATE()),
(2105, '商品导出', 2001, 5, '', NULL, 1, 0, 'F', '0', '0', 'good:good:export', 'admin', SYSDATE());

-- 商品分类按钮（父级 2002）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`create_by`,`create_time`) VALUES
(2201, '分类查询', 2002, 1, '', NULL, 1, 0, 'F', '0', '0', 'good:type:query',  'admin', SYSDATE()),
(2202, '分类新增', 2002, 2, '', NULL, 1, 0, 'F', '0', '0', 'good:type:add',    'admin', SYSDATE()),
(2203, '分类修改', 2002, 3, '', NULL, 1, 0, 'F', '0', '0', 'good:type:edit',   'admin', SYSDATE()),
(2204, '分类删除', 2002, 4, '', NULL, 1, 0, 'F', '0', '0', 'good:type:remove', 'admin', SYSDATE()),
(2205, '分类导出', 2002, 5, '', NULL, 1, 0, 'F', '0', '0', 'good:type:export', 'admin', SYSDATE());

-- 订单主表按钮（父级 2003）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`create_by`,`create_time`) VALUES
(2301, '订单查询', 2003, 1, '', NULL, 1, 0, 'F', '0', '0', 'order:main:query',  'admin', SYSDATE()),
(2302, '订单新增', 2003, 2, '', NULL, 1, 0, 'F', '0', '0', 'order:main:add',    'admin', SYSDATE()),
(2303, '订单修改', 2003, 3, '', NULL, 1, 0, 'F', '0', '0', 'order:main:edit',   'admin', SYSDATE()),
(2304, '订单删除', 2003, 4, '', NULL, 1, 0, 'F', '0', '0', 'order:main:remove', 'admin', SYSDATE()),
(2305, '订单导出', 2003, 5, '', NULL, 1, 0, 'F', '0', '0', 'order:main:export', 'admin', SYSDATE());

-- 订单明细按钮（父级 2004）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`create_by`,`create_time`) VALUES
(2401, '明细查询', 2004, 1, '', NULL, 1, 0, 'F', '0', '0', 'order:item:query',  'admin', SYSDATE()),
(2402, '明细新增', 2004, 2, '', NULL, 1, 0, 'F', '0', '0', 'order:item:add',    'admin', SYSDATE()),
(2403, '明细修改', 2004, 3, '', NULL, 1, 0, 'F', '0', '0', 'order:item:edit',   'admin', SYSDATE()),
(2404, '明细删除', 2004, 4, '', NULL, 1, 0, 'F', '0', '0', 'order:item:remove', 'admin', SYSDATE()),
(2405, '明细导出', 2004, 5, '', NULL, 1, 0, 'F', '0', '0', 'order:item:export', 'admin', SYSDATE());

-- 电商用户按钮（父级 2005）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`create_by`,`create_time`) VALUES
(2501, '用户查询', 2005, 1, '', NULL, 1, 0, 'F', '0', '0', 'qcluser:qcluser:query',  'admin', SYSDATE()),
(2502, '用户新增', 2005, 2, '', NULL, 1, 0, 'F', '0', '0', 'qcluser:qcluser:add',    'admin', SYSDATE()),
(2503, '用户修改', 2005, 3, '', NULL, 1, 0, 'F', '0', '0', 'qcluser:qcluser:edit',   'admin', SYSDATE()),
(2504, '用户删除', 2005, 4, '', NULL, 1, 0, 'F', '0', '0', 'qcluser:qcluser:remove', 'admin', SYSDATE()),
(2505, '用户导出', 2005, 5, '', NULL, 1, 0, 'F', '0', '0', 'qcluser:qcluser:export', 'admin', SYSDATE());

-- ------------------------------------------------------------
-- 五、角色授权
--     授给超级管理员(role_id=1) 与 普通角色(role_id=2)
-- ------------------------------------------------------------
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, `menu_id` FROM `sys_menu`
WHERE `menu_id` = 2000
   OR `menu_id` BETWEEN 2001 AND 2005
   OR `menu_id` BETWEEN 2101 AND 2105
   OR `menu_id` BETWEEN 2201 AND 2205
   OR `menu_id` BETWEEN 2301 AND 2305
   OR `menu_id` BETWEEN 2401 AND 2405
   OR `menu_id` BETWEEN 2501 AND 2505;

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 2, `menu_id` FROM `sys_menu`
WHERE `menu_id` = 2000
   OR `menu_id` BETWEEN 2001 AND 2005
   OR `menu_id` BETWEEN 2101 AND 2105
   OR `menu_id` BETWEEN 2201 AND 2205
   OR `menu_id` BETWEEN 2301 AND 2305
   OR `menu_id` BETWEEN 2401 AND 2405
   OR `menu_id` BETWEEN 2501 AND 2505;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 六、执行后验证（取消注释即可运行）
-- ------------------------------------------------------------
-- 1. 菜单结构：应为 6 条（1 目录 + 5 菜单）
-- SELECT menu_id, menu_name, parent_id, menu_type, path, component, perms
-- FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2005 ORDER BY menu_id;
--
-- 2. 按钮权限：应为 25 条
-- SELECT COUNT(*) AS btn_count FROM sys_menu WHERE menu_type='F' AND menu_id >= 2101;
--
-- 3. 授权条数：role_id=1 应为 31 条（6 菜单 + 25 按钮）
-- SELECT role_id, COUNT(*) FROM sys_role_menu WHERE menu_id >= 2000 GROUP BY role_id;
--
-- 执行完成后：重启后端 -> 重新登录 -> 侧边栏出现「电商管理」。