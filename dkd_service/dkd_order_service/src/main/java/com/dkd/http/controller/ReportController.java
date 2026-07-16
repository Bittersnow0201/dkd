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

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 对账报表控制器
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final OrderDao orderDao;
    private final ReportService reportService;

    /**
     * 订单总数
     */
    @GetMapping("/report/orderCount")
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
    @GetMapping("/report/orderAmount")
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
    @GetMapping("/report/totalBill")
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
    @GetMapping("/report/partnerCollect")
    public Pager<PartnerCollectVO> partnerCollect(
            @RequestParam(required = false) String partnerName,
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(defaultValue = "1") long pageIndex,
            @RequestParam(defaultValue = "10") long pageSize) {

        long totalCount = orderDao.partnerCollectCount(partnerName, null, start, end);
        long offset = (pageIndex - 1) * pageSize;

        List<PartnerCollectVO> records;
        if (totalCount > 0) {
            records = orderDao.partnerCollect(partnerName, null, start, end, offset, pageSize);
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
    @GetMapping("/report/summary")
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
    @GetMapping("/report/skuTop/{topValue}/{start}/{end}")
    public List<SkuTopVO> skuTop(@PathVariable Integer topValue,
                                 @PathVariable String start,
                                 @PathVariable String end) {
        return orderDao.skuTop(topValue, start, end);
    }

    /**
     * 根据地区汇总销售额数据（销售量分布）
     */
    @GetMapping("/report/regionCollect/{start}/{end}")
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
    @GetMapping("/report/amountCollect/{collectType}/{start}/{end}")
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
    @GetMapping("/report/skuCollect/{innerCode}/{start}/{end}")
    public List<SkuCollectResp> skuCollect(
            @PathVariable String innerCode,
            @PathVariable String start,
            @PathVariable String end) {
        return reportService.skuCollect(innerCode, start, end);
    }

    /**
     * 合作商分成汇总列表（分页）- 首页"查看更多"跳转
     */
    @GetMapping("/report/search/{partnerId}")
    public Pager<PartnerCollectVO> search(
            @PathVariable Integer partnerId,
            @RequestParam(defaultValue = "1") long pageIndex,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(required = false) String nodeName) {

        long totalCount = orderDao.partnerCollectCount(null, nodeName, start, end);
        long offset = (pageIndex - 1) * pageSize;

        List<PartnerCollectVO> records;
        if (totalCount > 0) {
            records = orderDao.partnerCollect(null, nodeName, start, end, offset, pageSize);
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
     * 合作商分成汇总导出 - Excel
     */
    @GetMapping("/report/export/{partnerId}/{start}/{end}")
    public void export(
            @PathVariable Integer partnerId,
            @PathVariable String start,
            @PathVariable String end,
            @RequestParam(required = false) String nodeName,
            HttpServletResponse response) throws Exception {

        List<PartnerCollectVO> list = orderDao.partnerCollect(null, nodeName, start, end, 0L, 10000L);

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("合作商分成汇总_" + start + "_" + end, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".csv");

        StringBuilder sb = new StringBuilder();
        sb.append("日期,合作商名称,分成比例,收入(分),笔数,分成金额(分)\n");
        for (PartnerCollectVO vo : list) {
            sb.append(vo.getDate()).append(",")
              .append(vo.getOwnerName()).append(",")
              .append(vo.getRatio()).append(",")
              .append(vo.getOrderTotalMoney()).append(",")
              .append(vo.getOrderCount()).append(",")
              .append(vo.getTotalBill()).append("\n");
        }
        response.getWriter().write(sb.toString());
    }
}