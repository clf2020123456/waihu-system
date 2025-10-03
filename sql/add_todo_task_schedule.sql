-- ----------------------------
-- 添加待办事项定时任务
-- ----------------------------
-- 插入定时任务配置，每天凌晨1点执行，生成客户跟进提醒
INSERT INTO `sys_job` (`job_id`, `job_name`, `job_group`, `invoke_target`, `cron_expression`, `misfire_policy`, `concurrent`, `status`, `create_by`, `create_time`, `update_by`, `update_time`, `remark`) 
VALUES 
(NULL, '生成客户跟进提醒', 'DEFAULT', 'todoTask.generateFollowUpReminders', '0 0 1 * * ?', '3', '1', '0', 'admin', NOW(), '', NULL, '每天凌晨1点执行，检查今天和明天需要联系的客户，为客户的创建人生成待办事项提醒');

