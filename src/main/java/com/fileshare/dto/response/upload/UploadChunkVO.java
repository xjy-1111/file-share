package com.fileshare.dto.response.upload;

import lombok.Data;
import java.util.List;

/**
 * 上传分片响应
 */
@Data
public class UploadChunkVO {

    /**
     * 已上传的分片索引列表
     */
    private List<Integer> uploadedChunks;
}
