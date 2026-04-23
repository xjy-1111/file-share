package com.fileshare.dto.request.upload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 合并分片请求
 */
@Data
public class UploadMergeRequest {

    /**
     * 上传任务ID
     */
    @NotBlank(message = "上传任务ID不能为空")
    private String uploadId;

    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    /**
     * 文件标题（用于搜索和展示）
     */
    private String title;

    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空")
    private Integer categoryId;

    /**
     * 文件描述
     */
    private String description;

    /**
     * 标签（逗号分隔）
     */
    private String tags;

    /**
     * 是否允许评论
     */
    @NotNull(message = "是否允许评论不能为空")
    private Boolean isCommentEnabled;

    /**
     * 是否匿名上传
     */
    @NotNull(message = "是否匿名不能为空")
    private Boolean isAnonymous;
}
