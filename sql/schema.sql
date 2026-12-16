-- 校园失物招领系统 · 业务表结构（与 springbootdata 库中现有 4 张表一致）
-- 说明：全部使用 CREATE TABLE IF NOT EXISTS，在现有库执行不会产生任何改动。
-- 本脚本不涉及 air_quality / t_article / t_category / t_comment / t_product 等其他表。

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
  `image_url` varchar(255) DEFAULT NULL COMMENT '物品图片路径',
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
  `image_url` varchar(255) DEFAULT NULL COMMENT '物品图片路径',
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
