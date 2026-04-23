package com.fileshare.dto.response.file;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件列表项响应
 */
@Data
@NoArgsConstructor
public class FileVO {

    private Long id;
    private String fileName;
    private String title;
    private Long fileSize;
    private String fileSizeFormatted;
    private Integer downloadCount;
    private Integer categoryId;
    private String categoryName;
    private String createdAt;
    private String uploaderName;
}
