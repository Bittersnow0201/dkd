package com.dkd.http.controller;

import com.dkd.entity.SkuEntity;
import com.dkd.file.FileManager;
import com.dkd.service.SkuService;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/sku")
@RequiredArgsConstructor
public class SkuController {

    private final SkuService skuService;
    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-图片上传-----------
    private final FileManager fileManager;
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-图片上传-----------

    @GetMapping("/search")
    public Pager<SkuEntity> findPage(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "skuName", required = false, defaultValue = "") String skuName,
            @RequestParam(value = "classId", required = false, defaultValue = "0") Integer classId) {
        return skuService.findPage(pageIndex, pageSize, classId, skuName);
    }

    @PostMapping
    public boolean add(@RequestBody SkuEntity sku) {
        return skuService.save(sku);
    }

    @PutMapping("/{skuId}")
    public boolean update(@PathVariable String skuId, @RequestBody SkuEntity sku) {
        sku.setSkuId(Long.valueOf(skuId));
        return skuService.update(sku);
    }

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-图片上传-----------
    /**
     * 图片上传（人员头像、商品图、设备类型图等共用）
     */
    @PostMapping("/fileUpload")
    public String fileUpload(@RequestParam("fileName") MultipartFile fileName) {
        return fileManager.uploadFile(fileName);
    }
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-图片上传-----------
}
