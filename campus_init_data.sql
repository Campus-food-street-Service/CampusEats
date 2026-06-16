-- =============================================
-- CampusEats 初始化数据脚本
-- 包含：角色、菜单、字典类型、字典数据
-- =============================================

-- =============================================
-- 1. 角色初始化 (role_id 从 100 开始)
-- =============================================

-- 商家角色
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
VALUES (100, '商家', 'merchant', 3, '1', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '校园外卖商家角色');

-- 骑手角色
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
VALUES (101, '骑手', 'rider', 4, '1', 1, 1, '0', '0', 'admin', sysdate(), '', NULL, '校园外卖骑手角色');


-- =============================================
-- 2. 菜单初始化 (menu_id 从 2000 开始)
-- =============================================

-- ---------- 一级目录 ----------
-- 校园外卖管理（顶级目录）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2000, '校园外卖管理', 0, 5, 'campus', NULL, NULL, 1, 0, 'M', '0', '0', '', 'shopping', 'admin', sysdate(), '', NULL, '校园外卖管理目录');

-- ---------- 二级菜单（C类型） ----------
-- 商家管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2001, '商家管理', 2000, 1, 'merchant', 'campus/merchant/index', NULL, 1, 0, 'C', '0', '0', 'campus:merchant:list', 'peoples', 'admin', sysdate(), '', NULL, '商家管理菜单');

-- 骑手管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2002, '骑手管理', 2000, 2, 'rider', 'campus/rider/index', NULL, 1, 0, 'C', '0', '0', 'campus:rider:list', 'peoples', 'admin', sysdate(), '', NULL, '骑手管理菜单');

-- 分类管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2003, '分类管理', 2000, 3, 'category', 'campus/category/index', NULL, 1, 0, 'C', '0', '0', 'campus:category:list', 'tree-table', 'admin', sysdate(), '', NULL, '分类管理菜单');

-- 菜品管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2004, '菜品管理', 2000, 4, 'dish', 'campus/dish/index', NULL, 1, 0, 'C', '0', '0', 'campus:dish:list', 'form', 'admin', sysdate(), '', NULL, '菜品管理菜单');

-- 订单管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2005, '订单管理', 2000, 5, 'order', 'campus/order/index', NULL, 1, 0, 'C', '0', '0', 'campus:order:list', 'list', 'admin', sysdate(), '', NULL, '订单管理菜单');

-- ---------- 商家管理 按钮（F类型） ----------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2101, '商家查询', 2001, 1, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:merchant:query', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2102, '商家新增', 2001, 2, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:merchant:add', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2103, '商家修改', 2001, 3, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:merchant:edit', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2104, '商家删除', 2001, 4, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:merchant:remove', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2105, '商家导出', 2001, 5, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:merchant:export', '#', 'admin', sysdate(), '', NULL, '');

-- ---------- 骑手管理 按钮（F类型） ----------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2111, '骑手查询', 2002, 1, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:rider:query', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2112, '骑手新增', 2002, 2, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:rider:add', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2113, '骑手修改', 2002, 3, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:rider:edit', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2114, '骑手删除', 2002, 4, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:rider:remove', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2115, '骑手导出', 2002, 5, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:rider:export', '#', 'admin', sysdate(), '', NULL, '');

-- ---------- 分类管理 按钮（F类型） ----------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2121, '分类查询', 2003, 1, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:category:query', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2122, '分类新增', 2003, 2, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:category:add', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2123, '分类修改', 2003, 3, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:category:edit', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2124, '分类删除', 2003, 4, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:category:remove', '#', 'admin', sysdate(), '', NULL, '');

-- ---------- 菜品管理 按钮（F类型） ----------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2131, '菜品查询', 2004, 1, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:dish:query', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2132, '菜品新增', 2004, 2, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:dish:add', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2133, '菜品修改', 2004, 3, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:dish:edit', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2134, '菜品删除', 2004, 4, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:dish:remove', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2135, '菜品导出', 2004, 5, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:dish:export', '#', 'admin', sysdate(), '', NULL, '');

-- 社区管理
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2006, '社区管理', 2000, 6, 'community', 'campus/community/index', NULL, 1, 0, 'C', '0', '0', 'campus:community:list', 'forum', 'admin', sysdate(), '', NULL, '社区管理菜单');

-- ---------- 订单管理 按钮（F类型） ----------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2141, '订单查询', 2005, 1, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:order:query', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2142, '订单修改', 2005, 2, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:order:edit', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2143, '订单删除', 2005, 3, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:order:remove', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2144, '订单导出', 2005, 4, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:order:export', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2145, '订单派送', 2005, 5, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:order:dispatch', '#', 'admin', sysdate(), '', NULL, '');

-- ---------- 社区管理 按钮（F类型） ----------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2151, '帖子查询', 2006, 1, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:community:query', '#', 'admin', sysdate(), '', NULL, '');

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2152, '帖子删除', 2006, 2, '', NULL, NULL, 1, 0, 'F', '0', '0', 'campus:community:remove', '#', 'admin', sysdate(), '', NULL, '');


-- =============================================
-- 3. 角色菜单关联（sys_role_menu）
-- =============================================

