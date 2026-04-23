package com.fileshare.dto.response.comment;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 留言响应
 */
@Data
@Builder
public class CommentVO {

    private Long id;
    private String content;
    private Long userId;
    private String username;
    private Long parentId;
    private List<CommentVO> replies;
    private String createdAt;
    private Boolean isOwner;
}
