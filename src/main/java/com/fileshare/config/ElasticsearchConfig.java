package com.fileshare.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

import java.time.Duration;

/**
 * Elasticsearch配置类
 * 处理连接和认证问题
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "spring.elasticsearch.enabled", havingValue = "true", matchIfMissing = true)
@EnableElasticsearchRepositories(basePackages = "com.fileshare.repository")
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    @Value("${spring.elasticsearch.uris:http://localhost:9200}")
    private String uris;

    @Value("${spring.elasticsearch.username:}")
    private String username;

    @Value("${spring.elasticsearch.password:}")
    private String password;

    @Value("${spring.elasticsearch.connection-timeout:30s}")
    private Duration connectTimeout;

    @Value("${spring.elasticsearch.socket-timeout:60s}")
    private Duration socketTimeout;

    @Override
    public ClientConfiguration clientConfiguration() {
        log.info("初始化Elasticsearch连接配置: uris={}", uris);

        // 解析URIs，提取host:port
        String[] uriArray = uris.split(",");
        String[] endpoints = new String[uriArray.length];
        
        boolean useSsl = false;
        for (int i = 0; i < uriArray.length; i++) {
            String uri = uriArray[i].trim();
            if (uri.startsWith("https://")) {
                useSsl = true;
            }
            // 去掉协议前缀
            String endpoint = uri.replace("http://", "").replace("https://", "");
            endpoints[i] = endpoint;
        }

        // 构建配置 - 使用链式调用避免类型不兼容
        var configBuilder = ClientConfiguration.builder()
                .connectedTo(endpoints);
        
        if (useSsl) {
            log.warn("使用HTTPS连接Elasticsearch，跳过SSL证书验证(仅开发环境)");
        }

        // 配置认证
        if (username != null && !username.trim().isEmpty()) {
            log.info("使用用户名认证: username={}", username);
            String pwd = password != null ? password : "";
            
            ClientConfiguration config = useSsl
                ? configBuilder.usingSsl().withBasicAuth(username, pwd)
                    .withConnectTimeout(connectTimeout)
                    .withSocketTimeout(socketTimeout)
                    .build()
                : configBuilder.withBasicAuth(username, pwd)
                    .withConnectTimeout(connectTimeout)
                    .withSocketTimeout(socketTimeout)
                    .build();
            
            log.info("Elasticsearch连接配置完成: uris={}, ssl={}, auth=true", uris, useSsl);
            return config;
        } else {
            log.info("未配置Elasticsearch认证");
            ClientConfiguration config = useSsl
                ? configBuilder.usingSsl()
                    .withConnectTimeout(connectTimeout)
                    .withSocketTimeout(socketTimeout)
                    .build()
                : configBuilder
                    .withConnectTimeout(connectTimeout)
                    .withSocketTimeout(socketTimeout)
                    .build();
            
            log.info("Elasticsearch连接配置完成: uris={}, ssl={}, auth=false", uris, useSsl);
            return config;
        }
    }
}
