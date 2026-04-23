package com.fileshare.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 存储配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "file.storage")
public class StorageProperties {

    /**
     * 存储类型: local / cos
     */
    private String type = "local";

    /**
     * 本地存储配置
     */
    private LocalStorageConfig local = new LocalStorageConfig();

    /**
     * COS配置
     */
    private CosStorageConfig cos = new CosStorageConfig();

    @Data
    public static class LocalStorageConfig {
        /**
         * 基础存储路径
         */
        private String basePath = "./file-storage";

        /**
         * 临时文件路径
         */
        private String tempPath = "./file-storage/temp";

        /**
         * 缩略图路径
         */
        private String thumbnailPath = "./file-storage/thumbnails";
    }

    @Data
    public static class CosStorageConfig {
        /**
         * 是否启用
         */
        private Boolean enabled = false;

        /**
         * 地域
         */
        private String region;

        /**
         * 存储桶名称
         */
        private String bucketName;

        /**
         * SecretId
         */
        private String secretId;

        /**
         * SecretKey
         */
        private String secretKey;

        /**
         * 访问域名
         */
        private String domain;

        /**
         * 预签名URL有效期(秒)
         */
        private Integer preSignExpiration = 3600;
    }
}
