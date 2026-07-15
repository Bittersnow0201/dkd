package com.dkd.vo;

import lombok.Data;

/**
 * 货道关联商品（精简）
 */
@Data
public class ChannelSkuVO {

    /** 商品名称 */
    private String skuName;

    /** 商品图片 */
    private String skuImage;
}
