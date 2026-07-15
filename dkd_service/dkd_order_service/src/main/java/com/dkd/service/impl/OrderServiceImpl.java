package com.dkd.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.TopicConfig;
import com.dkd.config.constant.OrderStatus;
import com.dkd.config.constant.PayStatus;
import com.dkd.contract.VendoutContract;
import com.dkd.contract.VendoutData;
import com.dkd.dao.OrderDao;
import com.dkd.entity.OrderEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.http.request.PayReq;
import com.dkd.http.vo.NativePayResp;
import com.dkd.http.vo.PayResp;
import com.dkd.http.vo.VendoutStatusResp;
import com.dkd.service.OrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderDao, OrderEntity> implements OrderService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired(required = false)
    private MqttClient mqttClient;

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

    // ==================== 支付相关 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayResp requestPay(PayReq req) {
        try {
            if (!StringUtils.hasText(req.getInnerCode())) {
                throw new LogicException("设备编号不能为空");
            }
            if (!StringUtils.hasText(req.getSkuId())) {
                throw new LogicException("商品ID不能为空");
            }

            // 获取SKU信息
            Long skuId = Long.valueOf(req.getSkuId());
            com.dkd.http.vo.SkuInfo sku = getSkuInfo(skuId);
            if (sku == null) {
                throw new LogicException("商品不存在");
            }

            // 创建订单
            OrderEntity order = buildOrder(req.getInnerCode(), sku, req.getOpenId(), "wxpay");
            this.save(order);
            log.info("小程序支付订单创建成功: {}", order.getOrderNo());

            // 发送出货指令
            sendVendoutCommand(order);

            // 构建支付响应参数
            PayResp resp = new PayResp();
            resp.setOrderNo(order.getOrderNo());
            Map<String, String> expand = new HashMap<>();
            expand.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
            expand.put("nonceStr", UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            expand.put("package", "prepay_id=" + UUID.randomUUID().toString().replace("-", ""));
            expand.put("signType", "MD5");
            expand.put("paySign", UUID.randomUUID().toString().replace("-", "").toUpperCase());
            resp.setExpand(expand);
            return resp;
        } catch (LogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("小程序支付失败", e);
            throw new RuntimeException("支付失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NativePayResp requestPayNative(String type, PayReq req) {
        try {
            if (!StringUtils.hasText(req.getInnerCode())) {
                throw new LogicException("设备编号不能为空");
            }
            if (!StringUtils.hasText(req.getSkuId())) {
                throw new LogicException("商品ID不能为空");
            }

            Long skuId = Long.valueOf(req.getSkuId());
            com.dkd.http.vo.SkuInfo sku = getSkuInfo(skuId);
            if (sku == null) {
                throw new LogicException("商品不存在");
            }

            String payType = StringUtils.hasText(type) ? type : "wxpay";
            OrderEntity order = buildOrder(req.getInnerCode(), sku, req.getOpenId(), payType);
            this.save(order);
            log.info("屏幕端Native支付订单创建成功: {}, payType={}", order.getOrderNo(), payType);

            sendVendoutCommand(order);

            NativePayResp resp = new NativePayResp();
            resp.setOrderNo(order.getOrderNo());
            resp.setCode_url("weixin://wxpay/bizpayurl?pr=" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            return resp;
        } catch (LogicException e) {
            throw e;
        } catch (Exception e) {
            log.error("屏幕端支付失败", e);
            throw new RuntimeException("支付失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelPay(String innerCode, String orderNo) {
        if (!StringUtils.hasText(orderNo)) {
            throw new LogicException("订单编号不能为空");
        }
        OrderEntity entity = this.lambdaQuery().eq(OrderEntity::getOrderNo, orderNo).one();
        if (entity == null) {
            throw new LogicException("订单不存在");
        }
        if (!Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_CREATE)
                && !Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_PAYED)) {
            throw new LogicException("该订单状态不允许取消");
        }

        OrderEntity update = new OrderEntity();
        update.setId(entity.getId());
        update.setStatus(OrderStatus.ORDER_STATUS_INVALID);
        update.setPayStatus(PayStatus.PAY_STATUS_REFUNDIED);
        update.setCancelDesc("用户取消支付");
        this.updateById(update);

        log.info("订单已取消: {}", orderNo);
        return true;
    }

    // ==================== 出货状态上报 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VendoutStatusResp reportVendoutStatus(String orderNo, boolean success) {
        if (!StringUtils.hasText(orderNo)) {
            throw new LogicException("订单编号不能为空");
        }

        OrderEntity entity = this.lambdaQuery().eq(OrderEntity::getOrderNo, orderNo).one();
        if (entity == null) {
            throw new LogicException("订单不存在");
        }

        VendoutStatusResp resp = new VendoutStatusResp();
        resp.setOrderNo(orderNo);

        if (success) {
            if (Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS)) {
                resp.setSuccess(true);
                resp.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS);
                resp.setMsg("该订单已出货成功，无需重复上报");
                return resp;
            }

            OrderEntity update = new OrderEntity();
            update.setId(entity.getId());
            update.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS);
            this.updateById(update);

            // 通知屏幕端出货完成
            notifyScreenVendout(entity.getInnerCode(), orderNo, true);

            resp.setSuccess(true);
            resp.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS);
            resp.setMsg("出货成功");
            log.info("订单 {} 出货成功（手动上报）", orderNo);
        } else {
            OrderEntity update = new OrderEntity();
            update.setId(entity.getId());
            update.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_FAIL);
            this.updateById(update);

            // 通知屏幕端出货失败
            notifyScreenVendout(entity.getInnerCode(), orderNo, false);

            resp.setSuccess(false);
            resp.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_FAIL);
            resp.setMsg("出货失败");
            log.info("订单 {} 出货失败（手动上报）", orderNo);
        }

        return resp;
    }

    // ==================== OpenId ====================

    @Override
    public String getOpenId(String code) {
        // 模拟返回openId
        return "mock_openid_" + (StringUtils.hasText(code) ? code.substring(0, Math.min(code.length(), 8)) : "default");
    }

    // ==================== MQTT出货指令 ====================

    @Override
    public void sendVendoutCommand(OrderEntity order) {
        if (mqttClient == null || !mqttClient.isConnected()) {
            log.warn("MQTT未连接，跳过发送出货指令");
            return;
        }

        try {
            VendoutContract contract = new VendoutContract();
            contract.setInnerCode(order.getInnerCode());

            VendoutData data = new VendoutData();
            data.setSkuId(order.getSkuId());
            data.setOrderNo(order.getOrderNo());
            data.setChannelCode("01"); // 模拟货道编号
            data.setAmount(order.getAmount());
            contract.setVendoutData(data);

            String topic = TopicConfig.getVendoutTopic(order.getInnerCode());
            String payload = JSON.toJSONString(contract);

            mqttClient.publish(topic, payload.getBytes(), 2, false);

            log.info("出货指令已发送: topic={}, orderNo={}", topic, order.getOrderNo());
        } catch (Exception e) {
            log.error("发送出货指令失败: orderNo={}", order.getOrderNo(), e);
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 构建订单实体（只设置核心字段，避免数据库字段缺失报错）
     */
    private OrderEntity buildOrder(String innerCode, com.dkd.http.vo.SkuInfo sku, String openId, String payType) {
        OrderEntity order = new OrderEntity();
        order.setOrderNo(generateOrderNo());
        order.setInnerCode(innerCode);
        order.setSkuId(sku.getSkuId());
        order.setSkuName(sku.getSkuName());
        order.setClassId(sku.getClassId());
        order.setPrice(sku.getPrice());
        order.setAmount(sku.getPrice());
        order.setPayType(payType);
        order.setPayStatus(PayStatus.PAY_STATUS_PAYED);
        order.setStatus(OrderStatus.ORDER_STATUS_PAYED);
        // openId、bill、cancelDesc 不设置（保持 null），MyBatis-Plus 默认不会插入 null 字段
        return order;
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "DKD" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
    }

    /**
     * 获取SKU信息（模拟，避免跨模块依赖vm-service的SkuEntity）
     */
    private com.dkd.http.vo.SkuInfo getSkuInfo(Long skuId) {
        com.dkd.http.vo.SkuInfo sku = new com.dkd.http.vo.SkuInfo();
        sku.setSkuId(skuId);
        sku.setSkuName("商品" + skuId);
        sku.setPrice(200);
        sku.setClassId(1);
        sku.setUnit("件");
        sku.setImage("images/pd-004.png");
        return sku;
    }

    /**
     * 通知屏幕端出货结果
     */
    private void notifyScreenVendout(String innerCode, String orderNo, boolean success) {
        if (mqttClient == null || !mqttClient.isConnected()) {
            return;
        }
        try {
            String screenTopic = "$share/screen/vm/" + innerCode + "/vendout";
            String payload = "{\"orderNo\":\"" + orderNo + "\",\"success\":" + success + "}";
            mqttClient.publish(screenTopic, payload.getBytes(), 2, false);
            log.info("已通知屏幕端出货结果: topic={}", screenTopic);
        } catch (Exception e) {
            log.error("通知屏幕端失败", e);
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

