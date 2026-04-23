package com.fileshare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fileshare.entity.UploadTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 上传任务Mapper
 */
@Mapper
public interface UploadTaskMapper extends BaseMapper<UploadTask> {

    /**
     * 根据文件名和大小查找进行中的上传任务
     */
    @Select("SELECT * FROM upload_task WHERE file_name = #{fileName} AND file_size = #{fileSize} AND status = 0 ORDER BY created_at DESC LIMIT 1")
    UploadTask findInProgressTask(String fileName, Long fileSize);
}
