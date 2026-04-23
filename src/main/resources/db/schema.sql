-- 轻量化文件分享网站数据库脚本
-- 版本: 1.0.0
-- 日期: 2026-04-23
-- 更新: 添加逻辑删除字段is_deleted，调整外键约束

-- 创建数据库
CREATE DATABASE IF NOT EXISTS file_share
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE file_share;

-- ============================================
-- 1. 用户表 (user)
-- ============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(32) NOT NULL COMMENT '用户名（可重复）',
    `password` VARCHAR(128) NOT NULL COMMENT '加密密码（BCrypt）',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_banned` TINYINT NOT NULL DEFAULT 0 COMMENT '是否封禁：0-正常 1-封禁',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
    PRIMARY KEY (`id`),
    INDEX `idx_username` (`username`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 分类表 (category)
-- ============================================
CREATE TABLE IF NOT EXISTS `category` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(32) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
    `is_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0-禁用 1-启用',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`),
    INDEX `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- ============================================
-- 3. 文件表 (file)
-- ============================================
CREATE TABLE IF NOT EXISTS `file` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '文件ID',
    `file_key` VARCHAR(64) NOT NULL COMMENT '文件唯一标识（UUID）',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '上传者ID',
    `category_id` INT UNSIGNED DEFAULT NULL COMMENT '分类ID',
    `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `title` VARCHAR(255) DEFAULT NULL COMMENT '文件标题（用于搜索和展示）',
    `file_size` BIGINT UNSIGNED NOT NULL COMMENT '文件大小（字节）',
    `file_md5` VARCHAR(32) DEFAULT NULL COMMENT '文件MD5值',
    `storage_path` VARCHAR(500) NOT NULL COMMENT '存储路径',
    `thumbnail_path` VARCHAR(500) DEFAULT NULL COMMENT '缩略图路径',
    `description` TEXT COMMENT '文件简介',
    `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签（逗号分隔）',
    `download_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '下载次数',
    `comment_count` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '留言数量',
    `is_comment_enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '是否允许留言：0-关闭 1-开启',
    `is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名：0-否 1-是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架 1-正常 2-审核中',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_file_key` (`file_key`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_download_count` (`download_count`),
    INDEX `idx_created_at` (`created_at`),
    FULLTEXT INDEX `ft_name_title_desc` (`file_name`, `title`, `description`),
    CONSTRAINT `fk_file_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_file_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- ============================================
-- 4. 留言表 (comment)
-- ============================================
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '留言ID',
    `file_id` BIGINT UNSIGNED NOT NULL COMMENT '所属文件ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '留言者ID',
    `parent_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '父留言ID（回复用）',
    `content` TEXT NOT NULL COMMENT '留言内容',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除：0-正常 1-已删除',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_file_id` (`file_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_created_at` (`created_at`),
    CONSTRAINT `fk_comment_file` FOREIGN KEY (`file_id`) REFERENCES `file` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言表';

-- ============================================
-- 5. 分片上传任务表 (upload_task)
-- ============================================
CREATE TABLE IF NOT EXISTS `upload_task` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '任务ID',
    `upload_id` VARCHAR(64) NOT NULL COMMENT '上传任务ID（UUID）',
    `file_name` VARCHAR(255) NOT NULL COMMENT '文件名',
    `file_size` BIGINT UNSIGNED NOT NULL COMMENT '文件大小',
    `chunk_size` INT UNSIGNED NOT NULL COMMENT '分片大小',
    `chunk_count` INT UNSIGNED NOT NULL COMMENT '总分片数',
    `chunk_indices` JSON COMMENT '已上传分片索引数组',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-上传中 1-合并中 2-完成 3-失败',
    `storage_path` VARCHAR(500) DEFAULT NULL COMMENT '最终存储路径',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_upload_id` (`upload_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分片上传任务表';