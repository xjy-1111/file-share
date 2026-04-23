package com.fileshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fileshare.entity.File;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文件Mapper
 */
@Mapper
public interface FileMapper extends BaseMapper<File> {

    /**
     * 查询文件列表（带用户信息）
     */
    @Select("SELECT f.*, u.username as uploader_name, c.name as category_name " +
            "FROM file f " +
            "LEFT JOIN user u ON f.user_id = u.id " +
            "LEFT JOIN category c ON f.category_id = c.id " +
            "WHERE f.status = 1 " +
            "ORDER BY f.${sortField} DESC " +
            "LIMIT #{offset}, #{size}")
    List<File> selectFileListWithUser(@Param("sortField") String sortField,
                                       @Param("offset") Integer offset,
                                       @Param("size") Integer size);

    /**
     * 增加下载次数
     */
    @Update("UPDATE file SET download_count = download_count + 1 WHERE id = #{id}")
    int incrementDownloadCount(Long id);

    /**
     * 根据MD5查询文件
     */
    @Select("SELECT * FROM file WHERE file_md5 = #{fileMd5} AND user_id = #{userId} LIMIT 1")
    File selectByMd5AndUserId(@Param("fileMd5") String fileMd5, @Param("userId") Long userId);
}
