package com.fileshare.controller;

import com.fileshare.common.annotation.AuthRequired;
import com.fileshare.common.result.PageResult;
import com.fileshare.common.result.Result;
import com.fileshare.dto.request.file.FileQueryRequest;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@AuthRequired
public class UserController {

    private final FileService fileService;

    /**
     * 获取我的文件列表
     */
    @GetMapping("/files")
    public Result<PageResult<FileVO>> getMyFiles(
            @RequestAttribute("userId") Long userId,
            FileQueryRequest request) {
        PageResult<FileVO> result = fileService.getMyFiles(userId, request);
        return Result.success(result);
    }
}
