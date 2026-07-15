package com.dkd.http.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 屏幕端(Native)支付响应
 */
@Data
public class NativePayResp implements Serializable {

    /**
     * 二维码链接
     */
    private String code_url;

    /**
     * 订单编号
     */
    private String orderNo;
}
