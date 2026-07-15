package com.dkd.service;

import com.dkd.http.response.SkuCollectResp;

import java.util.List;

public interface ReportService {

    /**
     * 时间范围内订单数（返回字符串，兼容前端）
     */
    String orderCount(String start, String end, String innerCode, Integer partnerId);

    /**
     * 时间范围内销售额（分，返回字符串）
     */
    String orderAmount(String start, String end, String innerCode, Integer partnerId);

    /**
     * 设备商品销量汇总
     */
    List<SkuCollectResp> skuCollect(String innerCode, String start, String end);
}
