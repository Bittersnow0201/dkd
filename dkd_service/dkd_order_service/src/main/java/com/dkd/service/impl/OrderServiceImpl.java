package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.OrderStatus;
import com.dkd.config.constant.PayStatus;
import com.dkd.dao.OrderDao;
import com.dkd.entity.OrderEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.http.request.RequestPayReq;
import com.dkd.service.OrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import com.dkd.vo.PayUrlVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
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
        if (StringUtils.hasText(req.getOpenId())) {
            wrapper.eq(OrderEntity::getOpenId, req.getOpenId());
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayUrlVO miniProgramPay(RequestPayReq req) {
        if (req == null || req.getSkuId() == null) {
            log.warn("miniProgramPay: 请求参数为空");
            throw new LogicException("请求参数不能为空");
        }

        String orderNo = generateOrderNo();
        OrderEntity order = new OrderEntity();
        order.setId(Long.parseLong(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + (int)(Math.random() * 100)));
        order.setOrderNo(orderNo);
        order.setInnerCode(req.getInnerCode());
        order.setSkuId(req.getSkuId());
        order.setOpenId(req.getOpenId());
        order.setStatus(OrderStatus.ORDER_STATUS_CREATE);
        order.setPayStatus(PayStatus.PAY_STATUS_NOPAY);
        order.setPayType("wxpay");
        order.setAmount(0);
        order.setPrice(0);

        save(order);

        // 模拟返回支付参数（实际项目返回微信小程序调起支付的参数）
        String codeUrl = "weixin://pay/" + orderNo;
        return new PayUrlVO(codeUrl);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelPay(String orderNo, String type) {
        if (orderNo == null || orderNo.trim().isEmpty()) {
            log.warn("cancelPay: 订单号为空");
            return false;
        }

        OrderEntity order = this.lambdaQuery().eq(OrderEntity::getOrderNo, orderNo).one();
        if (order == null) {
            log.warn("cancelPay: 订单不存在, orderNo: {}", orderNo);
            return false;
        }

        // 只有未支付的订单可以取消
        if (!order.getPayStatus().equals(PayStatus.PAY_STATUS_NOPAY)) {
            log.warn("cancelPay: 订单已支付，无法取消, orderNo: {}", orderNo);
            return false;
        }
        // 已取消的订单不允许重复取消
        if (OrderStatus.ORDER_STATUS_INVALID.equals(order.getStatus())) {
            log.warn("cancelPay: 订单已取消，无需重复操作, orderNo: {}", orderNo);
            return false;
        }

        order.setStatus(OrderStatus.ORDER_STATUS_INVALID);
        order.setCancelDesc("支付超时取消");
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayUrlVO requestPay(RequestPayReq req, String type, String requestId) {
        if (req == null || req.getSkuId() == null) {
            log.warn("requestPay: 请求参数为空");
            throw new LogicException("请求参数不能为空");
        }

        // 生成订单号
        String orderNo = generateOrderNo();

        OrderEntity order = new OrderEntity();
        order.setId(Long.parseLong(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + (int)(Math.random() * 100)));
        order.setOrderNo(orderNo);
        order.setInnerCode(req.getInnerCode());
        order.setSkuId(req.getSkuId());
        order.setOpenId(req.getOpenId());
        order.setStatus(OrderStatus.ORDER_STATUS_CREATE);
        order.setPayStatus(PayStatus.PAY_STATUS_NOPAY);
        order.setPayType(type);
        // 金额等字段在支付回调时更新
        order.setAmount(0);
        order.setPrice(0);

        save(order);

        // 模拟调用支付网关获取二维码（实际项目对接微信/支付宝支付）
        String codeUrl = "weixin://pay/" + orderNo;

        return new PayUrlVO(codeUrl);
    }

    /**
     * 生成订单编号: 时间戳 + 6位随机数
     */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String uuidSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return timestamp + uuidSuffix;
    }

    /**
     * 每分钟执行一次，自动取消超过30分钟未支付的订单
     */
    @Scheduled(fixedRate = 60000)
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelExpiredOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(30);
        LambdaQueryWrapper<OrderEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(OrderEntity::getPayStatus, PayStatus.PAY_STATUS_NOPAY);
        wrapper.eq(OrderEntity::getStatus, OrderStatus.ORDER_STATUS_CREATE);
        wrapper.lt(OrderEntity::getCreateTime, deadline);

        List<OrderEntity> expiredOrders = baseMapper.selectList(wrapper);
        for (OrderEntity order : expiredOrders) {
            order.setStatus(OrderStatus.ORDER_STATUS_INVALID);
            order.setCancelDesc("支付超时自动取消");
            baseMapper.updateById(order);
            log.info("自动取消超时订单: {}, 创建时间: {}", order.getOrderNo(), order.getCreateTime());
        }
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

