package com.dkd.http.controller;

import com.dkd.http.request.OrderSearchReq;
import com.dkd.http.request.PayReq;
import com.dkd.http.vo.NativePayResp;
import com.dkd.http.vo.PayResp;
import com.dkd.http.vo.VendoutStatusResp;
import com.dkd.service.OrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单管理接口
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * 订单搜索
     */
    @GetMapping("/search")
    public Pager<OrderVO> search(OrderSearchReq req) {
        return orderService.search(req);
    }

    /**
     * 订单详情
     */
    @GetMapping("/{orderNo}")
    public OrderVO detail(@PathVariable String orderNo) {
        return orderService.getOrderDetail(orderNo);
    }

    /**
     * 订单退款
     */
    @PutMapping("/refund/{orderNo}")
    public boolean refund(@PathVariable String orderNo,
                          @RequestParam(required = false) String cancelDesc) {
        return orderService.refund(orderNo, cancelDesc);
    }

    // ==================== 支付接口 ====================

    /**
     * 小程序发起支付请求
     * POST /order/requestPay
     */
    @PostMapping("/requestPay")
    public PayResp requestPay(@RequestBody PayReq req) {
        log.info("小程序支付请求: innerCode={}, skuId={}", req.getInnerCode(), req.getSkuId());
        return orderService.requestPay(req);
    }

    /**
     * 屏幕端(Native)发起支付请求
     * POST /order/requestPay/native/{type}  (type: wxpay / alipay)
     */
    @PostMapping("/requestPay/native/{type}")
    public NativePayResp requestPayNative(@PathVariable String type, @RequestBody PayReq req) {
        log.info("屏幕端Native支付请求: type={}, innerCode={}, skuId={}", type, req.getInnerCode(), req.getSkuId());
        return orderService.requestPayNative(type, req);
    }

    /**
     * 取消支付
     * GET /order/cancelPay/{innerCode}/{orderNo}
     */
    @GetMapping("/cancelPay/{innerCode}/{orderNo}")
    public boolean cancelPay(@PathVariable String innerCode, @PathVariable String orderNo) {
        log.info("取消支付: innerCode={}, orderNo={}", innerCode, orderNo);
        return orderService.cancelPay(innerCode, orderNo);
    }

    /**
     * 获取OpenId（模拟）
     * GET /order/openid/{code}
     */
    @GetMapping("/openid/{code}")
    public String getOpenId(@PathVariable String code) {
        return orderService.getOpenId(code);
    }

    // ==================== 出货状态上报接口 ====================

    /**
     * 出货状态上报（手动触发）
     * POST /order/vendoutStatus/{orderNo}?success=true/false
     */
    @PostMapping("/vendoutStatus/{orderNo}")
    public VendoutStatusResp reportVendoutStatus(@PathVariable String orderNo,
                                                  @RequestParam(defaultValue = "true") boolean success) {
        log.info("出货状态上报: orderNo={}, success={}", orderNo, success);
        return orderService.reportVendoutStatus(orderNo, success);
    }

    /**
     * 手动触发出货指令
     * POST /order/vendout/{orderNo}
     */
    @PostMapping("/vendout/{orderNo}")
    public String sendVendoutCommand(@PathVariable String orderNo) {
        log.info("手动触发出货指令: orderNo={}", orderNo);
        OrderVO order = orderService.getOrderDetail(orderNo);
        if (order == null) {
            return "订单不存在";
        }
        // 转换为Entity发送MQTT
        com.dkd.entity.OrderEntity entity = new com.dkd.entity.OrderEntity();
        entity.setOrderNo(order.getOrderNo());
        entity.setInnerCode(order.getInnerCode());
        entity.setSkuId(order.getSkuId());
        entity.setAmount(order.getAmount());
        orderService.sendVendoutCommand(entity);
        return "出货指令已发送";
    }

    // ==================== 全局异常处理 ====================

    @org.springframework.web.bind.annotation.ExceptionHandler(com.dkd.exception.LogicException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleLogicException(com.dkd.exception.LogicException e) {
        log.warn("业务异常: {}", e.getMessage());
        java.util.Map<String, Object> error = new java.util.HashMap<>();
        error.put("code", 400);
        error.put("message", e.getMessage());
        return org.springframework.http.ResponseEntity.badRequest().body(error);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, Object>> handleException(Exception e) {
        log.error("系统异常", e);
        java.util.Map<String, Object> error = new java.util.HashMap<>();
        error.put("code", 500);
        error.put("message", "服务器内部错误: " + e.getMessage());
        return org.springframework.http.ResponseEntity.status(500).body(error);
    }

}
