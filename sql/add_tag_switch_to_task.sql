-- 为任务表添加是否打标签的开关字段
ALTER TABLE task ADD COLUMN enable_tagging CHAR(1) DEFAULT '1' COMMENT '是否打标签（0否 1是）';

-- 更新现有数据，默认设置为启用打标签
UPDATE task SET enable_tagging = '1' WHERE enable_tagging IS NULL;
