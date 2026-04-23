package com.fileshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fileshare.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 分类Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 查询所有启用的分类
     */
    @Select("SELECT * FROM category WHERE is_enabled = 1 ORDER BY sort_order")
    List<Category> selectAllEnabled();
}
