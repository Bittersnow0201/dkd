package com.dkd.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传
 */
public interface FileService {

    /**
     * 上传图片，返回可访问的图片 URL
     */
    String upload(MultipartFile file);
}
