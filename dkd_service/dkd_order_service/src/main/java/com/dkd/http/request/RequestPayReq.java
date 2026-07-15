package com.dkd.http.request;

import lombok.Data;

@Data
public class RequestPayReq {
    private String innerCode;
    private String openId;
    private Long skuId;
}
