-- 一键拨号/短信请求表
DROP TABLE IF EXISTS `instant_request`;
CREATE TABLE `instant_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '请求ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号码',
  `request_type` char(1) NOT NULL COMMENT '请求类型（1=拨号 2=短信）',
  `sms_content` text COMMENT '短信内容（短信类型时必填）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0=待处理 1=处理中 2=已完成 3=失败）',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID（发起和执行都是同一个用户）',
  `execute_time` datetime DEFAULT NULL COMMENT '执行时间',
  `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一键拨号/短信请求表';

