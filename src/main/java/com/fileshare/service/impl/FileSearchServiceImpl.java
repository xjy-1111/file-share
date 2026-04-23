package com.fileshare.service.impl;

import com.fileshare.dto.response.file.FileVO;
import com.fileshare.entity.File;
import com.fileshare.entity.FileDocument;
import com.fileshare.entity.User;
import com.fileshare.mapper.CategoryMapper;
import com.fileshare.mapper.FileMapper;
import com.fileshare.mapper.UserMapper;
import com.fileshare.repository.FileDocumentRepository;
import com.fileshare.service.FileSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件搜索服务实现（Elasticsearch版本）
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.elasticsearch.enabled", havingValue = "true", matchIfMissing = true)
public class FileSearchServiceImpl implements FileSearchService {

    private final FileDocumentRepository fileDocumentRepository;
    private final FileMapper fileMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ElasticsearchOperations elasticsearchOperations;

    @Override
    public List<FileVO> searchFiles(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        log.info("搜索文件: keyword={}", keyword);



        // 使用Repository的自定义查询（包含状态过滤）
        List<FileDocument> documents = fileDocumentRepository.searchActiveFiles(keyword.trim());

        return documents.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> suggest(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return List.of();
        }

        // 使用前缀匹配查询文件名或标题
        Criteria criteria = new Criteria()
                .or(Criteria.where("fileName").startsWith(prefix.trim()))
                .or(Criteria.where("title").startsWith(prefix.trim()))
                .and("status").is(1);

        Query query = new CriteriaQuery(criteria)
                .setPageable(PageRequest.of(0, 10));

        SearchHits<FileDocument> searchHits = elasticsearchOperations.search(query, FileDocument.class);

        return searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(doc -> {
                    // 优先返回title，如果title为空或null则返回fileName
                    return doc.getTitle() != null && !doc.getTitle().isEmpty() ? doc.getTitle() : doc.getFileName();
                })
                .distinct()
                .limit(5)
                .collect(Collectors.toList());
    }
    @Override
    public List<FileVO> searchByCategory(Integer categoryId) {
        log.info("按分类搜索: categoryId={}", categoryId);

        List<FileDocument> documents = fileDocumentRepository.findByCategoryId(categoryId);

        return documents.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FileVO> searchByTag(String tag) {
        log.info("按标签搜索: tag={}", tag);

        List<FileDocument> documents = fileDocumentRepository.findByTagsContaining(tag);

        return documents.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public void syncFileToEs(Long fileId) {
        File file = fileMapper.selectById(fileId);
        if (file == null) {
            log.warn("文件不存在: fileId={}", fileId);
            return;
        }

        // 获取上传者名称
        String uploaderName = getUploaderName(file.getUserId());

        // 获取分类名称
        String categoryName = getCategoryName(file.getCategoryId());

        // 转换为文档并保存
        FileDocument document = FileDocument.fromFile(file, uploaderName, categoryName);
        document.setFileSizeFormatted(formatFileSize(file.getFileSize()));

        fileDocumentRepository.save(document);
        log.info("同步文件到ES成功: fileId={}", fileId);
    }

    @Override
    public void deleteFileFromEs(Long fileId) {
        fileDocumentRepository.deleteById(fileId);
        log.info("从ES删除文件成功: fileId={}", fileId);
    }

    @Override
    public void syncAllFilesToEs() {
        log.info("开始同步所有文件到ES...");

        // 查询所有正常状态的文件
        List<File> files = fileMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<File>()
                        .eq(File::getStatus, 1)
        );

        int count = 0;
        for (File file : files) {
            try {
                syncFileToEs(file.getId());
                count++;
            } catch (Exception e) {
                log.error("同步文件失败: fileId={}", file.getId(), e);
            }
        }

        log.info("同步完成，共同步 {} 个文件", count);
    }



    /**
     * 转换为VO
     */
    private FileVO convertToVO(FileDocument doc) {
        FileVO vo = new FileVO();
        vo.setId(doc.getId());
        vo.setFileName(doc.getFileName());
        vo.setTitle(doc.getTitle());
        vo.setFileSize(doc.getFileSize());
        vo.setFileSizeFormatted(doc.getFileSizeFormatted());
        vo.setDownloadCount(doc.getDownloadCount());
        vo.setCategoryId(doc.getCategoryId());
        vo.setCategoryName(doc.getCategoryName());
        vo.setUploaderName(doc.getUploaderName());
        vo.setCreatedAt(doc.getCreatedAt().toString());
        return vo;
    }

    /**
     * 获取上传者名称
     */
    private String getUploaderName(Long userId) {
        if (userId == null) {
            return "匿名";
        }
        User user = userMapper.selectById(userId);
        return user != null ? user.getUsername() : "匿名";
    }

    /**
     * 获取分类名称
     */
    private String getCategoryName(Integer categoryId) {
        if (categoryId == null || categoryId == 0) {
            return "未分类";
        }
        com.fileshare.entity.Category category = categoryMapper.selectById(categoryId);
        return category != null ? category.getName() : "未分类";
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
