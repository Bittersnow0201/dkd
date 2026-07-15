package com.dkd.http.controller;

import com.dkd.entity.SkuClassEntity;
import com.dkd.service.SkuClassService;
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

@RestController
@RequestMapping("/skuClass")
@RequiredArgsConstructor
public class SkuClassController {

    private final SkuClassService skuClassService;

    @GetMapping("/search")
    public Pager<SkuClassEntity> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "className", required = false, defaultValue = "") String className) {
        return skuClassService.findPage(pageIndex, pageSize, className);
    }

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-商品类型详情-----------
    /** 商品类型详情 */
    @GetMapping("/{classId}")
    public SkuClassEntity detail(@PathVariable Integer classId) {
        return skuClassService.getById(classId);
    }
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-商品类型详情-----------

    @PostMapping
    public boolean add(@RequestBody SkuClassEntity skuClass) {
        return skuClassService.save(skuClass);
    }

    @PutMapping("/{classId}")
    public boolean update(@PathVariable Integer classId, @RequestBody SkuClassEntity skuClass) {
        skuClass.setClassId(classId);
        return skuClassService.updateById(skuClass);
    }

    @DeleteMapping("/{classId}")
    public boolean delete(@PathVariable Integer classId) {
        return skuClassService.removeById(classId);
    }
}
