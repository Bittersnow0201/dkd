package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.OrderEntity;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;

public interface OrderService extends IService<OrderEntity> {

    /**
     * 订单搜索（分页）
     *
     * @param req 搜索条件
     * @return 分页结果
     */
    Pager<OrderVO> search(OrderSearchReq req);

    /**
     * 根据订单编号查询详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    OrderVO getOrderDetail(String orderNo);

    /**
     * 订单退款（仅更新订单状态，不调用第三方支付接口）
     *
     * @param orderNo    订单编号
     * @param cancelDesc 退款原因
     * @return 是否成功
     */
    boolean refund(String orderNo, String cancelDesc);

}

