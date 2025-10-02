-- 添加公司管理员限制字段
-- 为sys_user表添加max_user_count（最大用户数）和expiry_date（到期时间）字段

ALTER TABLE sys_user ADD COLUMN max_user_count INT DEFAULT NULL COMMENT '最大用户数（仅公司管理员角色有效）';
ALTER TABLE sys_user ADD COLUMN expiry_date DATETIME DEFAULT NULL COMMENT '到期时间（仅公司管理员角色有效）';

