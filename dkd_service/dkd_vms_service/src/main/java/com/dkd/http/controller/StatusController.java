package com.dkd.http.controller;

import com.dkd.dao.VmStatusDao;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 设备状态控制器（故障设备相关）
 */
@RestController
@RequestMapping("/status")
@RequiredArgsConstructor
@Slf4j
public class StatusController {

    private final VmStatusDao vmStatusDao;

    /**
     * 获取10个故障设备列表
     */
    @GetMapping("/top10")
    public List<Map<String, Object>> top10() {
        return vmStatusDao.top10Fault();
    }

    /**
     * 获取故障设备（分页）
     */
    @GetMapping("/trouble")
    public Pager<Map<String, Object>> trouble(
            @RequestParam(defaultValue = "1") Long pageIndex,
            @RequestParam(defaultValue = "10") Long pageSize) {

        Long total = vmStatusDao.countFault();
        long offset = (pageIndex - 1) * pageSize;

        List<Map<String, Object>> records;
        if (total != null && total > 0) {
            records = vmStatusDao.troublePage(offset, pageSize);
        } else {
            records = Collections.emptyList();
        }

        Pager<Map<String, Object>> pager = new Pager<>();
        pager.setPageIndex(pageIndex);
        pager.setPageSize(pageSize);
        pager.setTotalCount(total != null ? total : 0L);
        pager.setCurrentPageRecords(records);
        return pager;
    }

    /**
     * 查询所有运营中的售货机（供自动补货工单使用）
     */
    @GetMapping("/operating")
    public List<Map<String, Object>> operatingVms() {
        return vmStatusDao.findOperatingVms();
    }
}
