package com.dkd.http.controller;

import com.dkd.dao.OrderDao;
import com.dkd.http.response.SkuCollectResp;
import com.dkd.service.ReportService;
import com.dkd.vo.ChartVO;
import com.dkd.vo.Pager;
import com.dkd.vo.PartnerCollectVO;
import com.dkd.vo.ReportSummaryVO;
import com.dkd.vo.SkuTopVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 对账报表控制器
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final OrderDao orderDao;
    private final ReportService reportService;

    /**
     * 订单总数
     */
    @GetMapping("/orderCount")
    public String orderCount(@RequestParam(required = false) Integer partnerId,
                             @RequestParam String start,
                             @RequestParam String end,
                             @RequestParam(required = false) String innerCode) {
        Long count = orderDao.countOrders(partnerId != null ? partnerId.longValue() : null, start, end, innerCode);
        return String.valueOf(count != null ? count : 0);
    }

    /**
     * 订单总金额（收入）
     */
    @GetMapping("/orderAmount")
    public String orderAmount(@RequestParam(required = false) Integer partnerId,
                              @RequestParam String start,
                              @RequestParam String end,
                              @RequestParam(required = false) String innerCode) {
        Long amount = orderDao.sumOrderAmount(partnerId != null ? partnerId.longValue() : null, start, end, innerCode);
        return String.valueOf(amount != null ? amount : 0);
    }

    /**
     * 分成总金额
     */
    @GetMapping("/totalBill")
    public String totalBill(@RequestParam(required = false) Integer partnerId,
                            @RequestParam String start,
                            @RequestParam String end,
                            @RequestParam(required = false) String innerCode) {
        Long bill = orderDao.sumTotalBill(partnerId != null ? partnerId.longValue() : null, start, end, innerCode);
        return String.valueOf(bill != null ? bill : 0);
    }

    /**
     * 合作商分成汇总（分页）
     */
    @GetMapping("/partnerCollect")
    public Pager<PartnerCollectVO> partnerCollect(
            @RequestParam(required = false) String partnerName,
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(defaultValue = "1") long pageIndex,
            @RequestParam(defaultValue = "10") long pageSize) {

        long totalCount = orderDao.partnerCollectCount(partnerName, start, end);
        long offset = (pageIndex - 1) * pageSize;

        List<PartnerCollectVO> records;
        if (totalCount > 0) {
            records = orderDao.partnerCollect(partnerName, start, end, offset, pageSize);
        } else {
            records = Collections.emptyList();
        }

        Pager<PartnerCollectVO> pager = new Pager<>();
        pager.setPageIndex(pageIndex);
        pager.setPageSize(pageSize);
        pager.setTotalCount(totalCount);
        pager.setCurrentPageRecords(records);
        return pager;
    }

    /**
     * 汇总统计：订单数 + 收入 + 分成（一条SQL，一次调用搞定）
     */
    @GetMapping("/summary")
    public ReportSummaryVO summary(@RequestParam(required = false) Integer partnerId,
                                   @RequestParam String start,
                                   @RequestParam String end,
                                   @RequestParam(required = false) String innerCode) {
        ReportSummaryVO vo = orderDao.summary(partnerId != null ? partnerId.longValue() : null, start, end, innerCode);
        if (vo == null) {
            vo = new ReportSummaryVO();
            vo.setOrderCount(0L);
            vo.setOrderAmount(0L);
            vo.setTotalBill(0L);
        }
        return vo;
    }

    /**
     * 商品销售 TopN
     */
    @GetMapping("/skuTop/{topValue}/{start}/{end}")
    public List<SkuTopVO> skuTop(@PathVariable Integer topValue,
                                 @PathVariable String start,
                                 @PathVariable String end) {
        return orderDao.skuTop(topValue, start, end);
    }

    /**
     * 根据地区汇总销售额数据（销售量分布）
     */
    @GetMapping("/regionCollect/{start}/{end}")
    public Map<String, Object> regionCollect(@PathVariable String start,
                                              @PathVariable String end) {
        List<ChartVO> list = orderDao.regionCollect(start, end);
        List<String> xAxis = new ArrayList<>();
        List<Long> series = new ArrayList<>();
        if (list != null) {
            for (ChartVO item : list) {
                xAxis.add(item.getXAxis());
                series.add(item.getSeries());
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("xAxis", xAxis);
        result.put("series", series);
        return result;
    }

    /**
     * 获取销售额统计
     * collectType: 1=按日, 2=按月
     */
    @GetMapping("/amountCollect/{collectType}/{start}/{end}")
    public Map<String, Object> amountCollect(@PathVariable Integer collectType,
                                              @PathVariable String start,
                                              @PathVariable String end) {
        List<ChartVO> list;
        if (collectType == 2) {
            list = orderDao.amountCollectByMonth(start, end);
        } else {
            list = orderDao.amountCollectByDay(start, end);
        }
        List<String> xAxis = new ArrayList<>();
        List<Long> series = new ArrayList<>();
        if (list != null) {
            for (ChartVO item : list) {
                xAxis.add(item.getXAxis());
                series.add(item.getSeries());
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("xAxis", xAxis);
        result.put("series", series);
        return result;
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