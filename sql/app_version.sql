-- 应用版本管理表
DROP TABLE IF EXISTS `app_version`;
CREATE TABLE `app_version` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '版本ID',
  `version_name` varchar(20) NOT NULL COMMENT '版本名称，如：1.0.0',
  `version_code` int(11) NOT NULL COMMENT '版本号，用于比较大小，如：100',
  `platform` varchar(20) NOT NULL COMMENT '平台：Android/iOS',
  `update_type` varchar(20) NOT NULL DEFAULT 'wgt' COMMENT '更新类型：wgt-热更新，full-整包更新',
  `force_update` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否强制更新：0-否，1-是',
  `wgt_url` varchar(500) DEFAULT NULL COMMENT 'wgt包下载地址',
  `download_url` varchar(500) DEFAULT NULL COMMENT '安装包下载地址',
  `file_size` bigint(20) DEFAULT NULL COMMENT '文件大小（字节）',
  `update_desc` text COMMENT '更新说明',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_platform_version` (`platform`, `version_code`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='应用版本管理表';

-- 插入示例数据
INSERT INTO `app_version` VALUES 
(1, '1.0.0', 100, 'Android', 'wgt', 0, 'https://your-domain.com/updates/waihu-app-1.0.0.wgt', 
 'https://your-domain.com/apk/waihu-app-1.0.0.apk', 2048000, 
 '1. 初始版本发布\n2. 基础功能完善', 1, 'admin', NOW(), 'admin', NOW(), NULL);

