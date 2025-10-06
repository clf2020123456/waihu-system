-- 为任务表添加是否使用默认短信标识字段
ALTER TABLE task ADD COLUMN use_default_sms CHAR(1) DEFAULT '0' COMMENT '是否使用默认短信（0=自定义统一短信 1=使用客户默认短信）';

