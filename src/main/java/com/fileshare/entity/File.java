package com.fileshare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件实体类
 */
@Data
@TableName("file")
public class File {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文件唯一标识（UUID）
     */
    private String fileKey;

    /**
     * 上传者ID
     */
    private Long userId;

    /**
     * 分类ID
     */
    private Integer categoryId;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 文件标题（用于搜索和展示）
     */
    private String title;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件MD5值
     */
    private String fileMd5;

    /**
     * 存储路径
     */
    @TableField("storage_path")
    private String storagePath;

    /**
     * 缩略图路径
     */
    private String thumbnailPath;

    /**
     * 文件简介
     */
    private String description;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 留言数量
     */
    private Integer commentCount;

    /**
     * 是否允许留言：0-关闭 1-开启
     */
    private Integer isCommentEnabled;

    /**
     * 是否匿名：0-否 1-是
     */
    private Integer isAnonymous;

    /**
     * 状态：0-下架 1-正常 2-审核中
     */
    private Integer status;

    /**
     * 上传时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
