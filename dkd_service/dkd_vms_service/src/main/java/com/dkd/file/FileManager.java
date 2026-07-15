package com.dkd.file;

import com.dkd.config.MinioConfig;
import com.dkd.exception.LogicException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * MinIO 文件上传
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileManager {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    /**
     * 上传文件到 MinIO，返回可访问的图片 URL
     */
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new LogicException("上传文件不能为空");
        }
        try {
            String bucket = minioConfig.getBucketName();
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            // 允许匿名读，否则浏览器直接访问图片 URL 会 403 裂图
            ensurePublicRead(bucket);

            String original = file.getOriginalFilename();
            String suffix = "";
            if (original != null && original.contains(".")) {
                suffix = original.substring(original.lastIndexOf('.'));
            }
            String objectName = UUID.randomUUID().toString().replace("-", "") + suffix;

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .contentType(file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .build());

            return minioConfig.getReadPath() + "/" + bucket + "/" + objectName;
        } catch (LogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("minio put file error.", e);
            throw new LogicException("上传文件失败，请确认 MinIO 服务已启动");
        }
    }

    private void ensurePublicRead(String bucket) {
        try {
            String policy = "{"
                    + "\"Version\":\"2012-10-17\","
                    + "\"Statement\":[{"
                    + "\"Effect\":\"Allow\","
                    + "\"Principal\":{\"AWS\":[\"*\"]},"
                    + "\"Action\":[\"s3:GetObject\"],"
                    + "\"Resource\":[\"arn:aws:s3:::" + bucket + "/*\"]"
                    + "}]"
                    + "}";
            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(bucket)
                    .config(policy)
                    .build());
        } catch (Exception e) {
            log.warn("set bucket public read policy failed, images may not display in browser: {}", e.getMessage());
        }
    }
}
