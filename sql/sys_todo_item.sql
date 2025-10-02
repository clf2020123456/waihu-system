-- ----------------------------
-- 待办事项表
-- ----------------------------
DROP TABLE IF EXISTS `sys_todo_item`;
CREATE TABLE `sys_todo_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '待办事项ID',
  `customer_id` bigint(20) DEFAULT NULL COMMENT '关联的客户ID',
  `follow_up_id` bigint(20) DEFAULT NULL COMMENT '关联的跟进记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '待办所属用户ID',
  `title` varchar(200) NOT NULL COMMENT '待办标题',
  `content` varchar(500) DEFAULT NULL COMMENT '待办内容',
  `remind_time` datetime NOT NULL COMMENT '提醒时间',
  `status` char(1) DEFAULT '0' COMMENT '状态（0未读，1已读）',
  `type` char(1) DEFAULT '1' COMMENT '类型（1客户跟进提醒）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_follow_up_id` (`follow_up_id`),
  KEY `idx_status` (`status`),
  KEY `idx_remind_time` (`remind_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办事项表';

