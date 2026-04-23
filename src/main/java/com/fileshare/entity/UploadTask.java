package com.fileshare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分片上传任务实体类
 */
@Data
@TableName("upload_task")
public class UploadTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 上传任务ID（UUID）
     */
    private String uploadId;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 分片大小
     */
    private Integer chunkSize;

    /**
     * 总分片数
     */
    private Integer chunkCount;

    /**
     * 已上传分片索引数组（逗号分隔的字符串）
     */
    private String chunkIndices;

    /**
     * 状态：0-上传中 1-合并中 2-完成 3-失败
     */
    private Integer status;

    /**
     * 最终存储路径
     */
    @TableField("storage_path")
    private String storagePath;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
