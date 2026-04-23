package com.fileshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.entity.Category;
import com.fileshare.entity.File;
import com.fileshare.entity.User;
import com.fileshare.mapper.CategoryMapper;
import com.fileshare.mapper.FileMapper;
import com.fileshare.mapper.UserMapper;
import com.fileshare.service.FileSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件搜索服务实现（数据库降级版本）
 * 当Elasticsearch不可用时使用
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.elasticsearch.enabled", havingValue = "false")
public class FileSearchServiceImplFallback implements FileSearchService {

    private final FileMapper fileMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public List<FileVO> searchFiles(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }

        log.warn("Elasticsearch未启用，使用数据库模糊查询: keyword={}", keyword);

        // 使用数据库LIKE查询作为降级方案
        List<File> files = fileMapper.selectList(
                new LambdaQueryWrapper<File>()
                        .like(File::getFileName, keyword)
                        .eq(File::getStatus, 1)
                        .orderByDesc(File::getCreatedAt)
                        .last("LIMIT 50")
        );

        return files.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FileVO> searchByCategory(Integer categoryId) {
        log.warn("Elasticsearch未启用，使用数据库查询分类: categoryId={}", categoryId);

        List<File> files = fileMapper.selectList(
                new LambdaQueryWrapper<File>()
                        .eq(File::getCategoryId, categoryId)
                        .eq(File::getStatus, 1)
                        .orderByDesc(File::getCreatedAt)
                        .last("LIMIT 50")
        );

        return files.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FileVO> searchByTag(String tag) {
        log.warn("Elasticsearch未启用，使用数据库查询标签: tag={}", tag);

        // 数据库中tags是逗号分隔的字符串，使用LIKE查询
        List<File> files = fileMapper.selectList(
                new LambdaQueryWrapper<File>()
                        .like(File::getTags, tag)
                        .eq(File::getStatus, 1)
                        .orderByDesc(File::getCreatedAt)
                        .last("LIMIT 50")
        );

        return files.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public void syncFileToEs(Long fileId) {
        log.debug("Elasticsearch未启用，跳过同步文件: fileId={}", fileId);
    }

    @Override
    public void deleteFileFromEs(Long fileId) {
        log.debug("Elasticsearch未启用，跳过删除文件: fileId={}", fileId);
    }

    @Override
    public void syncAllFilesToEs() {
        log.warn("Elasticsearch未启用，跳过同步所有文件");
    }

    @Override
    public List<String> suggest(String prefix) {
        log.warn("Elasticsearch未启用，返回空建议列表: prefix={}", prefix);
        return Collections.emptyList();
    }

    /**
     * 转换为VO
     */
    private FileVO convertToVO(File file) {
        FileVO vo = new FileVO();
        vo.setId(file.getId());
        vo.setFileName(file.getFileName());
        vo.setFileSize(file.getFileSize());
        vo.setFileSizeFormatted(formatFileSize(file.getFileSize()));
        vo.setDownloadCount(file.getDownloadCount());
        vo.setCategoryId(file.getCategoryId());
        
        // 获取分类名称
        if (file.getCategoryId() != null && file.getCategoryId() > 0) {
            Category category = categoryMapper.selectById(file.getCategoryId());
            vo.setCategoryName(category != null ? category.getName() : "未分类");
        } else {
            vo.setCategoryName("未分类");
        }
        
        // 获取上传者名称
        if (file.getUserId() != null) {
            User user = userMapper.selectById(file.getUserId());
            vo.setUploaderName(user != null ? user.getUsername() : "匿名");
        } else {
            vo.setUploaderName("匿名");
        }
        
        vo.setCreatedAt(file.getCreatedAt() != null ? file.getCreatedAt().toString() : null);
        return vo;
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}
