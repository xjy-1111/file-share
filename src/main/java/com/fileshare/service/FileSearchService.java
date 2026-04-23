package com.fileshare.service;

import com.fileshare.dto.response.file.FileVO;
import com.fileshare.entity.FileDocument;

import java.util.List;

/**
 * 文件搜索服务接口
 */
public interface FileSearchService {

    /**
     * 搜索文件
     *
     * @param keyword 关键词
     * @return 文件列表
     */
    List<FileVO> searchFiles(String keyword);

    /**
     * 根据分类搜索
     *
     * @param categoryId 分类ID
     * @return 文件列表
     */
    List<FileVO> searchByCategory(Integer categoryId);

    /**
     * 根据标签搜索
     *
     * @param tag 标签
     * @return 文件列表
     */
    List<FileVO> searchByTag(String tag);

    /**
     * 同步单个文件到ES
     *
     * @param fileId 文件ID
     */
    void syncFileToEs(Long fileId);

    /**
     * 从ES删除文件
     *
     * @param fileId 文件ID
     */
    void deleteFileFromEs(Long fileId);

    /**
     * 同步所有文件到ES
     */
    void syncAllFilesToEs();

    /**
     * 建议搜索（自动补全）
     *
     * @param prefix 前缀
     * @return 建议列表
     */
    List<String> suggest(String prefix);
}
