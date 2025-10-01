-- 为任务表添加短信内容字段
ALTER TABLE `task` ADD COLUMN `sms_content` TEXT COMMENT '短信内容（用于短信任务）' AFTER `enable_tagging`;

