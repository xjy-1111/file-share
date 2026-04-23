package com.fileshare.dto.response.category;

import lombok.Builder;
import lombok.Data;

/**
 * 分类响应
 */
@Data
@Builder
public class CategoryVO {

    private Integer id;
    private String name;
    private String icon;
    private Integer sortOrder;
}
