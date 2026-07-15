package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.OrderCollectEntity;
import com.dkd.vo.BarCharVO;
import com.dkd.vo.WeekReportVO;

import java.util.List;

public interface ReportOrderService extends IService<OrderCollectEntity> {
    BarCharVO collectReport(String partnerId, String start, String end);

    WeekReportVO amountInfo(String partnerId, String start, String end);

    WeekReportVO orderCountInfo(String partnerId, String start, String end);

    Long orderAmount(String partnerId, String start, String end, String innerCode);

    Long orderCount(String partnerId, String start, String end, String innerCode);

    List<OrderCollectEntity> top12Collect(String partnerId);
}
