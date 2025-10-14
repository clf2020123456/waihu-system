/*
 Navicat Premium Data Transfer

 Source Server         : 智呼机
 Source Server Type    : MySQL
 Source Server Version : 80024
 Source Host           : 111.23.151.15:13306
 Source Schema         : zhihuji

 Target Server Type    : MySQL
 Target Server Version : 80024
 File Encoding         : 65001

 Date: 12/10/2025 17:50:05
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `dept_id` bigint(0) NULL DEFAULT NULL COMMENT '部门ID',
  `user_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '手机号码',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '密码',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '账号状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime(0) NULL DEFAULT NULL COMMENT '最后登录时间',
  `pwd_update_date` datetime(0) NULL DEFAULT NULL COMMENT '密码最后更新时间',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `company_user_id` bigint(0) NULL DEFAULT NULL COMMENT '所属公司用户ID（公司管理员用户ID，roleId=102）',
  `sub_admin_user_id` bigint(0) NULL DEFAULT NULL COMMENT '所属子管理员用户ID',
  `parent_user_id` bigint(0) NULL DEFAULT NULL COMMENT '上级用户ID（部长用户ID，roleId=101）',
  `max_user_count` int(0) NULL DEFAULT NULL COMMENT '最大用户数（仅公司管理员角色有效）',
  `expiry_date` datetime(0) NULL DEFAULT NULL COMMENT '到期时间（仅公司管理员角色有效）',
  PRIMARY KEY (`user_id`) USING BTREE,
  INDEX `idx_company_user_id`(`company_user_id`) USING BTREE,
  INDEX `idx_parent_user_id`(`parent_user_id`) USING BTREE,
  INDEX `idx_sub_admin_user_id`(`sub_admin_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 150 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 103, 'admin', '若依', '00', 'ry@163.com', '15888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '127.0.0.1', '2025-10-12 17:44:47', '2025-09-29 10:35:20', 'admin', '2025-09-29 10:35:20', '', '2025-10-12 17:44:48', '管理员', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (2, 105, 'ry', '若依', '00', 'ry@qq.com', '15666666666', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '2', '127.0.0.1', '2025-09-29 10:35:20', '2025-09-29 10:35:20', 'admin', '2025-09-29 10:35:20', '', NULL, '测试员', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (100, 200, '福建某公司', '福建某公司', '00', '', '', '0', '', '$2a$10$05dp3yQK8k579tDgHsyc3.JBADBaCm3zi.MPSlSGfoqOG0v8ZxR5i', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 16:55:34', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (101, NULL, ' 厦门某公司', '厦门某公司', '00', '', '', '0', '', '$2a$10$Q4mwRnWQl2L.gQFM3x3bFexJ9/Roxwpwat08A2Q1cBIjlEkD2UmIW', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:02:05', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (102, NULL, '测试', '测试', '00', '', '', '0', '', '$2a$10$R9AqtTiS903Cn.HPSHmcnu4FxQPwqeEyV9cz8I1ZkkTERPBT2x6pq', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:03:39', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (103, NULL, '测试1', '测试1', '00', '', '', '0', '', '$2a$10$NnJ0yKvxh1Y6V1OwhgU6ReZAjn.kB6wr9gyMCymrv8P379BZZU4/i', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:04:27', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (104, NULL, 'cease', '测试1', '00', '', '', '0', '', '$2a$10$F8tYaVHSKaFqrmlx6GwyEehSqiLDGbqxFeFjcTtF9Fs.1b/0bNGPO', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:07:38', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (105, NULL, '侧翻1', '测定1', '00', '', '', '0', '', '$2a$10$qVXGKP0itqFAA36gNhszmOL9KF6E.hOhDwtX/JC8hOSlvoDykbrk.', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:09:21', 'admin', '2025-10-02 17:10:01', NULL, 102, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (106, 204, '漳州某公司', '漳州某公司', '00', '', '', '0', '', '$2a$10$7v3Tg3/lmbvWDvRennISTOfldZgDl/omuHLNrQM8wvg0xKZL3FCSq', '0', '2', '127.0.0.1', '2025-10-02 20:35:44', NULL, 'admin', '2025-10-02 17:12:46', '', '2025-10-02 20:35:44', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (107, NULL, '部长1', '部长1', '00', '', '', '0', '', '$2a$10$wzqbL7eOcU0sjzTHHGHXUu41REOQoH6Vjx0dDXF7zSVbqdg0Vn.Da', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:13:33', '', NULL, NULL, 106, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (108, 205, '测定1', '测定', '00', '', '', '0', '', '$2a$10$GBYQEqIRO8U0NsfTjH8XmevYHWv1jbFxvi28zcEL.n0WdZXHX3O2q', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:28:52', '', NULL, NULL, 106, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (109, 206, '11', '11', '00', '', '', '0', '', '$2a$10$sUL3AWND4zXj0BLwqNk9AORfcALuMfN.6.KgjVc/m6Jo9miOSDIOK', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:31:57', 'admin', '2025-10-02 17:32:47', NULL, 106, NULL, 110, NULL, NULL);
INSERT INTO `sys_user` VALUES (110, 207, '阿萨德', '侧方', '00', '', '', '0', '', '$2a$10$lJEo3SqqdvQ/rH87szDPh.6iJOLFFTaRckDUofvl8DL8wPKa/BFG2', '0', '2', '', NULL, NULL, 'admin', '2025-10-02 17:32:32', '', NULL, NULL, 106, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (111, NULL, 'admin2', 'admin2', '00', '', '', '0', '', '$2a$10$96R50oNaW425zws3AleKZeKtQPNstJmrroE7W6I8267kUe1wsfE4O', '0', '2', '127.0.0.1', '2025-10-06 10:03:34', NULL, 'admin', '2025-10-06 10:03:07', '', '2025-10-06 10:03:33', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (112, 209, 'ced', 'ced', '00', '', '', '0', '', '$2a$10$R57eGfhTiTGbB3hqywyipujclBHmJxY6N0IIJAumGsNvvoEYYhkZ.', '0', '2', '', NULL, NULL, 'admin', '2025-10-07 09:08:22', '', NULL, NULL, NULL, NULL, NULL, 11, '2025-10-07 09:02:48');
INSERT INTO `sys_user` VALUES (113, 210, '15052052076', '王兴叶', '00', '', '15052052076', '0', '', '$2a$10$LljUTmzvqkSSPHHutyDGJ.Iu.PkOx1rIOV4FgEY650bixxbAtgrLC', '0', '0', '127.0.0.1', '2025-10-10 18:20:16', NULL, 'admin', '2025-10-07 09:11:01', 'admin', '2025-10-11 15:38:51', NULL, 115, NULL, 149, 27, '2026-10-07 08:58:53');
INSERT INTO `sys_user` VALUES (114, NULL, '19301319976', '卓志钢', '00', '', '19301319976', '0', '', '$2a$10$T5WTaEwr4m8nfh4ADt5TNOM1AouUjeZRwqK0bL2n8AlIomI9hgg7i', '0', '0', '127.0.0.1', '2025-10-11 16:05:32', '2025-10-07 09:15:54', 'admin', '2025-10-07 09:14:37', 'admin', '2025-10-11 16:05:31', NULL, 113, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (115, 211, '陈青青', '陈青青', '00', '', '', '0', '', '$2a$10$Qm8to39EK6DxY.V83cYWU.i8hUvH8jsj330D6enLAeU.X1AaYQJum', '0', '2', '', NULL, NULL, 'admin', '2025-10-07 09:20:40', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (116, 212, '武汉铭熙', '武汉铭熙', '00', '', '', '0', '', '$2a$10$IRd3ucZql7WGPSJsVAdauedlg6rP/XNw11XOfFLSHinGbkdIdTLmW', '0', '2', '', NULL, NULL, 'admin', '2025-10-07 09:21:24', '', NULL, NULL, 115, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (117, 113, '18068866997', '毛玲', '00', '', '', '0', '', '$2a$10$fI9aC.n/E6iUHGqG2ePtluRYepxt3RGRC.PrIbiJRyQm8/iZo02FC', '0', '0', '127.0.0.1', '2025-10-09 14:47:14', NULL, 'admin', '2025-10-07 09:46:26', 'admin', '2025-10-11 15:29:27', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (118, 113, '13775131893', '刘志', '00', '', '', '0', '', '$2a$10$nLs6UOFCO6QSxNjAjqID0u0GCDJWDFN1NZCeN1BDFBOxFuAsIsTHu', '0', '0', '127.0.0.1', '2025-10-11 15:07:16', NULL, 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-11 15:29:23', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (119, 113, '15006124958', '唐晓焱', '00', '', '', '0', '', '$2a$10$7qE0nef3YBoHWOHhwTjcfO8ZfDY01nTGNNoW2d6KkGwlt8mKUt3c6', '0', '0', '127.0.0.1', '2025-10-11 17:06:47', '2025-10-08 09:01:22', 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-12 10:35:28', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (120, 113, '17706128282', '胡新滋', '00', '', '', '0', '', '$2a$10$LDlsSKC0utTEIPVPdGWpvu4Ke3L/DTuYtsqL10rdGu1pnuvOSZd9i', '0', '0', '127.0.0.1', '2025-10-11 17:30:02', NULL, 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-12 10:37:46', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (121, 113, '18761667015', '张盼盼', '00', '', '', '0', '', '$2a$10$wdL09IajM1i.o/2/bD3bAuMo38Qwv8j3SUB1Pq51Xaqx5K/wG9QzO', '0', '0', '127.0.0.1', '2025-10-10 10:23:34', NULL, 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-12 10:36:47', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (122, 113, '19941683670', '陈丹', '00', '', '', '0', '', '$2a$10$BZ39ZCw5S.9u9A2dzaotCOiOADy.rGVfBzefOS0VnMFNz/ySf49Vi', '0', '0', '127.0.0.1', '2025-10-11 17:36:20', NULL, 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-12 10:37:57', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (123, 113, '18555482575', '周倩', '00', '', '', '0', '', '$2a$10$D/TgeGwAuJoE.3DkRyBXL.K06FjRm9MboosyjUcnGGB97jSJJ7vdC', '0', '0', '127.0.0.1', '2025-10-11 17:23:52', NULL, 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-12 10:38:07', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (124, 113, '13376267580', '王晨程', '00', '', '', '0', '', '$2a$10$7iCe7vq3wvXUVAxkKIOBW.TqUx0CcJWiQbvIhWL4xRP5IP0DEBM7O', '0', '0', '127.0.0.1', '2025-10-11 15:18:22', '2025-10-07 10:41:19', 'admin', '2025-10-07 09:46:27', 'admin', '2025-10-12 10:38:17', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (125, 113, '18851568797', '孙万东', '00', '', '', '0', '/profile/avatar/2025/10/07/55ff5f5245504e79918f66b3325be107.png', '$2a$10$5IGs/IA.sAWYW0ucdLWoweth3e1fftqoXvqkPEkdi/TUkH7wJFmIa', '0', '0', '127.0.0.1', '2025-10-11 14:39:53', '2025-10-07 10:46:00', 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:38:26', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (126, 113, '19918544695', '张松', '00', '', '', '0', '', '$2a$10$HT8yUh/8OBAH6O7TtFZjMeOUM5TeHFUl7y.GoUrpv3jrABanym336', '0', '0', '127.0.0.1', '2025-10-11 17:07:23', NULL, 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:38:36', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (127, 113, '15695203010', '高旭', '00', '', '', '0', '', '$2a$10$C6kCPpUlYbkFpQI0hTe5yOVojfgR69jinERUKYSlAzPwfXy64Gsc6', '0', '0', '127.0.0.1', '2025-10-11 14:48:42', '2025-10-07 10:34:27', 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:38:45', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (128, 113, '19529351385', '包黎华', '00', '', '', '0', '', '$2a$10$nz4qQ9aDVywbTScs.Jp4KeGPcLwnJMnd5Q/pwBVglVUgmlJ.517TG', '0', '0', '127.0.0.1', '2025-10-09 13:34:44', '2025-10-09 10:16:34', 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:38:51', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (129, 113, '13813682475', '胡柳微', '00', '', '', '0', '', '$2a$10$Ox9zvo1y2oa1ODnvTL7Xk.2nYURxOb5Ll3Hl4rppj2vWpJF.880di', '0', '0', '127.0.0.1', '2025-10-11 17:05:57', '2025-10-07 10:41:53', 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:39:00', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (130, 113, '13306127278', '王升辉', '00', '', '', '0', '', '$2a$10$TiZsxMmQjkwRwp5Mh5jHCOWaukDcHQ98vOFjZAq0QkC8Wm7XkShBK', '0', '0', '127.0.0.1', '2025-10-11 14:25:44', NULL, 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:39:06', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (131, 113, '17721302480', '唐秋月', '00', '', '', '0', '', '$2a$10$lxiu/tJsOw7ilnlX.rQZL.CReuQeIVyB2uwB0MHsEGpF/wDUKy.bC', '0', '0', '127.0.0.1', '2025-10-11 15:06:33', '2025-10-07 10:46:44', 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:39:13', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (132, 113, '18112328098', '赵丽', '00', '', '', '0', '', '$2a$10$LgS262K4tWsUvW9n2xPI5.gi4bkwNCsAofkdCAFM9xHCyBO/ym7NC', '0', '0', '127.0.0.1', '2025-10-11 09:45:44', NULL, 'admin', '2025-10-07 09:46:28', 'admin', '2025-10-12 10:39:21', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (133, 213, '销售部门', '销售部门', '00', '', '', '0', '', '$2a$10$2UBAprr7nhFRacEh/Jr5Lexnid.q9AvKbeUCGDIAa8PL8xITj0uKy', '0', '2', '', NULL, NULL, 'admin', '2025-10-07 10:09:57', 'admin', '2025-10-07 10:30:27', NULL, 113, NULL, 133, NULL, NULL);
INSERT INTO `sys_user` VALUES (134, 214, '部长', '部长', '00', '', '', '0', '', '$2a$10$pIjypjkYVu0hrl2l3/8DZuWV/W.1heM8bSlK4xM9Xs.v3Qrg.RXbK', '0', '2', '', NULL, NULL, 'admin', '2025-10-07 11:23:18', '', NULL, NULL, 113, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (135, 215, '17851047301', '李玲', '00', '', '', '0', '', '$2a$10$PbOuwBQgwyQVJI/D2aiofuRUyWxHseU3DLDgzwrOgRsAOS8vQILgK', '0', '0', '127.0.0.1', '2025-10-08 13:51:16', '2025-10-07 11:42:22', 'admin', '2025-10-07 11:23:36', 'admin', '2025-10-12 10:39:31', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (136, 216, '13382828569', '储桂瑜', '00', '905723215@qq.com', '13382828569', '1', '', '$2a$10$ceJWvz7ZTA1u6ADB7i5Ivubyyq2aZrqXwAykaTbUCFp8u3/t5CpRm', '0', '0', '127.0.0.1', '2025-10-11 15:06:50', '2025-10-11 14:59:34', 'admin', '2025-10-07 11:24:01', 'admin', '2025-10-12 10:39:43', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (137, 218, '18118005005', '朱良朋', '00', '', '', '0', '', '$2a$10$/BOSQfPk7riNKrBR2xgM0.Fs8SME9u4h53Yk5iuNWvp2tBGCKeEAC', '0', '0', '127.0.0.1', '2025-10-11 15:13:50', NULL, 'admin', '2025-10-08 09:57:05', 'admin', '2025-10-12 10:39:50', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (138, 219, '19259212261', '邹京霏', '00', '', '', '0', '', '$2a$10$ytxMAIThvjyybm/2MNsuKu61QKo07UVE3iXmoVUZU6pj34rfVUPRO', '0', '0', '127.0.0.1', '2025-10-11 14:32:58', '2025-10-08 10:03:20', 'admin', '2025-10-08 09:57:31', 'admin', '2025-10-12 10:39:54', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (139, 220, '18921794588', '洪信哲', '00', '', '', '0', '', '$2a$10$.Jwe3FcXk2n2D/Ta2FxKeuykOmCUJxDvhyGRyikDUVZ4vZ9rZzH9m', '0', '0', '127.0.0.1', '2025-10-11 16:30:11', NULL, 'admin', '2025-10-08 09:57:50', 'admin', '2025-10-12 10:39:57', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (140, 221, '13599530928', '王永杰', '00', '', '13599530928', '0', '', '$2a$10$UJ0ep6fDN99QO.Cg/WRflu7C2Mc2jpkqseEFHz3OnBT5s1E6XHSJa', '0', '0', '127.0.0.1', '2025-10-12 15:56:01', NULL, 'admin', '2025-10-08 09:58:24', 'admin', '2025-10-12 15:56:01', NULL, NULL, NULL, 149, 10, '2029-10-24 00:00:00');
INSERT INTO `sys_user` VALUES (141, NULL, 'admin2', '测试', '00', '', '', '0', '', '$2a$10$I2Sm8ZYbtPbioJs37QG00ujJXcnbkKBEi/gKhMMOlukMCPZ0PnGyO', '0', '2', '', NULL, NULL, 'admin', '2025-10-08 12:29:10', 'admin', '2025-10-08 12:58:37', NULL, 140, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (142, NULL, '13055195893', '衡蓬梁', '00', '', '13055195893', '0', '', '$2a$10$gsobbpedMGDaaSbFCvLsm./jtOR0hhzMSPxK77Y60ZSva7bLIR4qm', '0', '0', '', NULL, NULL, 'admin', '2025-10-09 10:44:08', 'admin', '2025-10-12 10:40:21', NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (143, NULL, '18297045829', '汤宇', '00', '', '18297045829', '0', '', '$2a$10$PP987BV0/ZjU4rzwB7ZrReMOJUq9QbmDZJ41tHKHTffOM0vtwOgXS', '0', '0', '127.0.0.1', '2025-10-12 09:48:12', '2025-10-09 10:49:39', 'admin', '2025-10-09 10:45:06', 'admin', '2025-10-12 10:43:11', NULL, 113, NULL, 113, NULL, '2026-04-10 00:00:00');
INSERT INTO `sys_user` VALUES (144, NULL, '15717491349', '赵飞', '00', '', '', '0', '', '$2a$10$eR4V9MZRbmeULJmucCMtTeAA/wcGBYthvUJ99cJO/Xt4gZxckAEom', '0', '0', '127.0.0.1', '2025-10-11 15:22:45', NULL, 'admin', '2025-10-09 16:35:04', 'admin', '2025-10-12 10:40:50', NULL, 113, NULL, 113, NULL, NULL);
INSERT INTO `sys_user` VALUES (145, NULL, '15209570294', '彭建佳', '00', '', '', '0', '', '$2a$10$Sbljcb3m2cNSgiaC5ocqJOkROIuQ7vD3udDgEqK6A0jcq1N39WqUK', '0', '0', '127.0.0.1', '2025-10-11 14:38:26', '2025-10-11 11:38:57', 'admin', '2025-10-11 11:17:07', 'admin', '2025-10-12 10:42:45', NULL, 145, NULL, 149, 1, '2026-10-11 00:00:00');
INSERT INTO `sys_user` VALUES (146, NULL, '19257915482', '金程招', '00', '', '', '0', '', '$2a$10$d38g6n9Gp5ZQlAQlsx/iwe0cydonEYwUcGeGf32/lFTtetTz4yyQO', '0', '0', '', NULL, NULL, 'admin', '2025-10-11 13:53:10', 'admin', '2025-10-12 10:43:51', '一年1在线   小梁', NULL, NULL, 149, 1, '2026-10-11 00:00:00');
INSERT INTO `sys_user` VALUES (147, NULL, '15278489043', '15278489043', '00', '', '', '0', '', '$2a$10$S9XDefWE6nt52OM/W1taq.mF9XpmdyMPWWVKu.fhYtXxqQwxf3CPm', '0', '2', '127.0.0.1', '2025-10-11 14:13:58', NULL, '19301319976', '2025-10-11 14:12:46', '', '2025-10-11 14:13:57', NULL, 114, NULL, NULL, NULL, NULL);
INSERT INTO `sys_user` VALUES (148, NULL, '15278489043', '15278489043', '00', '', '', '0', '', '$2a$10$MTe7sbFS4/p0EfsboZfyh.vxNDsZ.j02o1eL2s96LpKS8tWAbmDLi', '0', '0', '127.0.0.1', '2025-10-11 14:18:12', NULL, 'admin', '2025-10-11 14:16:52', 'admin', '2025-10-12 10:44:24', NULL, 142, NULL, 149, 1, '2026-10-12 10:44:13');
INSERT INTO `sys_user` VALUES (149, NULL, 'admin2', 'admin2', '00', '', '', '0', '', '$2a$10$VjGbhg774YV1HkZPe99NqejRaPRBg3cjuVuVyP2wXKmOnsQ6W6dBC', '0', '0', '', NULL, NULL, 'admin', '2025-10-11 15:32:21', '', NULL, NULL, NULL, NULL, NULL, NULL, NULL);

SET FOREIGN_KEY_CHECKS = 1;
