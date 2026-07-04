package com.dkd.contract;

import lombok.Data;

/**
 * 订单延迟检查协议类
 */
@Data
public class OrderCheck extends BaseContract {
    private String orderNo;
}