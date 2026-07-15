package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dkd.config.constant.PayStatus;
import com.dkd.dao.OrderDao;
import com.dkd.entity.OrderEntity;
import com.dkd.http.response.SkuCollectResp;
import com.dkd.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final OrderDao orderDao;

    @Override
    public String orderCount(String start, String end, String innerCode, Integer partnerId) {
        Integer count = orderDao.selectCount(baseWrapper(start, end, innerCode, partnerId));
        return String.valueOf(count == null ? 0 : count);
    }

    @Override
    public String orderAmount(String start, String end, String innerCode, Integer partnerId) {
        QueryWrapper<OrderEntity> qw = baseWrapper(start, end, innerCode, partnerId);
        qw.select("IFNULL(SUM(amount),0) AS amount");
        List<Map<String, Object>> maps = orderDao.selectMaps(qw);
        if (maps == null || maps.isEmpty() || maps.get(0) == null || maps.get(0).get("amount") == null) {
            return "0";
        }
        return String.valueOf(maps.get(0).get("amount"));
    }

    @Override
    public List<SkuCollectResp> skuCollect(String innerCode, String start, String end) {
        QueryWrapper<OrderEntity> qw = baseWrapper(start, end, innerCode, null);
        qw.select("sku_name AS skuName", "COUNT(1) AS cnt");
        qw.groupBy("sku_name");
        qw.orderByDesc("cnt");
        List<Map<String, Object>> maps = orderDao.selectMaps(qw);
        List<SkuCollectResp> result = new ArrayList<>();
        if (maps == null) {
            return result;
        }
        for (Map<String, Object> map : maps) {
            Object name = map.get("skuName");
            if (name == null) {
                name = map.get("sku_name");
            }
            Object cnt = map.get("cnt");
            if (cnt == null) {
                cnt = map.get("COUNT(1)");
            }
            result.add(new SkuCollectResp(
                    name == null ? "" : String.valueOf(name),
                    cnt == null ? 0 : Integer.parseInt(String.valueOf(cnt))
            ));
        }
        return result;
    }

    private QueryWrapper<OrderEntity> baseWrapper(String start, String end, String innerCode, Integer partnerId) {
        QueryWrapper<OrderEntity> qw = new QueryWrapper<>();
        qw.eq("pay_status", PayStatus.PAY_STATUS_PAYED);
        if (StringUtils.hasText(innerCode)) {
            qw.eq("inner_code", innerCode);
        }
        if (partnerId != null) {
            qw.eq("owner_id", partnerId);
        }
        LocalDateTime startTime = parseStart(start);
        LocalDateTime endTime = parseEnd(end);
        if (startTime != null) {
            qw.ge("create_time", startTime);
        }
        if (endTime != null) {
            qw.le("create_time", endTime);
        }
        return qw;
    }

    private LocalDateTime parseStart(String start) {
        if (!StringUtils.hasText(start)) {
            return null;
        }
        try {
            if (start.length() > 10) {
                return LocalDateTime.parse(start, DT);
            }
            return LocalDate.parse(start, D).atStartOfDay();
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDateTime parseEnd(String end) {
        if (!StringUtils.hasText(end)) {
            return null;
        }
        try {
            if (end.length() > 10) {
                return LocalDateTime.parse(end, DT);
            }
            return LocalDate.parse(end, D).atTime(23, 59, 59);
        } catch (Exception e) {
            return null;
        }
    }
}
