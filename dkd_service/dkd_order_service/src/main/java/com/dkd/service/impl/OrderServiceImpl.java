package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.OrderStatus;
import com.dkd.config.constant.PayStatus;
import com.dkd.dao.OrderDao;
import com.dkd.entity.OrderEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.service.OrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Collectors;


@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderDao, OrderEntity> implements OrderService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public Pager<OrderVO> search(OrderSearchReq req) {
        long pageIndex = req.getPageIndex() == null || req.getPageIndex() <= 0 ? 1 : req.getPageIndex();
        long pageSize = req.getPageSize() == null || req.getPageSize() <= 0 ? 10 : req.getPageSize();

        LambdaQueryWrapper<OrderEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(req.getOrderNo())) {
            wrapper.like(OrderEntity::getOrderNo, req.getOrderNo());
        }
        if (StringUtils.hasText(req.getStartDate()) && StringUtils.hasText(req.getEndDate())) {

            LocalDateTime startTime = LocalDate.parse(req.getStartDate(), DATE_FORMATTER).atStartOfDay();
            LocalDateTime endTime = LocalDate.parse(req.getEndDate(), DATE_FORMATTER).atTime(LocalTime.MAX);
            wrapper.between(OrderEntity::getCreateTime, startTime, endTime);
        }
        wrapper.orderByDesc(OrderEntity::getCreateTime);

        Page<OrderEntity> entityPage = new Page<>(pageIndex, pageSize);
        Page<OrderEntity> resultPage = this.page(entityPage, wrapper);

        Pager<OrderVO> pager = new Pager<>();
        pager.setPageIndex(resultPage.getCurrent());
        pager.setPageSize(resultPage.getSize());
        pager.setTotalCount(resultPage.getTotal());
        pager.setCurrentPageRecords(resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        return pager;

    }

    @Override
    public OrderVO getOrderDetail(String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            throw new LogicException("订单编号不能为空");
        }
        OrderEntity entity = this.lambdaQuery().eq(OrderEntity::getOrderNo, orderNo).one();
        if (entity == null) {
            throw new LogicException("订单不存在");
        }
        return convertToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refund(String orderNo, String cancelDesc) {
        if (!StringUtils.hasText(orderNo)) {
            throw new LogicException("订单编号不能为空");
        }

        OrderEntity entity = this.lambdaQuery().eq(OrderEntity::getOrderNo, orderNo).one();
        if (entity == null) {
            throw new LogicException("订单不存在");
        }
        // 仅已支付且未出货成功的订单可退款
        if (!Objects.equals(entity.getPayStatus(), PayStatus.PAY_STATUS_PAYED)) {
            throw new LogicException("该订单未支付，无法退款");
        }
        if (Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS)) {
            throw new LogicException("已出货成功的订单不允许退款");
        }
        if (Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_INVALID)) {
            throw new LogicException("订单已失效，无需重复退款");
        }
        if (Objects.equals(entity.getPayStatus(), PayStatus.PAY_STATUS_REFUNDIED)) {
            throw new LogicException("该订单已退款，无需重复操作");
        }

        OrderEntity update = new OrderEntity();
        update.setId(entity.getId());
        update.setPayStatus(PayStatus.PAY_STATUS_REFUNDIED);
        update.setStatus(OrderStatus.ORDER_STATUS_INVALID);
        update.setCancelDesc(StringUtils.hasText(cancelDesc) ? cancelDesc : "后台管理员退款");


        return this.updateById(update);
    }

    private OrderVO convertToVO(OrderEntity entity) {
        if (entity == null) {
            return null;
        }
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

}

