-- 店铺关联平台分类
ALTER TABLE ce_shop ADD COLUMN category_id BIGINT COMMENT '平台分类ID(关联ce_category.id)' AFTER category;
CREATE INDEX idx_shop_category ON ce_shop(category_id);
