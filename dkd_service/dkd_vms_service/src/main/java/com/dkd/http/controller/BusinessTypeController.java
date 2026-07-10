package com.dkd.http.controller;

import com.dkd.entity.BusinessEntity;
import com.dkd.service.BusinessTypeService;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/businessType")
@RequiredArgsConstructor
public class BusinessTypeController {

    private final BusinessTypeService businessTypeService;

    /** 商圈列表查询（分页） */
    @GetMapping("/search")
    public Pager<BusinessEntity> search(
            @RequestParam(defaultValue = "1") Long pageIndex,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String name) {
        return businessTypeService.search(pageIndex, pageSize, name);
    }

    /** 全部商圈列表（点位管理下拉框用） */
    @GetMapping
    public List<BusinessEntity> listAll() {
        return businessTypeService.listAll();
    }

    /** 商圈详情查询 */
    @GetMapping("/{id}")
    public BusinessEntity detail(@PathVariable Integer id) {
        return businessTypeService.getDetail(id);
    }

    /** 按Id获取商圈名称 */
    @GetMapping("/name/{id}")
    public String getName(@PathVariable Integer id) {
        return businessTypeService.getNameById(id);
    }

    /** 新增商圈 */
    @PostMapping
    public boolean create(@RequestBody Map<String, String> body) {
        return businessTypeService.create(body.get("name"));
    }

    /** 修改商圈 */
    @PutMapping("/{id}")
    public boolean update(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return businessTypeService.update(id, body.get("name"));
    }

    /** 删除商圈 */
    @DeleteMapping("/{id}")
    public boolean remove(@PathVariable Integer id) {
        return businessTypeService.remove(id);
    }
}