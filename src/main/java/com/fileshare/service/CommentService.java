package com.fileshare.service;

import com.fileshare.dto.request.comment.CommentCreateRequest;
import com.fileshare.dto.response.comment.CommentVO;

import java.util.List;

/**
 * 留言服务接口
 */
public interface CommentService {

    /**
     * 获取文件留言列表
     */
    List<CommentVO> getCommentsByFileId(Long fileId, Long currentUserId);

    /**
     * 创建留言
     *
     * @param fileId  文件ID
     * @param userId  用户ID
     * @param request 创建请求
     * @return 创建的留言
     */
    CommentVO createComment(Long fileId, Long userId, CommentCreateRequest request);
}
