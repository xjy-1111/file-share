package com.fileshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fileshare.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 留言Mapper
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 查询文件的留言列表
     */
    @Select("SELECT c.*, u.username " +
            "FROM comment c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.file_id = #{fileId} AND c.is_deleted = 0 AND c.parent_id IS NULL " +
            "ORDER BY c.created_at DESC")
    List<Comment> selectByFileId(Long fileId);
}
