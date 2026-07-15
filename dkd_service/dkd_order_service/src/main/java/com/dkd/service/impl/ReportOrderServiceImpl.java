package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.OrderDao;
import com.dkd.dao.ReportOrderDao;
import com.dkd.entity.OrderCollectEntity;
import com.dkd.entity.OrderEntity;
import com.dkd.service.ReportOrderService;
import com.dkd.vo.BarCharVO;
import com.dkd.vo.WeekReportVO;
import com.google.common.base.Strings;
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
@Slf4j
public class ReportOrderServiceImpl extends ServiceImpl<ReportOrderDao,
        OrderCollectEntity> implements ReportOrderService {

    private final OrderDao orderDao;

    public ReportOrderServiceImpl(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    @Override
    public BarCharVO collectReport(String partnerId, String startStr, String endStr) {
        BarCharVO vo = new BarCharVO();

        // 参数校验
        if (partnerId == null || partnerId.trim().isEmpty()) {
            log.warn("collectReport: 合作商ID为空");
            return vo;
        }
        int ownerId;
        try {
            ownerId = Integer.parseInt(partnerId);
        } catch (NumberFormatException e) {
            log.warn("collectReport: 无效的合作商ID: {}", partnerId);
            return vo;
        }

        LocalDate startDate;
        LocalDate endDate;
        try {
            startDate = LocalDate.parse(startStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            endDate = LocalDate.parse(endStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            log.warn("collectReport: 无效的日期范围: {} ~ {}", startStr, endStr);
            return vo;
        }

        List<OrderCollectEntity> records = lambdaQuery()
                .eq(OrderCollectEntity::getOwnerId, ownerId)
                .ge(OrderCollectEntity::getDate, startDate.atStartOfDay())
                .le(OrderCollectEntity::getDate, endDate.atTime(LocalTime.MAX))
                .orderByAsc(OrderCollectEntity::getDate)
                .list();

        // 按天分组汇总金额
        Map<LocalDate, Long> dailySum = records.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getDate().toLocalDate(),
                        Collectors.summingLong(OrderCollectEntity::getOrderTotalMoney)
                ));

        // 补全日期范围，没有数据的天填 0
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            vo.getXAxis().add(d.format(formatter));
            vo.getSeries().add(Math.toIntExact(dailySum.getOrDefault(d, 0L)));
        }

        return vo;
    }

    @Override
    public WeekReportVO amountInfo(String partnerId, String startStr, String endStr) {
        WeekReportVO vo = new WeekReportVO();

        if (partnerId == null || partnerId.trim().isEmpty()) {
            log.warn("amountInfo: 合作商ID为空");
            return vo;
        }
        int ownerId;
        try {
            ownerId = Integer.parseInt(partnerId);
        } catch (NumberFormatException e) {
            log.warn("amountInfo: 无效的合作商ID: {}", partnerId);
            return vo;
        }

        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            startTime = LocalDateTime.parse(startStr, dtFormatter);
            endTime = LocalDateTime.parse(endStr, dtFormatter);
        } catch (Exception e) {
            log.warn("amountInfo: 无效的时间范围: {} ~ {}", startStr, endStr);
            return vo;
        }

        // 当前周期营收
        long currentAmount = sumAmountFromCollect(String.valueOf(ownerId), startTime, endTime);

        // 上一周期（相同时长）
        long durationSeconds = ChronoUnit.SECONDS.between(startTime, endTime);
        LocalDateTime prevStart = startTime.minusSeconds(durationSeconds);
        LocalDateTime prevEnd = startTime;
        long prevAmount = sumAmountFromCollect(String.valueOf(ownerId), prevStart, prevEnd);

        vo.setCurrentAmount(String.valueOf(currentAmount));

        if (prevAmount == 0) {
            vo.setPercent(currentAmount > 0 ? "100" : "0");
        } else {
            double pct = ((double) (currentAmount - prevAmount) / prevAmount) * 100;
            vo.setPercent(String.format("%.2f", pct));
        }

        return vo;
    }

    @Override
    public WeekReportVO orderCountInfo(String partnerId, String startStr, String endStr) {
        WeekReportVO vo = new WeekReportVO();

        // 参数校验
        if (partnerId == null || partnerId.trim().isEmpty()) {
            log.warn("orderCountInfo: 合作商ID为空");
            return vo;
        }
        int ownerId;
        try {
            ownerId = Integer.parseInt(partnerId);
        } catch (NumberFormatException e) {
            log.warn("orderCountInfo: 无效的合作商ID: {}", partnerId);
            return vo;
        }

        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            startTime = LocalDateTime.parse(startStr, dtFormatter);
            endTime = LocalDateTime.parse(endStr, dtFormatter);
        } catch (Exception e) {
            log.warn("orderCountInfo: 无效的时间范围: {} ~ {}", startStr, endStr);
            return vo;
        }

        // 当前周期订单数
        int currentCount = sumOrderCount(ownerId, startTime, endTime);

        // 上一周期（相同时长）
        long durationSeconds = ChronoUnit.SECONDS.between(startTime, endTime);
        LocalDateTime prevStart = startTime.minusSeconds(durationSeconds);
        LocalDateTime prevEnd = startTime;
        int prevCount = sumOrderCount(ownerId, prevStart, prevEnd);

        vo.setCurrentAmount(String.valueOf(currentCount));

        // 计算环比百分比
        if (prevCount == 0) {
            vo.setPercent(currentCount > 0 ? "100" : "0");
        } else {
            double pct = ((double) (currentCount - prevCount) / prevCount) * 100;
            vo.setPercent(String.format("%.2f", pct));
        }

        return vo;
    }

    @Override
    public Long orderAmount(String partnerId, String startStr, String endStr, String innerCode) {
        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            startTime = LocalDateTime.parse(startStr, dtFormatter);
            endTime = LocalDateTime.parse(endStr, dtFormatter);
        } catch (Exception e) {
            log.warn("orderAmount: 无效的时间范围: {} ~ {}", startStr, endStr);
            return 0L;
        }

        if (!Strings.isNullOrEmpty(innerCode)) {
            // 按售货机编号查询 tb_order
            return sumAmountFromOrders(partnerId, innerCode, startTime, endTime);
        }

        // 按合作商查询 tb_order_collect
        return sumAmountFromCollect(partnerId, startTime, endTime);
    }

    @Override
    public Long orderCount(String partnerId, String startStr, String endStr, String innerCode) {
        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            startTime = LocalDateTime.parse(startStr, dtFormatter);
            endTime = LocalDateTime.parse(endStr, dtFormatter);
        } catch (Exception e) {
            log.warn("orderCount: 无效的时间范围: {} ~ {}", startStr, endStr);
            return 0L;
        }

        if (!Strings.isNullOrEmpty(innerCode)) {
            // 按售货机编号查询 tb_order
            LambdaQueryWrapper<OrderEntity> wrapper = Wrappers.lambdaQuery();
            wrapper.eq(OrderEntity::getInnerCode, innerCode);
            wrapper.eq(OrderEntity::getPayStatus, 1);
            if (!Strings.isNullOrEmpty(partnerId)) {
                wrapper.eq(OrderEntity::getOwnerId, Integer.parseInt(partnerId));
            }
            wrapper.ge(OrderEntity::getCreateTime, startTime);
            wrapper.le(OrderEntity::getCreateTime, endTime);
            return (long) orderDao.selectCount(wrapper);
        }

        // 按合作商查询 tb_order_collect
        LambdaQueryWrapper<OrderCollectEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(partnerId)) {
            wrapper.eq(OrderCollectEntity::getOwnerId, Integer.parseInt(partnerId));
        }
        wrapper.ge(OrderCollectEntity::getDate, startTime);
        wrapper.le(OrderCollectEntity::getDate, endTime);
        List<OrderCollectEntity> list = baseMapper.selectList(wrapper);
        return list.stream().mapToLong(OrderCollectEntity::getOrderCount).sum();
    }

    @Override
    public List<OrderCollectEntity> top12Collect(String partnerId) {
        if (partnerId == null || partnerId.trim().isEmpty()) {
            log.warn("top12Collect: 合作商ID为空");
            return Collections.emptyList();
        }
        int ownerId;
        try {
            ownerId = Integer.parseInt(partnerId);
        } catch (NumberFormatException e) {
            log.warn("top12Collect: 无效的合作商ID: {}", partnerId);
            return Collections.emptyList();
        }

        return lambdaQuery()
                .eq(OrderCollectEntity::getOwnerId, ownerId)
                .orderByDesc(OrderCollectEntity::getDate)
                .last("LIMIT 12")
                .list();
    }

    /**
     * 从 tb_order 汇总支付金额（支持按 innerCode 筛选）
     */
    private long sumAmountFromOrders(String partnerId, String innerCode, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<OrderEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(OrderEntity::getInnerCode, innerCode);
        wrapper.eq(OrderEntity::getPayStatus, 1); // 已支付
        if (!Strings.isNullOrEmpty(partnerId)) {
            wrapper.eq(OrderEntity::getOwnerId, Integer.parseInt(partnerId));
        }
        wrapper.ge(OrderEntity::getCreateTime, start);
        wrapper.le(OrderEntity::getCreateTime, end);

        List<OrderEntity> list = orderDao.selectList(wrapper);
        return list.stream().mapToLong(o -> o.getAmount() != null ? o.getAmount() : 0).sum();
    }

    /**
     * 从 tb_order_collect 汇总营收金额
     */
    private long sumAmountFromCollect(String partnerId, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<OrderCollectEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(partnerId)) {
            wrapper.eq(OrderCollectEntity::getOwnerId, Integer.parseInt(partnerId));
        }
        wrapper.ge(OrderCollectEntity::getDate, start);
        wrapper.le(OrderCollectEntity::getDate, end);

        List<OrderCollectEntity> list = baseMapper.selectList(wrapper);
        return list.stream().mapToLong(OrderCollectEntity::getOrderTotalMoney).sum();
    }

    /**
     * 查询指定合作商在时间范围内的订单总数
     */
    private int sumOrderCount(int ownerId, LocalDateTime start, LocalDateTime end) {
        List<OrderCollectEntity> records = lambdaQuery()
                .eq(OrderCollectEntity::getOwnerId, ownerId)
                .ge(OrderCollectEntity::getDate, start)
                .le(OrderCollectEntity::getDate, end)
                .list();
        return records.stream().mapToInt(OrderCollectEntity::getOrderCount).sum();
    }
}
