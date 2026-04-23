package com.fileshare.service.storage;

import java.io.InputStream;

/**
 * 文件存储策略接口
 */
public interface StorageStrategy {

    /**
     * 上传文件
     *
     * @param inputStream 文件输入流
     * @param fileKey     文件唯一标识
     * @param size        文件大小
     * @return 存储路径
     */
    String upload(InputStream inputStream, String fileKey, long size);

    /**
     * 下载文件
     *
     * @param fileKey 文件唯一标识
     * @return 文件输入流
     */
    InputStream download(String fileKey);

    /**
     * 删除文件
     *
     * @param fileKey 文件唯一标识
     */
    void delete(String fileKey);

    /**
     * 生成访问URL
     *
     * @param fileKey 文件唯一标识
     * @return 访问URL
     */
    String generateUrl(String fileKey);

    /**
     * 检查文件是否存在
     *
     * @param fileKey 文件唯一标识
     * @return 是否存在
     */
    boolean exists(String fileKey);

    /**
     * 获取文件大小
     *
     * @param fileKey 文件唯一标识
     * @return 文件大小
     */
    long getSize(String fileKey);
}
