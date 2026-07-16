package com.dkd.http.controller;

import com.dkd.entity.OrderCollectEntity;
import com.dkd.service.ReportOrderService;

import java.util.List;
import com.dkd.vo.BarCharVO;
import com.dkd.vo.WeekReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台
 */
@RestController
@RequestMapping("/report/order")
@RequiredArgsConstructor
@Slf4j
public class ReportOrderController {
    private final ReportOrderService reportOrderService;


    /**
     * 一定日期之内的营收统计
     *
     * @param partnerId 合作商Id
     * @param start 开始日期 yyyy-MM-dd
     * @param end 结束日期 yyyy-MM-dd
     * @return xAxis（日期列表）、series（金额列表，单位：分）
     */
    @GetMapping("/collectReport/{partnerId}/{start}/{end}")
    public BarCharVO collectReport(
            @PathVariable String partnerId,
            @PathVariable String start,
            @PathVariable String end) {
        return reportOrderService.collectReport(partnerId, start, end);
    }


    /**
     * 本周/月订单数情况
     *
     * @param partnerId 合作商Id
     * @param start 开始时间 yyyy-MM-dd HH:mm:ss
     * @param end 结束时间 yyyy-MM-dd HH:mm:ss
     * @return currentAmount（订单数）、percent（环比百分比）
     */
    @GetMapping("/amountInfo/{partnerId}/{start}/{end}")
    public WeekReportVO amountInfo(
            @PathVariable String partnerId,
            @PathVariable String start,
            @PathVariable String end) {
        return reportOrderService.amountInfo(partnerId, start, end);
    }


    @GetMapping("/orderCountInfo/{partnerId}/{start}/{end}")
    public WeekReportVO orderCountInfo(
            @PathVariable String partnerId,
            @PathVariable String start,
            @PathVariable String end) {
        return reportOrderService.orderCountInfo(partnerId, start, end);
    }


    /**
     * 一定时间范围之内的收入
     *
     * @param partnerId 合作商Id（可选）
     * @param start 开始时间 yyyy-MM-dd HH:mm:ss
     * @param end 结束时间 yyyy-MM-dd HH:mm:ss
     * @param innerCode 售货机编号（可选）
     * @return 总金额（单位：分）
     */
    @GetMapping("/orderAmount")
    public Long orderAmount(
            @RequestParam(required = false) String partnerId,
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) String innerCode) {
        return reportOrderService.orderAmount(partnerId, start, end, innerCode);
    }


    /**
     * 一定时间范围之内的订单总数
     *
     * @param partnerId 合作商Id（可选）
     * @param start 开始时间 yyyy-MM-dd HH:mm:ss
     * @param end 结束时间 yyyy-MM-dd HH:mm:ss
     * @param innerCode 售货机编号（可选）
     * @return 订单总数
     */
    @GetMapping("/orderCount")
    public Long orderCount(
            @RequestParam(required = false) String partnerId,
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) String innerCode) {
        return reportOrderService.orderCount(partnerId, start, end, innerCode);
    }


    /**
     * 合作商最近12条分账信息
     *
     * @param partnerId 合作商Id
     * @return 最近12条分账记录
     */
    @GetMapping("/top12Collect/{partnerId}")
    public List<OrderCollectEntity> top12Collect(@PathVariable String partnerId) {
        return reportOrderService.top12Collect(partnerId);
    }


}
