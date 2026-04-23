package com.fileshare.controller;

import com.fileshare.common.annotation.AuthRequired;
import com.fileshare.common.result.Result;
import com.fileshare.dto.request.upload.UploadInitRequest;
import com.fileshare.dto.request.upload.UploadMergeRequest;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.dto.response.upload.UploadChunkVO;
import com.fileshare.dto.response.upload.UploadInitVO;
import com.fileshare.service.UploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
@AuthRequired
public class UploadController {

    private final UploadService uploadService;

    /**
     * 初始化上传任务
     */
    @PostMapping("/init")
    public Result<UploadInitVO> initUpload(
            @Valid @RequestBody UploadInitRequest request,
            @RequestAttribute("userId") Long userId) {
        UploadInitVO vo = uploadService.initUpload(request, userId);
        return Result.success(vo);
    }

    /**
     * 上传分片
     */
    @PostMapping("/chunk")
    public Result<UploadChunkVO> uploadChunk(
            @RequestParam("uploadId") String uploadId,
            @RequestParam("chunkIndex") Integer chunkIndex,
            @RequestParam("chunkMd5") String chunkMd5,
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("userId") Long userId) throws IOException {
        UploadChunkVO vo = uploadService.uploadChunk(uploadId, chunkIndex, chunkMd5, file, userId);
        return Result.success(vo);
    }

    /**
     * 合并分片
     */
    @PostMapping("/merge")
    public Result<FileVO> mergeChunks(
            @Valid @RequestBody UploadMergeRequest request,
            @RequestAttribute("userId") Long userId) throws IOException {
        FileVO vo = uploadService.mergeChunks(request, userId);
        return Result.success(vo);
    }
}
