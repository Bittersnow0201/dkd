package com.dkd.http.controller;

import com.dkd.entity.SkuEntity;
import com.dkd.file.FileManager;
import com.dkd.service.FileService;
import com.dkd.service.SkuService;
import com.dkd.vo.BusinessTopSkuVO;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@RestController
@RequestMapping("/sku")
@RequiredArgsConstructor
public class SkuController {

    private final SkuService skuService;
    private final FileService fileService;

    @GetMapping("/search")
    public Pager<SkuEntity> findPage(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "skuName", required = false, defaultValue = "") String skuName,
            @RequestParam(value = "classId", required = false, defaultValue = "0") Integer classId) {
        return skuService.findPage(pageIndex, pageSize, classId, skuName);
    }

    /** 获取商圈下销量前10的商品(补货推荐) */
    @GetMapping("/businessTop10/{businessId}")
    public List<BusinessTopSkuVO> businessTop10(@PathVariable Integer businessId) {
        return skuService.businessTop10(businessId);
    }

    /** 图片上传，返回图片访问路径 */
    @PostMapping("/fileUpload")
    public String fileUpload(@RequestParam("fileName") MultipartFile fileName) {
        return fileService.upload(fileName);
    }

    /** 商品数据导入（xls/xlsx） */
    @PostMapping("/upload")
    public int upload(@RequestParam("fileName") MultipartFile fileName) {
        return skuService.importFromExcel(fileName);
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

    /** 删除商品 */
    @DeleteMapping("/{skuId}")
    public boolean remove(@PathVariable String skuId) {
        return skuService.remove(Long.valueOf(skuId));
    }
}
