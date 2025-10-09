-- 用户更新历史表
DROP TABLE IF EXISTS `app_update_history`;
CREATE TABLE `app_update_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(30) DEFAULT NULL COMMENT '用户账号',
  `version_code` int(11) NOT NULL COMMENT '已安装的版本号',
  `version_name` varchar(20) DEFAULT NULL COMMENT '已安装的版本名称',
  `platform` varchar(20) DEFAULT NULL COMMENT '平台：Android/iOS',
  `update_type` varchar(20) DEFAULT NULL COMMENT '更新类型：wgt-热更新，full-整包更新',
  `install_time` datetime NOT NULL COMMENT '安装时间',
  `device_info` varchar(500) DEFAULT NULL COMMENT '设备信息（可选）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_user_version` (`user_id`, `version_code`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户更新历史表';

