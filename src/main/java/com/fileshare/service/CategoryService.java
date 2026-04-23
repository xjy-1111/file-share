package com.fileshare.service;

import com.fileshare.dto.response.category.CategoryVO;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有启用的分类
     */
    List<CategoryVO> getAllCategories();
}
