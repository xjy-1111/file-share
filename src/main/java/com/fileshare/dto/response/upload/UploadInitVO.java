package com.fileshare.dto.response.upload;

import lombok.Data;
import java.util.List;

/**
 * 初始化上传响应
 */
@Data
public class UploadInitVO {

    /**
     * 上传任务ID
     */
    private String uploadId;

    /**
     * 分片大小（字节）
     */
    private Integer chunkSize;

    /**
     * 总分片数
     */
    private Integer chunkCount;

    /**
     * 已上传的分片索引列表
     */
    private List<Integer> uploadedChunks;
}
