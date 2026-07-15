package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.OrderEntity;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.http.request.PayReq;
import com.dkd.http.request.RequestPayReq;
import com.dkd.http.vo.NativePayResp;
import com.dkd.http.vo.PayResp;
import com.dkd.http.vo.VendoutStatusResp;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import com.dkd.vo.PayUrlVO;

import java.util.Map;

public interface OrderService extends IService<OrderEntity> {

    /**
     * 订单搜索（分页）
     */
    Pager<OrderVO> search(OrderSearchReq req);

    /**
     * 根据订单编号查询详情
     */
    OrderVO getOrderDetail(String orderNo);

    /**
     * 订单退款
     */
    boolean refund(String orderNo, String cancelDesc);

    /**
     * 小程序发起支付请求
     */
    PayResp requestPay(PayReq req);

    /**
     * 屏幕端(Native)发起支付请求
     */
    NativePayResp requestPayNative(String type, PayReq req);

    /**
     * 取消支付
     */
    boolean cancelPay(String innerCode, String orderNo);

    /**
     * 出货状态上报（手动触发/接口调用）
     */
    VendoutStatusResp reportVendoutStatus(String orderNo, boolean success);

    /**
     * 获取openId（模拟）
     */
    String getOpenId(String code);

    /**
     * 发送出货指令到设备
     */
    void sendVendoutCommand(OrderEntity order);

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
