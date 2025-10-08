-- 添加所属子管理员字段到用户表
ALTER TABLE sys_user ADD COLUMN sub_admin_user_id BIGINT(20) DEFAULT NULL COMMENT '所属子管理员用户ID' AFTER company_user_id;

-- 添加索引以提高查询性能
CREATE INDEX idx_sub_admin_user_id ON sys_user(sub_admin_user_id);

