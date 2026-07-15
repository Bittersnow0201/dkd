package com.dkd.vo;

import lombok.Data;

/**
 * 售货机货道详情
 */
@Data
public class ChannelVO {

    /** 货道Id */
    private String channelId;

    /** 货道编号 */
    private String channelCode;

    /** 当前容量 */
    private Integer currentCapacity;

    /** 最大容量 */
    private Integer maxCapacity;

    /** 商品Id */
    private String skuId;

    /** 商品 */
    private ChannelSkuVO sku;
}
