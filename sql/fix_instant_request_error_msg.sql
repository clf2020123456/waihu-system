-- 修复 instant_request 表的 error_msg 字段长度问题
-- 将 error_msg 从 varchar(500) 改为 text 类型以支持更长的错误信息

ALTER TABLE `instant_request` 
MODIFY COLUMN `error_msg` text DEFAULT NULL COMMENT '错误信息';

