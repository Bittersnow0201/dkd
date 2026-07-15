//update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-图片上传功能-----------
package com.dkd.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置
 */
@Component
@Data
public class MinioConfig {

    @Value("${minio.endpoint:http://127.0.0.1:9000}")
    private String endpoint;

    @Value("${minio.accessKey:minioadmin}")
    private String accessKey;

    @Value("${minio.secretKey:minioadmin}")
    private String secretKey;

    /** Nacos 里字段名为 minio.bucket，兼容 bucketName */
    @Value("${minio.bucket:${minio.bucketName:dkd-images}}")
    private String bucketName;

    /** 浏览器可访问的 MinIO 地址（用于拼接图片 URL） */
    @Value("${minio.readPath:}")
    private String readPath;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    public String getReadPath() {
        return readPath == null || readPath.isEmpty() ? endpoint : readPath;
    }
}
//update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-图片上传功能-----------
