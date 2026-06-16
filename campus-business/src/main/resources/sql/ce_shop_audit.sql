-- ========================================
-- 店铺审核功能: 增加审核相关字段和字典数据
-- ========================================

-- 1. ce_shop 表增加 reject_reason 列
ALTER TABLE ce_shop ADD COLUMN reject_reason VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因' AFTER status;

-- 2. 修改 status 字段注释为审核状态
ALTER TABLE ce_shop MODIFY COLUMN status TINYINT DEFAULT 0 COMMENT '审核状态: 0-待审核, 1-审核通过, 2-审核拒绝';

-- 3. 字典类型: ce_shop_status
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark)
VALUES (200, '店铺审核状态', 'ce_shop_status', '0', 'admin', SYSDATE(), '店铺审核状态列表')
ON DUPLICATE KEY UPDATE dict_name = '店铺审核状态';

-- 4. 字典数据: ce_shop_status
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
  (1, '待审核', '0', 'ce_shop_status', '', 'warning', 'N', '0', 'admin', SYSDATE(), '待审核'),
  (2, '审核通过', '1', 'ce_shop_status', '', 'success', 'N', '0', 'admin', SYSDATE(), '审核通过'),
  (3, '审核拒绝', '2', 'ce_shop_status', '', 'danger',  'N', '0', 'admin', SYSDATE(), '审核拒绝')
ON DUPLICATE KEY UPDATE dict_label = VALUES(dict_label);
