-- 初始化数据

-- 分类数据
INSERT INTO `category` (`id`, `name`, `icon`, `sort_order`) VALUES
(1, '文档', 'fa-file-text', 1),
(2, '图片', 'fa-image', 2),
(3, '视频', 'fa-video', 3),
(4, '压缩包', 'fa-file-archive', 4),
(5, '软件', 'fa-cube', 5),
(6, '其他', 'fa-file', 99)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `icon` = VALUES(`icon`), `sort_order` = VALUES(`sort_order`);
