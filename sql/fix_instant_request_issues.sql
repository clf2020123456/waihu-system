-- 修复一键请求相关问题
-- 1. 扩展error_msg字段长度
ALTER TABLE instant_request MODIFY COLUMN error_msg VARCHAR(1000) COMMENT '错误信息';

-- 2. 修改call_record表的task_id字段允许NULL
ALTER TABLE call_record MODIFY COLUMN task_id BIGINT(20) NULL COMMENT '任务ID';

-- 3. 修改sms_record表的task_id字段允许NULL  
ALTER TABLE sms_record MODIFY COLUMN task_id BIGINT(20) NULL COMMENT '任务ID';

