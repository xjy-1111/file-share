package com.fileshare.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.Setting;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件搜索文档（Elasticsearch）
 */
@Data
@Document(indexName = "file_share_files")
@Setting(settingPath = "elasticsearch/file-settings.json")
public class FileDocument {

    @Id
    private Long id;

    /**
     * 文件唯一标识
     */
    @Field(type = FieldType.Keyword)
    private String fileKey;

    /**
     * 上传者ID
     */
    @Field(type = FieldType.Long)
    private Long userId;

    /**
     * 上传者名称
     */
    @Field(type = FieldType.Keyword)
    private String uploaderName;

    /**
     * 分类ID
     */
    @Field(type = FieldType.Integer)
    private Integer categoryId;

    /**
     * 分类名称
     */
    @Field(type = FieldType.Keyword)
    private String categoryName;

    /**
     * 原始文件名（使用标准分词器，待安装IK插件后可切换）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String fileName;

    /**
     * 文件标题（用于搜索和展示）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String title;

    /**
     * 文件大小
     */
    @Field(type = FieldType.Long)
    private Long fileSize;

    /**
     * 文件大小格式化
     */
    @Field(type = FieldType.Keyword)
    private String fileSizeFormatted;

    /**
     * 文件MD5
     */
    @Field(type = FieldType.Keyword)
    private String fileMd5;

    /**
     * 存储路径
     */
    @Field(type = FieldType.Keyword, index = false)
    private String storagePath;

    /**
     * 缩略图路径
     */
    @Field(type = FieldType.Keyword, index = false)
    private String thumbnailPath;

    /**
     * 文件简介（使用标准分词器，待安装IK插件后可切换）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String description;

    /**
     * 标签列表
     */
    @Field(type = FieldType.Keyword)
    private List<String> tags;

    /**
     * 下载次数
     */
    @Field(type = FieldType.Integer)
    private Integer downloadCount;

    /**
     * 留言数量
     */
    @Field(type = FieldType.Integer)
    private Integer commentCount;

    /**
     * 是否允许留言
     */
    @Field(type = FieldType.Boolean)
    private Boolean isCommentEnabled;

    /**
     * 文件状态：0-待审核 1-正常 2-已删除
     */
    @Field(type = FieldType.Integer)
    private Integer status;

    /**
     * 创建时间
     */
    @Field(type = FieldType.Date, format = {}, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 从File实体转换
     */
    public static FileDocument fromFile(File file, String uploaderName, String categoryName) {
        FileDocument doc = new FileDocument();
        doc.setId(file.getId());
        doc.setFileKey(file.getFileKey());
        doc.setUserId(file.getUserId());
        doc.setUploaderName(uploaderName);
        doc.setCategoryId(file.getCategoryId());
        doc.setCategoryName(categoryName);
        doc.setFileName(file.getFileName());
        doc.setTitle(file.getTitle());
        doc.setFileSize(file.getFileSize());
        doc.setFileMd5(file.getFileMd5());
        doc.setStoragePath(file.getStoragePath());
        doc.setThumbnailPath(file.getThumbnailPath());
        doc.setDescription(file.getDescription());
        doc.setDownloadCount(file.getDownloadCount());
        doc.setCommentCount(file.getCommentCount());
        doc.setIsCommentEnabled(file.getIsCommentEnabled() == 1);
        doc.setStatus(file.getStatus());
        doc.setCreatedAt(file.getCreatedAt());

        // 处理标签
        if (file.getTags() != null && !file.getTags().isEmpty()) {
            doc.setTags(java.util.Arrays.asList(file.getTags().split(",")));
        }

        return doc;
    }
}
