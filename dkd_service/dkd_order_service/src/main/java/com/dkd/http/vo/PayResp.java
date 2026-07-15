package com.dkd.http.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 小程序支付响应
 */
@Data
public class PayResp implements Serializable {

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 支付参数（用于wx.requestPayment）
     */
    private Map<String, String> expand;
}
