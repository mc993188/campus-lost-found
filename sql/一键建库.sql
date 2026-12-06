-- ============================================================
-- 校园失物招领系统 · 一键建库脚本
-- 用途：在组员自己的电脑上创建 springbootdata 库、4 张业务表和初始数据
-- 使用方法（重要，避免中文乱码）：
--   1. 命令行方式（推荐）：
--      mysql --default-character-set=utf8mb4 -u root -p < 一键建库.sql
--   2. 图形化工具（Navicat / DBeaver）：
--      连接编码选 UTF-8 / utf8mb4，然后执行本文件
--   3. MySQL 命令行里：
--      SET NAMES utf8mb4;
--      SOURCE D:/你的路径/一键建库.sql;   （路径用正斜杠 /）
-- 注意：本文件是 UTF-8 编码，请勿用 Windows 记事本另存为 ANSI/GBK，
--       否则中文会变成乱码。
-- ============================================================

-- 第一步：建库（如果已存在不会重复创建）
CREATE DATABASE IF NOT EXISTS springbootdata
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE springbootdata;
SET NAMES utf8mb4;

-- 第二步：建表（CREATE TABLE IF NOT EXISTS，重复执行不会改动已有表）

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(100) NOT NULL COMMENT '密码(BCrypt加密)',
  `nickname` varchar(50) NOT NULL COMMENT '用户昵称',
  `role` varchar(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN-管理员, USER-普通用户',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1-正常, 0-禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `lost_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) NOT NULL COMMENT '物品名称/标题',
  `category` varchar(50) NOT NULL COMMENT '物品分类(如:电子产品,证件,书籍,其他)',
  `lost_place` varchar(100) NOT NULL COMMENT '丢失地点',
  `lost_time` datetime NOT NULL COMMENT '丢失时间',
  `description` varchar(500) DEFAULT NULL COMMENT '详细描述',
  `contact` varchar(50) NOT NULL COMMENT '联系方式(页面需脱敏展示)',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-待认领, 1-已认领, 2-已关闭',
  `publisher_id` bigint NOT NULL COMMENT '发布人ID(关联sys_user.id)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除：0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`),
  KEY `idx_lost_time` (`lost_time`),
  KEY `idx_publisher` (`publisher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='失物信息表';

CREATE TABLE IF NOT EXISTS `found_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) NOT NULL COMMENT '物品名称/标题',
  `category` varchar(50) NOT NULL COMMENT '物品分类',
  `found_place` varchar(100) NOT NULL COMMENT '拾获地点',
  `found_time` datetime NOT NULL COMMENT '拾获时间',
  `description` varchar(500) DEFAULT NULL COMMENT '详细描述',
  `contact` varchar(50) NOT NULL COMMENT '联系方式(页面需脱敏展示)',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0-待认领, 1-已归还, 2-已关闭',
  `publisher_id` bigint NOT NULL COMMENT '发布人ID(关联sys_user.id)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除：0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`),
  KEY `idx_publisher` (`publisher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='招领信息表';

CREATE TABLE IF NOT EXISTS `claim_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `item_type` tinyint NOT NULL COMMENT '物品类型：1-失物信息(lost_item), 2-招领信息(found_item)',
  `item_id` bigint NOT NULL COMMENT '关联的物品ID',
  `claimant_id` bigint NOT NULL COMMENT '认领人ID(关联sys_user.id)',
  `claim_desc` varchar(500) NOT NULL COMMENT '认领说明/凭证',
  `contact` varchar(50) NOT NULL COMMENT '认领人联系方式(脱敏)',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '审核状态：0-待审核, 1-已通过, 2-已拒绝',
  `audit_user_id` bigint DEFAULT NULL COMMENT '审核管理员ID',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`),
  KEY `idx_item` (`item_type`,`item_id`),
  KEY `idx_claimant` (`claimant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='认领记录表';

-- 第三步：初始数据（INSERT IGNORE + 显式主键，重复执行不会覆盖已有数据）
-- 业务登录账号：admin / zhangsan / lisi，密码均为 123456（BCrypt 加密存储）

INSERT IGNORE INTO `sys_user` (`id`,`username`,`password`,`nickname`,`role`,`status`) VALUES
(1,'admin','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.','系统管理员','ADMIN',1),
(2,'zhangsan','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.','张三','USER',1),
(3,'lisi','$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.','李四','USER',1);

INSERT IGNORE INTO `lost_item`
(`id`,`title`,`category`,`lost_place`,`lost_time`,`description`,`contact`,`status`,`publisher_id`) VALUES
(1,'黑色保温杯','生活用品','图书馆三楼自习室','2026-11-20 14:30:00','黑色不锈钢保温杯，杯身有校徽贴纸','13800001111',0,2),
(2,'学生校园卡','证件','第一食堂','2026-11-22 12:10:00','校园卡一张，姓名张三','13800002222',0,3),
(3,'蓝牙耳机','电子产品','图书馆一楼','2026-11-18 10:00:00','蓝色蓝牙耳机一副','13800003333',0,2),
(4,'充电宝','电子产品','教学楼B栋201','2026-11-19 15:30:00','白色小米充电宝，电量充足','13800004444',0,3),
(5,'高等数学教材','书籍','图书馆二楼','2026-11-21 09:00:00','高等数学上册，里面有笔记','13800005555',0,2),
(6,'红色雨伞','生活用品','校门口','2026-11-23 17:20:00','红色折叠雨伞一把','13800006666',0,3),
(7,'银色有线耳机','电子产品','操场看台','2026-11-24 16:00:00','银色耳机，已认领','13800007777',1,2),
(8,'身份证','证件','第一食堂','2026-11-25 12:10:00','身份证一张，姓名李同学','13800008888',0,3),
(9,'白色无线耳机','电子产品','教学楼A栋','2026-11-26 11:00:00','白色无线耳机一只','13800009999',0,2),
(10,'黑框眼镜','生活用品','图书馆三楼','2026-11-27 14:00:00','黑框近视眼镜，已认领','13800010000',1,3),
(11,'蓝色笔记本','书籍','教学楼C栋','2026-11-28 08:30:00','蓝色封面笔记本','13800011111',0,2),
(12,'黑色充电宝','电子产品','宿舍楼下','2026-11-29 19:00:00','黑色充电宝，已关闭','13800012222',2,3),
(13,'学生证','证件','图书馆一楼','2026-12-01 10:30:00','学生证一张','13800013333',0,2),
(14,'绿色保温杯','生活用品','操场','2026-12-03 16:00:00','绿色保温水杯','13800014444',0,3);

INSERT IGNORE INTO `found_item`
(`id`,`title`,`category`,`found_place`,`found_time`,`description`,`contact`,`status`,`publisher_id`) VALUES
(1,'一串钥匙','钥匙','教学楼A栋302','2026-11-23 09:00:00','三把钥匙，挂有蓝色小熊挂件','13800003333',0,2),
(2,'蓝牙耳机','电子产品','操场看台','2026-11-24 18:00:00','白色蓝牙耳机一只，已归还','13800004444',1,3),
(3,'黑色钱包','证件','图书馆门口','2026-11-25 09:00:00','黑色钱包，内有饭卡','13800015555',0,2),
(4,'粉色充电宝','电子产品','食堂二楼','2026-11-26 12:00:00','粉色充电宝一个','13800016666',0,3),
(5,'语文课本','书籍','教学楼B栋','2026-11-27 10:00:00','语文课本，八年级上册','13800017777',0,2),
(6,'黑色雨伞','生活用品','校门口','2026-11-28 17:00:00','黑色折叠雨伞','13800018888',0,3),
(7,'灰色耳机','电子产品','操场','2026-11-29 16:00:00','灰色耳机一副','13800019999',0,2),
(8,'校园卡','证件','图书馆一楼','2026-11-30 11:00:00','校园卡，已交管理员','13800020000',1,3),
(9,'白色无线耳机','电子产品','教学楼A栋','2026-12-01 15:00:00','白色耳机一只','13800021111',0,2),
(10,'黑色钢笔','生活用品','教学楼C栋','2026-12-02 09:00:00','黑色钢笔一支','13800022222',0,3),
(11,'蓝色充电宝','电子产品','宿舍区','2026-12-03 20:00:00','蓝色充电宝，已归还','13800023333',1,2),
(12,'灰色围巾','生活用品','食堂门口','2026-12-04 08:00:00','灰色围巾一条','13800024444',0,3),
(13,'英语词典','书籍','图书馆二楼','2026-12-04 10:00:00','牛津英语词典','13800025555',0,2),
(14,'钥匙串','钥匙','教学楼D栋','2026-12-04 14:00:00','钥匙三把','13800026666',0,3);

INSERT IGNORE INTO `claim_record`
(`id`,`item_type`,`item_id`,`claimant_id`,`claim_desc`,`contact`,`status`,`audit_user_id`,`audit_time`) VALUES
(1,2,2,2,'耳机特征与描述一致，学生证可核实','13800001111',1,3,'2026-11-25 10:00:00'),
(2,1,7,3,'银色耳机特征吻合','13800007777',0,NULL,NULL),
(3,2,4,2,'充电宝颜色和描述一致','13800016666',1,3,'2026-11-27 10:00:00'),
(4,1,10,2,'眼镜度数与描述吻合','13800010000',2,3,'2026-11-28 09:00:00'),
(5,2,8,3,'校园卡姓名可核实','13800020000',0,NULL,NULL),
(6,1,9,3,'白色耳机特征一致','13800009999',0,NULL,NULL);

-- 完成。可执行 SHOW TABLES; 确认 4 张表都已创建。
