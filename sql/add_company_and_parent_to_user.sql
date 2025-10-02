-- 为sys_user表添加所属公司和上级字段

-- 添加所属公司字段（指向roleId=102的公司管理员用户）
ALTER TABLE sys_user ADD COLUMN company_user_id BIGINT(20) DEFAULT NULL COMMENT '所属公司用户ID（公司管理员）';

-- 添加上级字段（指向roleId=101的部长用户）
ALTER TABLE sys_user ADD COLUMN parent_user_id BIGINT(20) DEFAULT NULL COMMENT '上级用户ID（部长）';

-- 添加索引提高查询效率
ALTER TABLE sys_user ADD INDEX idx_company_user_id (company_user_id);
ALTER TABLE sys_user ADD INDEX idx_parent_user_id (parent_user_id);

-- 添加注释
ALTER TABLE sys_user MODIFY COLUMN company_user_id BIGINT(20) DEFAULT NULL COMMENT '所属公司用户ID（公司管理员用户ID，roleId=102）';
ALTER TABLE sys_user MODIFY COLUMN parent_user_id BIGINT(20) DEFAULT NULL COMMENT '上级用户ID（部长用户ID，roleId=101）';

