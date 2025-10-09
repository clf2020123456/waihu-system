-- 为通话记录和短信记录表添加用户ID字段
-- user_id 记录创建该记录的用户ID（等同于任务创建者 task.create_user_id）
-- 这样可以直接通过用户ID查询记录，无需复杂的关联查询

-- 1. 为 call_record 表添加 user_id 字段
ALTER TABLE `call_record` ADD COLUMN `user_id` bigint(20) DEFAULT NULL COMMENT '创建用户ID（任务创建者）' AFTER `id`;

-- 2. 为 sms_record 表添加 user_id 字段  
ALTER TABLE `sms_record` ADD COLUMN `user_id` bigint(20) DEFAULT NULL COMMENT '创建用户ID（任务创建者）' AFTER `id`;

-- 3. 为 call_record 表添加索引以提高查询性能
ALTER TABLE `call_record` ADD INDEX `idx_user_id` (`user_id`);

-- 4. 为 sms_record 表添加索引以提高查询性能
ALTER TABLE `sms_record` ADD INDEX `idx_user_id` (`user_id`);

-- 5. 迁移现有数据：从任务表中回填 user_id（使用任务的创建者ID）
-- 更新通话记录的 user_id
UPDATE call_record cr
LEFT JOIN task t ON cr.task_id = t.id
SET cr.user_id = t.create_user_id
WHERE cr.user_id IS NULL AND t.create_user_id IS NOT NULL;

-- 6. 更新短信记录的 user_id
UPDATE sms_record sr
LEFT JOIN task t ON sr.task_id = t.id
SET sr.user_id = t.create_user_id
WHERE sr.user_id IS NULL AND t.create_user_id IS NOT NULL;

