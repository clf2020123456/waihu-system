-- ----------------------------
-- OEM贴牌系统管理表
-- ----------------------------
DROP TABLE IF EXISTS `oem_system`;
CREATE TABLE `oem_system` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `system_name` varchar(100) NOT NULL COMMENT '系统名称',
  `is_enabled` char(1) NOT NULL DEFAULT '1' COMMENT '是否开启（0=关闭 1=开启）',
  `expiry_date` datetime DEFAULT NULL COMMENT '到期时间',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_system_name` (`system_name`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='OEM贴牌系统管理表';

-- ----------------------------
-- 初始化数据：手机智拨号系统
-- ----------------------------
INSERT INTO `oem_system` (`system_name`, `is_enabled`, `expiry_date`, `status`, `create_by`, `create_time`, `remark`) 
VALUES ('手机智拨号系统', '1', '2099-12-31 23:59:59', '0', 'admin', NOW(), '内部使用的手机智拨号系统');

