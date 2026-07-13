//update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-图片上传功能-----------
package com.dkd.http.controller;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 商品控制器（含文件上传）
 */
@RestController
@RequestMapping("/sku")
@RequiredArgsConstructor
@Slf4j
public class SkuController {
    private final MinioClient minioClient;

    @Value("${minio.bucketName:dkd-images}")
    private String bucketName;

    @Value("${minio.endpoint:http://127.0.0.1:9000}")
    private String endpoint;

    /**
     * 图片上传
     * @param file 上传的文件
     * @return 图片访问URL
     */
    @PostMapping("/fileUpload")
    public String fileUpload(@RequestParam("fileName") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/"))) {
            return null;
        }
        // 限制文件大小 2MB
        if (file.getSize() > 2 * 1024 * 1024) {
            return null;
        }

        try {
            // 生成文件名：日期/随机名.扩展名
            String originalName = file.getOriginalFilename();
            String extension = "";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String objectName = "images/" + datePath + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

            // 上传到 MinIO
            InputStream inputStream = file.getInputStream();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(contentType)
                            .build()
            );
            inputStream.close();

            // 返回完整访问URL
            String url = endpoint + "/" + bucketName + "/" + objectName;
            log.info("图片上传成功: {}", url);
            return url;
        } catch (IOException | InvalidKeyException | NoSuchAlgorithmException | ServerException |
                 InsufficientDataException | ErrorResponseException | InternalException |
                 InvalidResponseException | XmlParserException e) {
            log.error("图片上传失败", e);
            return null;
        } catch (InvalidBucketNameException e) {
            throw new RuntimeException(e);
        }
    }
}
//update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-图片上传功能-----------
