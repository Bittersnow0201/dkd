package com.dkd.http.controller;

import com.dkd.entity.VmTypeEntity;
import com.dkd.service.VmTypeService;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 运营PC端-售货机管理-设备类型管理
 */
@RestController
@RequestMapping("/vmType")
@RequiredArgsConstructor
public class VmTypeController {

    private final VmTypeService vmTypeService;

    /** 售货机类型列表(搜索) */
    @GetMapping("/search")
    public Pager<VmTypeEntity> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "name", required = false, defaultValue = "") String name) {
        return vmTypeService.search(pageIndex, pageSize, name);
    }

    /** 全部售货机类型 */
    @GetMapping("/all")
    public List<VmTypeEntity> getAll() {
        return vmTypeService.list();
    }

    /** 售货机类型详情 */
    @GetMapping("/{typeId}")
    public VmTypeEntity detail(@PathVariable Integer typeId) {
        return vmTypeService.getById(typeId);
    }

    /** 新增售货机类型 */
    @PostMapping
    public boolean add(@RequestBody VmTypeEntity vmType) {
        return vmTypeService.save(vmType);
    }

    /** 售货机类型修改 */
    @PutMapping("/{typeId}")
    public boolean update(@PathVariable Integer typeId, @RequestBody VmTypeEntity vmType) {
        vmType.setTypeId(typeId);
        return vmTypeService.updateById(vmType);
    }

    /** 售货机类型删除 */
    @DeleteMapping("/{typeId}")
    public boolean delete(@PathVariable Integer typeId) {
        return vmTypeService.delete(typeId);
    }
}
