package com.dkd.http.controller;

import com.dkd.http.request.OrderSearchReq;
import com.dkd.service.OrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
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
     *
     * @param req 查询条件
     * @return 分页数据
     */
    @GetMapping("/search")
    public Pager<OrderVO> search(OrderSearchReq req) {
        return orderService.search(req);
    }

    /**
     * 订单详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    @GetMapping("/{orderNo}")
    public OrderVO detail(@PathVariable String orderNo) {
        return orderService.getOrderDetail(orderNo);
    }

    /**
     * 订单退款
     *
     * @param orderNo    订单编号
     * @param cancelDesc 退款原因
     * @return 是否成功
     */
    @PutMapping("/refund/{orderNo}")
    public boolean refund(@PathVariable String orderNo,
                          @RequestParam(required = false) String cancelDesc) {
        return orderService.refund(orderNo, cancelDesc);
    }

}
