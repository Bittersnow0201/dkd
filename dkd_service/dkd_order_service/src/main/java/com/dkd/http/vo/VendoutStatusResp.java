package com.dkd.http.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 出货状态上报响应
 */
@Data
public class VendoutStatusResp implements Serializable {

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 订单状态: 2-出货成功, 3-出货失败
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String msg;
}
