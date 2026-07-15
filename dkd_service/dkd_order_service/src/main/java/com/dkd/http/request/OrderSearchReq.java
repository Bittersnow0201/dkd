package com.dkd.http.request;

import lombok.Data;

/**
 * 订单搜索请求参数
 */
@Data
public class OrderSearchReq {

    private Long pageIndex;

    private Long pageSize;

    private String orderNo;

    private String startDate;

    private String endDate;

    private String openId;

}
