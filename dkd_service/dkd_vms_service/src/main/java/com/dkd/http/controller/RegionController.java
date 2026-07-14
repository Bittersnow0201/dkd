//update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-区域管理CRUD功能-----------
package com.dkd.http.controller;

import com.dkd.entity.RegionEntity;
import com.dkd.http.request.RegionReq;
import com.dkd.service.RegionService;
import com.dkd.vo.Pager;
import com.dkd.vo.RegionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 区域管理控制器
 */
@RestController
@RequestMapping("/region")
@RequiredArgsConstructor
@Slf4j
public class RegionController {
    private final RegionService regionService;

    /**
     * 分页搜索区域
     * @param pageIndex 当前页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @param name 区域名称（可选，模糊搜索）
     * @return 分页结果
     */
    @GetMapping("/search")
    public Pager<RegionVO> search(@RequestParam(defaultValue = "1") long pageIndex,
                                   @RequestParam(defaultValue = "10") long pageSize,
                                   @RequestParam(required = false) String name) {
        return regionService.search(pageIndex, pageSize, name);
    }

    /**
     * 根据ID查询区域详情
     * @param id 区域ID
     * @return 区域VO
     */
    @GetMapping("/{id}")
    public RegionVO getById(@PathVariable Long id) {
        return regionService.getRegionById(id);
    }

    /**
     * 新增区域
     * @param req 区域请求参数
     * @return 是否成功
     */
    @PostMapping
    public Boolean add(@RequestBody RegionReq req) {
        RegionEntity regionEntity = new RegionEntity();
        BeanUtils.copyProperties(req, regionEntity);
        return regionService.addRegion(regionEntity);
    }

    /**
     * 修改区域
     * @param id 区域ID
     * @param req 区域请求参数
     * @return 是否成功
     */
    @PutMapping("/{id}")
    public Boolean update(@PathVariable Long id, @RequestBody RegionReq req) {
        RegionEntity regionEntity = new RegionEntity();
        BeanUtils.copyProperties(req, regionEntity);
        return regionService.updateRegion(id, regionEntity);
    }

    /**
     * 删除区域（逻辑删除）
     * @param id 区域ID
     * @return 是否成功
     */
    @DeleteMapping("/{id}")
    public Boolean delete(@PathVariable Long id) {
        return regionService.deleteRegion(id);
    }
}
//update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-区域管理CRUD功能-----------
