package com.dkd.service.impl;

import com.dkd.config.MinioConfig;
import com.dkd.exception.LogicException;
import com.dkd.service.FileService;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new LogicException("上传文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new LogicException("文件名不能为空");
        }
        String suffix = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            suffix = originalFilename.substring(dotIndex);
        }
        String objectName = UUID.randomUUID().toString().replace("-", "") + suffix;
        String bucketName = minioConfig.getBucketName();

        try {
            ensureBucket(bucketName);
            try (InputStream inputStream = file.getInputStream()) {
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                .stream(inputStream, file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );
            }
        } catch (LogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("上传文件到 MinIO 失败", e);
            throw new LogicException("图片上传失败，请稍后重试");
        }

        String base = StringUtils.hasText(minioConfig.getReadPath())
                ? minioConfig.getReadPath()
                : minioConfig.getEndpoint();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/" + bucketName + "/" + objectName;
    }

    private void ensureBucket(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
        );
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            String policy = "{\n"
                    + "  \"Version\": \"2012-10-17\",\n"
                    + "  \"Statement\": [{\n"
                    + "    \"Effect\": \"Allow\",\n"
                    + "    \"Principal\": {\"AWS\": [\"*\"]},\n"
                    + "    \"Action\": [\"s3:GetObject\"],\n"
                    + "    \"Resource\": [\"arn:aws:s3:::" + bucketName + "/*\"]\n"
                    + "  }]\n"
                    + "}";
            minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder()
                            .bucket(bucketName)
                            .config(policy)
                            .build()
            );
        }
    }
}
