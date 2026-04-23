package com.fileshare.dto.request.file;

import lombok.Data;

/**
 * 文件查询请求
 */
@Data
public class FileQueryRequest {

    private Integer page = 1;
    private Integer size = 20;
    private Integer categoryId;
    private String sortBy = "createdAt";
    private String keyword;
}
