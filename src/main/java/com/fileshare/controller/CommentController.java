package com.fileshare.controller;

import com.fileshare.common.result.Result;
import com.fileshare.dto.request.comment.CommentCreateRequest;
import com.fileshare.dto.response.comment.CommentVO;
import com.fileshare.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 留言控制器
 */
@RestController
@RequestMapping("/api/files/{fileId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 获取文件留言列表
     */
    @GetMapping
    public Result<List<CommentVO>> getComments(
            @PathVariable Long fileId,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        List<CommentVO> comments = commentService.getCommentsByFileId(fileId, userId);
        return Result.success(comments);
    }

    /**
     * 创建留言
     */
    @PostMapping
    public Result<CommentVO> createComment(
            @PathVariable Long fileId,
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody CommentCreateRequest request) {
        CommentVO comment = commentService.createComment(fileId, userId, request);
        return Result.success(comment);
    }
}
