package com.dkd.http.controller;

import com.dkd.http.request.OrderSearchReq;
import com.dkd.service.ReportOrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
@Slf4j
public class ReportOrderController {
    private final ReportOrderService reportOrderService;


    /**
     * 本周/月总收入情况
     *
     * @param req 查询条件
     * @return 分页数据
     */
    @GetMapping("/amountInfot")
    public Pager<OrderVO> amountInfot(OrderSearchReq req) {
        return reportOrderService.amountInfot(req);
    }


}
