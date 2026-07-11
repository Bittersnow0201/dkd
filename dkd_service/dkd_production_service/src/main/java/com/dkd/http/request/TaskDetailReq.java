package com.dkd.http.request;

import lombok.Data;

@Data
public class TaskDetailReq {
    private String channelCode;
    private Integer expectCapacity;
    private String skuId;
    private String skuName;
    private String skuImage;
}
