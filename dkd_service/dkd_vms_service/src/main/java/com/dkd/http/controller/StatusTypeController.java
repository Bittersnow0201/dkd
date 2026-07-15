package com.dkd.http.controller;

import com.dkd.entity.StatusTypeEntity;
import com.dkd.service.StatusTypeService;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运营PC端-售货机管理-设备状态管理
 */
@RestController
@RequestMapping("/statusType")
@RequiredArgsConstructor
public class StatusTypeController {

    private final StatusTypeService statusTypeService;

    /** 设备状态列表查询（分页搜索） */
    @GetMapping("/search")
    public Pager<StatusTypeEntity> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "descr", required = false, defaultValue = "") String descr) {
        return statusTypeService.search(pageIndex, pageSize, descr);
    }

    /** 全部设备状态列表 */
    @GetMapping("/list")
    public List<StatusTypeEntity> list() {
        return statusTypeService.list();
    }

    /** 新增设备状态 */
    @PostMapping
    public boolean add(@RequestBody StatusTypeEntity statusType) {
        return statusTypeService.save(statusType);
    }

    /** 设备状态详情查询 */
    @GetMapping("/{id}")
    public StatusTypeEntity detail(@PathVariable Integer id) {
        return statusTypeService.getById(id);
    }

    /** 修改设备状态 */
    @PutMapping("/{id}")
    public boolean update(@PathVariable Integer id, @RequestBody StatusTypeEntity statusType) {
        statusType.setId(id);
        return statusTypeService.updateById(statusType);
    }

    /** 删除设备状态 */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Integer id) {
        return statusTypeService.removeById(id);
    }
}
