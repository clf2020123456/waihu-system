-- ----------------------------
-- 菜单权限 SQL - OEM贴牌系统管理
-- ----------------------------

-- 父菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('OEM系统管理', 1, 10, 'oemSystem', 'system/oemSystem/index', 1, 0, 'C', '0', '0', 'system:oemSystem:list', 'system', 'admin', NOW(), '', NULL, 'OEM贴牌系统管理菜单');

-- 获取刚插入的菜单ID（需要手动替换 @menuId）
SET @menuId = LAST_INSERT_ID();

-- 查询按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('OEM系统查询', @menuId, 1, '#', '', 1, 0, 'F', '0', '0', 'system:oemSystem:query', '#', 'admin', NOW(), '', NULL, '');

-- 新增按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('OEM系统新增', @menuId, 2, '#', '', 1, 0, 'F', '0', '0', 'system:oemSystem:add', '#', 'admin', NOW(), '', NULL, '');

-- 修改按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('OEM系统修改', @menuId, 3, '#', '', 1, 0, 'F', '0', '0', 'system:oemSystem:edit', '#', 'admin', NOW(), '', NULL, '');

-- 删除按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('OEM系统删除', @menuId, 4, '#', '', 1, 0, 'F', '0', '0', 'system:oemSystem:remove', '#', 'admin', NOW(), '', NULL, '');

-- 导出按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('OEM系统导出', @menuId, 5, '#', '', 1, 0, 'F', '0', '0', 'system:oemSystem:export', '#', 'admin', NOW(), '', NULL, '');