-- 商家角色(100) 菜单权限：商家管理、分类管理、菜品管理、订单管理（查看）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100, 2000),
(100, 2001), (100, 2101), (100, 2102), (100, 2103), (100, 2104), (100, 2105),
(100, 2003), (100, 2121), (100, 2122), (100, 2123), (100, 2124),
(100, 2004), (100, 2131), (100, 2132), (100, 2133), (100, 2134), (100, 2135),
(100, 2005), (100, 2141);

-- 骑手角色(101) 菜单权限：订单管理（查看、派送）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101, 2000),
(101, 2005), (101, 2141), (101, 2142), (101, 2145);


-- =============================================
-- 4. 字典类型初始化 (dict_type 以 ce_ 开头)
-- =============================================

-- 订单状态
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (100, '订单状态', 'ce_order_status', '0', 'admin', sysdate(), '', NULL, '校园外卖订单状态列表');

-- 商家状态
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (101, '商家状态', 'ce_merchant_status', '0', 'admin', sysdate(), '', NULL, '校园外卖商家状态列表');

-- 骑手状态
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (102, '骑手状态', 'ce_rider_status', '0', 'admin', sysdate(), '', NULL, '校园外卖骑手状态列表');

-- 菜品状态
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (103, '菜品状态', 'ce_dish_status', '0', 'admin', sysdate(), '', NULL, '校园外卖菜品状态列表');

-- 支付方式
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (104, '支付方式', 'ce_pay_type', '0', 'admin', sysdate(), '', NULL, '校园外卖支付方式列表');

-- 分类类型
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (105, '分类类型', 'ce_category_type', '0', 'admin', sysdate(), '', NULL, '校园外卖分类类型列表');

-- 订单派送状态
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (106, '配送状态', 'ce_delivery_status', '0', 'admin', sysdate(), '', NULL, '校园外卖配送状态列表');

-- 店铺审核状态
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark)
VALUES (107, '店铺审核状态', 'ce_shop_status', '0', 'admin', sysdate(), '', NULL, '校园外卖店铺审核状态列表');


-- =============================================
-- 5. 字典数据初始化
-- =============================================

-- ---------- 订单状态 ce_order_status ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '待付款', '0', 'ce_order_status', '', 'info', 'N', '0', 'admin', sysdate(), '', NULL, '待付款');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '待接单', '1', 'ce_order_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '待接单');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (3, '已接单', '2', 'ce_order_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '已接单');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (4, '制作中', '3', 'ce_order_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '制作中');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (5, '配送中', '4', 'ce_order_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '配送中');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (6, '已完成', '5', 'ce_order_status', '', 'success', 'Y', '0', 'admin', sysdate(), '', NULL, '已完成');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (7, '已取消', '6', 'ce_order_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '已取消');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (8, '退款中', '7', 'ce_order_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '退款中');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (9, '已退款', '8', 'ce_order_status', '', 'info', 'N', '0', 'admin', sysdate(), '', NULL, '已退款');

-- ---------- 商家状态 ce_merchant_status ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '营业中', '0', 'ce_merchant_status', '', 'success', 'Y', '0', 'admin', sysdate(), '', NULL, '营业中');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '休息中', '1', 'ce_merchant_status', '', 'info', 'N', '0', 'admin', sysdate(), '', NULL, '休息中');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (3, '已关闭', '2', 'ce_merchant_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '已关闭');

-- ---------- 骑手状态 ce_rider_status ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '在线', '0', 'ce_rider_status', '', 'success', 'Y', '0', 'admin', sysdate(), '', NULL, '在线');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '忙碌', '1', 'ce_rider_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '忙碌');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (3, '离线', '2', 'ce_rider_status', '', 'info', 'N', '0', 'admin', sysdate(), '', NULL, '离线');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (4, '休息中', '3', 'ce_rider_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '休息中');

-- ---------- 菜品状态 ce_dish_status ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '在售', '0', 'ce_dish_status', '', 'success', 'Y', '0', 'admin', sysdate(), '', NULL, '在售');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '停售', '1', 'ce_dish_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '停售');

-- ---------- 支付方式 ce_pay_type ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '微信支付', '1', 'ce_pay_type', '', 'success', 'Y', '0', 'admin', sysdate(), '', NULL, '微信支付');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '支付宝', '2', 'ce_pay_type', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '支付宝');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (3, '校园卡', '3', 'ce_pay_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '校园卡支付');

-- ---------- 分类类型 ce_category_type ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '菜品分类', '1', 'ce_category_type', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '菜品分类');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '店铺分类', '2', 'ce_category_type', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '店铺分类');

-- ---------- 配送状态 ce_delivery_status ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '待分配', '0', 'ce_delivery_status', '', 'info', 'Y', '0', 'admin', sysdate(), '', NULL, '待分配骑手');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '待取餐', '1', 'ce_delivery_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '骑手待取餐');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (3, '配送中', '2', 'ce_delivery_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '骑手配送中');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (4, '已送达', '3', 'ce_delivery_status', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '已送达');

-- ---------- 店铺审核状态 ce_shop_status ----------
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (1, '待审核', '0', 'ce_shop_status', '', 'warning', 'Y', '0', 'admin', sysdate(), '', NULL, '待审核');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (2, '已通过', '1', 'ce_shop_status', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '审核通过');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, update_by, update_time, remark)
VALUES (3, '已拒绝', '2', 'ce_shop_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '审核拒绝');
