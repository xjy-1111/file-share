package com.fileshare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言实体类
 */
@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属文件ID
     */
    private Long fileId;

    /**
     * 留言者ID
     */
    private Long userId;

    /**
     * 父留言ID（回复用）
     */
    private Long parentId;

    /**
     * 留言内容
     */
    private String content;

    /**
     * 是否删除：0-正常 1-已删除
     */
    private Integer isDeleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
