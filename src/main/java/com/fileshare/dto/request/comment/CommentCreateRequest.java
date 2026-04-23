package com.fileshare.dto.request.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建留言请求
 */
@Data
public class CommentCreateRequest {

    /**
     * 留言内容
     */
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 500, message = "留言内容最多500字")
    private String content;

    /**
     * 父留言ID（回复用）
     */
    private Long parentId;
}
