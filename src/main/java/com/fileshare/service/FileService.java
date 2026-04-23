package com.fileshare.service;

import com.fileshare.dto.request.file.FileQueryRequest;
import com.fileshare.dto.response.file.FileDetailVO;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.common.result.PageResult;

import java.util.List;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 获取文件列表
     */
    PageResult<FileVO> getFileList(FileQueryRequest request);

    /**
     * 获取文件详情
     */
    FileDetailVO getFileDetail(Long id);

    /**
     * 获取我的文件列表
     */
    PageResult<FileVO> getMyFiles(Long userId, FileQueryRequest request);

    /**
     * 增加下载次数
     */
    void incrementDownloadCount(Long id);

    /**
     * 获取文件存储路径
     */
    String getFileStoragePath(Long id);
}
