package com.dkd.http.controller;

import com.dkd.http.response.SkuCollectResp;
import com.dkd.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单报表（设备详情弹窗等）
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** 时间范围内订单总数 */
    @GetMapping("/orderCount")
    public String orderCount(
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) String innerCode,
            @RequestParam(required = false) Integer partnerId) {
        return reportService.orderCount(start, end, innerCode, partnerId);
    }

    /** 时间范围内销售额（分） */
    @GetMapping("/orderAmount")
    public String orderAmount(
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) String innerCode,
            @RequestParam(required = false) Integer partnerId) {
        return reportService.orderAmount(start, end, innerCode, partnerId);
    }

    /** 设备商品销量（月） */
    @GetMapping("/skuCollect/{innerCode}/{start}/{end}")
    public List<SkuCollectResp> skuCollect(
            @PathVariable String innerCode,
            @PathVariable String start,
            @PathVariable String end) {
        return reportService.skuCollect(innerCode, start, end);
    }
}
