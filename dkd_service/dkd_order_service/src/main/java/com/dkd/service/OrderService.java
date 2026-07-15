package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.OrderEntity;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.http.request.RequestPayReq;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import com.dkd.vo.PayUrlVO;

import java.util.Map;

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

    /**
     * 屏幕端扫码下单请求支付
     *
     * @param req   请求参数
     * @param type  支付类型 wxpay/alipay
     * @param requestId 请求唯一标识
     * @return 支付二维码URL
     */
    PayUrlVO requestPay(RequestPayReq req, String type, String requestId);

    /**
     * 小程序下单
     *
     * @param req 请求参数
     * @return 支付二维码URL
     */
    PayUrlVO miniProgramPay(RequestPayReq req);

    /**
     * 取消支付（支付超时）
     *
     * @param orderNo 订单编号
     * @param type    支付类型
     * @return 是否成功
     */
    boolean cancelPay(String orderNo, String type);
}

