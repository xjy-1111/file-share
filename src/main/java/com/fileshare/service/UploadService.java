package com.fileshare.service;

import com.fileshare.dto.request.upload.UploadInitRequest;
import com.fileshare.dto.request.upload.UploadMergeRequest;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.dto.response.upload.UploadChunkVO;
import com.fileshare.dto.response.upload.UploadInitVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 上传服务接口
 */
public interface UploadService {

    /**
     * 初始化上传任务
     *
     * @param request   初始化请求
     * @param userId    用户ID
     * @return 初始化响应
     */
    UploadInitVO initUpload(UploadInitRequest request, Long userId);

    /**
     * 上传分片
     *
     * @param uploadId   上传任务ID
     * @param chunkIndex 分片索引
     * @param chunkMd5   分片MD5
     * @param file       分片文件
     * @param userId     用户ID
     * @return 已上传的分片列表
     * @throws IOException IO异常
     */
    UploadChunkVO uploadChunk(String uploadId, Integer chunkIndex, String chunkMd5,
                              MultipartFile file, Long userId) throws IOException;

    /**
     * 合并分片
     *
     * @param request 合并请求
     * @param userId  用户ID
     * @return 文件信息
     * @throws IOException IO异常
     */
    FileVO mergeChunks(UploadMergeRequest request, Long userId) throws IOException;

    /**
     * 检查文件是否已存在（秒传）
     *
     * @param fileMd5 文件MD5
     * @param userId  用户ID
     * @return 文件信息，如果不存在返回null
     */
    FileVO checkFileExists(String fileMd5, Long userId);
}
