package com.fileshare.controller;

import com.fileshare.common.result.PageResult;
import com.fileshare.common.result.Result;
import com.fileshare.dto.request.file.FileQueryRequest;
import com.fileshare.dto.response.file.FileDetailVO;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /**
     * 获取文件列表
     */
    @GetMapping
    public Result<PageResult<FileVO>> getFileList(FileQueryRequest request) {
        PageResult<FileVO> result = fileService.getFileList(request);
        return Result.success(result);
    }

    /**
     * 获取文件详情
     */
    @GetMapping("/{id}")
    public Result<FileDetailVO> getFileDetail(@PathVariable Long id) {
        FileDetailVO detail = fileService.getFileDetail(id);
        return Result.success(detail);
    }

    /**
     * 下载文件
     */
    @GetMapping("/{id}/download")
    public void downloadFile(@PathVariable Long id,
                             HttpServletRequest request,
                             HttpServletResponse response) throws IOException {
        // 获取文件详情
        FileDetailVO file = fileService.getFileDetail(id);

        // 检查文件状态
        if (file == null) {
            response.sendError(404, "文件不存在");
            return;
        }

        // 获取存储路径（从数据库中读取实际路径）
        String storagePath = fileService.getFileStoragePath(id);
        if (storagePath == null || storagePath.isEmpty()) {
            response.sendError(404, "文件存储路径不存在");
            return;
        }

        Path filePath = Paths.get(storagePath);

        if (!Files.exists(filePath)) {
            response.sendError(404, "文件已丢失");
            return;
        }

        // 增加下载次数
        fileService.incrementDownloadCount(id);

        // 设置响应头
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"" + file.getFileName() + "\"");
        response.setContentLengthLong(Files.size(filePath));

        // 写入响应
        Files.copy(filePath, response.getOutputStream());
        response.getOutputStream().flush();

        log.info("文件下载成功: fileId={}, fileName={}, userAgent={}",
                id, file.getFileName(), request.getHeader("User-Agent"));
    }
}
