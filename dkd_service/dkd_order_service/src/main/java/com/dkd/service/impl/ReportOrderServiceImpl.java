package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.PayStatus;
import com.dkd.dao.ReportOrderDao;
import com.dkd.entity.OrderCollectEntity;
import com.dkd.entity.OrderEntity;
import com.dkd.service.OrderService;
import com.dkd.service.ReportOrderService;
import com.dkd.vo.BarCharVO;
import com.dkd.vo.WeekReportVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportOrderServiceImpl extends ServiceImpl<ReportOrderDao,
        OrderCollectEntity> implements ReportOrderService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OrderService orderService;

    @Override
    public BarCharVO collectReport(String partnerId, String startStr, String endStr) {
        BarCharVO vo = new BarCharVO();
        int ownerId = parseOwnerId(partnerId);
        if (ownerId <= 0) return vo;

        LocalDate startDate = parseDate(startStr);
        LocalDate endDate = parseDate(endStr);
        if (startDate == null || endDate == null) return vo;

        List<OrderCollectEntity> records = lambdaQuery()
                .eq(OrderCollectEntity::getOwnerId, ownerId)
                .ge(OrderCollectEntity::getDate, startDate.atStartOfDay())
                .le(OrderCollectEntity::getDate, endDate.atTime(LocalTime.MAX))
                .orderByAsc(OrderCollectEntity::getDate)
                .list();

        Map<LocalDate, Long> dailySum = records.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getDate().toLocalDate(),
                        Collectors.summingLong(OrderCollectEntity::getOrderTotalMoney)));

        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            vo.getXAxis().add(d.format(DATE_FMT));
            vo.getSeries().add(Math.toIntExact(dailySum.getOrDefault(d, 0L)));
        }
        return vo;
    }

    @Override
    public WeekReportVO amountInfo(String partnerId, String startStr, String endStr) {
        return computeWeekReport(partnerId, startStr, endStr,
                (ownerId, start, end) -> sumAmountFromCollect(String.valueOf(ownerId), start, end));
    }

    @Override
    public WeekReportVO orderCountInfo(String partnerId, String startStr, String endStr) {
        return computeWeekReport(partnerId, startStr, endStr,
                (ownerId, start, end) -> (long) sumOrderCount(ownerId, start, end));
    }

    @Override
    public Long orderAmount(String partnerId, String startStr, String endStr, String innerCode) {
        LocalDateTime[] range = parseDateTimeRange(startStr, endStr);
        if (range == null) return 0L;

        if (!Strings.isNullOrEmpty(innerCode)) {
            return sumAmountFromOrders(partnerId, innerCode, range[0], range[1]);
        }
        return sumAmountFromCollect(partnerId, range[0], range[1]);
    }

    @Override
    public Long orderCount(String partnerId, String startStr, String endStr, String innerCode) {
        LocalDateTime[] range = parseDateTimeRange(startStr, endStr);
        if (range == null) return 0L;

        if (!Strings.isNullOrEmpty(innerCode)) {
            LambdaQueryWrapper<OrderEntity> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(OrderEntity::getInnerCode, innerCode);
            wrapper.eq(OrderEntity::getPayStatus, PayStatus.PAY_STATUS_PAYED);
            if (!Strings.isNullOrEmpty(partnerId)) {
                wrapper.eq(OrderEntity::getOwnerId, Integer.parseInt(partnerId));
            }
            wrapper.ge(OrderEntity::getCreateTime, range[0]);
            wrapper.le(OrderEntity::getCreateTime, range[1]);
            return (long) orderService.count(wrapper);
        }

        LambdaQueryWrapper<OrderCollectEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(partnerId)) {
            wrapper.eq(OrderCollectEntity::getOwnerId, Integer.parseInt(partnerId));
        }
        wrapper.ge(OrderCollectEntity::getDate, range[0]);
        wrapper.le(OrderCollectEntity::getDate, range[1]);
        return baseMapper.selectList(wrapper).stream()
                .mapToLong(OrderCollectEntity::getOrderCount).sum();
    }

    @Override
    public List<OrderCollectEntity> top12Collect(String partnerId) {
        int ownerId = parseOwnerId(partnerId);
        if (ownerId <= 0) return Collections.emptyList();

        return lambdaQuery()
                .eq(OrderCollectEntity::getOwnerId, ownerId)
                .orderByDesc(OrderCollectEntity::getDate)
                .last("LIMIT 12")
                .list();
    }

    // ========== 抽取的公共方法 ==========

    private int parseOwnerId(String partnerId) {
        if (partnerId == null || partnerId.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(partnerId);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FMT);
        } catch (Exception e) {
            log.warn("无效的日期: {}", dateStr);
            return null;
        }
    }

    private LocalDateTime[] parseDateTimeRange(String startStr, String endStr) {
        try {
            return new LocalDateTime[]{
                    LocalDateTime.parse(startStr, DATETIME_FMT),
                    LocalDateTime.parse(endStr, DATETIME_FMT)
            };
        } catch (Exception e) {
            log.warn("无效的时间范围: {} ~ {}", startStr, endStr);
            return null;
        }
    }

    private WeekReportVO computeWeekReport(String partnerId, String startStr, String endStr,
                                           ValueComputer computer) {
        WeekReportVO vo = new WeekReportVO();
        int ownerId = parseOwnerId(partnerId);
        if (ownerId <= 0) return vo;

        LocalDateTime[] range = parseDateTimeRange(startStr, endStr);
        if (range == null) return vo;

        long current = computer.compute(ownerId, range[0], range[1]);
        long durationSeconds = ChronoUnit.SECONDS.between(range[0], range[1]);
        long previous = computer.compute(ownerId, range[0].minusSeconds(durationSeconds), range[0]);

        vo.setCurrentAmount(String.valueOf(current));
        setPercent(vo, current, previous);
        return vo;
    }

    private void setPercent(WeekReportVO vo, long current, long previous) {
        if (previous == 0) {
            vo.setPercent(current > 0 ? "100" : "0");
        } else {
            double pct = ((double) (current - previous) / previous) * 100;
            vo.setPercent(String.format("%.2f", pct));
        }
    }

    @FunctionalInterface
    private interface ValueComputer {
        long compute(int ownerId, LocalDateTime start, LocalDateTime end);
    }

    // ========== 数据查询方法 ==========

    private long sumAmountFromOrders(String partnerId, String innerCode, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<OrderEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(OrderEntity::getInnerCode, innerCode);
        wrapper.eq(OrderEntity::getPayStatus, PayStatus.PAY_STATUS_PAYED);
        if (!Strings.isNullOrEmpty(partnerId)) {
            wrapper.eq(OrderEntity::getOwnerId, Integer.parseInt(partnerId));
        }
        wrapper.ge(OrderEntity::getCreateTime, start);
        wrapper.le(OrderEntity::getCreateTime, end);

        return orderService.list(wrapper).stream()
                .mapToLong(o -> o.getAmount() != null ? o.getAmount() : 0).sum();
    }

    private long sumAmountFromCollect(String partnerId, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<OrderCollectEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(partnerId)) {
            wrapper.eq(OrderCollectEntity::getOwnerId, Integer.parseInt(partnerId));
        }
        wrapper.ge(OrderCollectEntity::getDate, start);
        wrapper.le(OrderCollectEntity::getDate, end);

        return baseMapper.selectList(wrapper).stream()
                .mapToLong(OrderCollectEntity::getOrderTotalMoney).sum();
    }

    private int sumOrderCount(int ownerId, LocalDateTime start, LocalDateTime end) {
        return lambdaQuery()
                .eq(OrderCollectEntity::getOwnerId, ownerId)
                .ge(OrderCollectEntity::getDate, start)
                .le(OrderCollectEntity::getDate, end)
                .list().stream()
                .mapToInt(OrderCollectEntity::getOrderCount).sum();
    }
}
