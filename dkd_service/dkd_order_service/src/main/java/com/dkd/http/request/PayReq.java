package com.dkd.http.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 支付请求对象
 */
@Data
public class PayReq implements Serializable {

    /**
     * 售货机编号
     */
    private String innerCode;

    /**
     * 微信jscode
     */
    private String jscode;

    /**
     * 微信openId
     */
    private String openId;

    /**
     * 商品ID
     */
    private String skuId;
}
