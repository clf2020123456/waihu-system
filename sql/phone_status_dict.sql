-- 添加电话状态字典类型
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) 
VALUES (100, '电话状态', 'phone_status', '0', 'admin', sysdate(), '电话拨打状态标签');

-- 添加电话状态字典数据
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) VALUES
(1000, 1, '未拨号', '未拨号', 'phone_status', '', 'default', 'N', '0', 'admin', sysdate(), '未拨打电话'),
(1001, 2, '已拨号', '已拨号', 'phone_status', '', 'info', 'N', '0', 'admin', sysdate(), '已拨打电话'),
(1002, 3, '已接通', '已接通', 'phone_status', '', 'success', 'N', '0', 'admin', sysdate(), '电话已接通'),
(1003, 4, '占线', '占线', 'phone_status', '', 'warning', 'N', '0', 'admin', sysdate(), '电话占线'),
(1004, 5, '无人接听', '无人接听', 'phone_status', '', 'warning', 'N', '0', 'admin', sysdate(), '无人接听'),
(1005, 6, '已挂断', '已挂断', 'phone_status', '', 'info', 'N', '0', 'admin', sysdate(), '已挂断电话'),
(1006, 7, '空号', '空号', 'phone_status', '', 'danger', 'N', '0', 'admin', sysdate(), '空号'),
(1007, 8, '关机', '关机', 'phone_status', '', 'danger', 'N', '0', 'admin', sysdate(), '手机关机');

