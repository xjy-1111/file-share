package com.fileshare.dto.response.file;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 文件详情响应
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FileDetailVO extends FileVO {

    private String fileKey;
    private String fileMd5;
    private String description;
    private List<String> tags;
    private Boolean isCommentEnabled;
    private String downloadUrl;
}
