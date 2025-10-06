-- 为客户表添加默认短信内容字段
ALTER TABLE customer ADD COLUMN default_sms_content VARCHAR(500) COMMENT '默认短信内容';

