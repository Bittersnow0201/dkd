package com.dkd.http.controller;

import com.dkd.http.request.RequestPayReq;
import com.dkd.service.OrderService;
import com.dkd.vo.PayUrlVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/screen")
@RequiredArgsConstructor
@Slf4j
public class ScreenOrderController {

    private final OrderService orderService;

    /**
     * 屏幕端扫码下单请求支付
     */
    @PostMapping("/requestPay/native/{type}")
    public PayUrlVO requestPay(
            @PathVariable String type,
            @RequestBody RequestPayReq req,
            @RequestHeader("requestId") String requestId) {
        return orderService.requestPay(req, type, requestId);
    }

    /**
     * 小程序下单
     */
    @PostMapping("/requestPay")
    public PayUrlVO miniProgramPay(@RequestBody RequestPayReq req) {
        return orderService.miniProgramPay(req);
    }

}
