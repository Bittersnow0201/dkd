package com.dkd.http.controller;

import com.dkd.entity.VendingMachineEntity;
import com.dkd.service.VendingMachineService;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 售货机设备（设备管理 / 设备状态列表）
 */
@RestController
@RequestMapping("/vm")
@RequiredArgsConstructor
public class VendingMachineController {

    private final VendingMachineService vendingMachineService;

    /**
     * 搜索售货机(售货机列表) — 设备状态页、设备管理页共用
     */
    @GetMapping("/search")
    public Pager<VendingMachineEntity> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "innerCode", required = false, defaultValue = "") String innerCode) {
        return vendingMachineService.search(pageIndex, pageSize, status, innerCode);
    }
}
