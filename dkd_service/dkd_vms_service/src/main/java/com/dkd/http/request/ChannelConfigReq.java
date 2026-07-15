package com.dkd.http.request;

import lombok.Data;

import java.util.List;

/**
 * 货道配置请求
 */
@Data
public class ChannelConfigReq {

    /** 售货机编号 */
    private String innerCode;

    /** 货道配置列表 */
    private List<ChannelItem> channelList;

    @Data
    public static class ChannelItem {
        /** 货道编码(如：1-1,1-2) */
        private String channelCode;
        /** 商品Id */
        private String skuId;
    }
}
