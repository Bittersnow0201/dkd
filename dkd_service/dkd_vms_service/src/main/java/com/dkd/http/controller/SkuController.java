package com.dkd.http.controller;

import com.dkd.entity.SkuEntity;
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

@RestController
@RequestMapping("/sku")
@RequiredArgsConstructor
public class SkuController {

    private final SkuService skuService;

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
}
