package com.dkd.vo;

import lombok.Data;

/**
 * 商圈销量前10商品（智能排货）
 */
@Data
public class BusinessTopSkuVO {

    /** 商品Id */
    private String skuId;

    /** 商品名称 */
    private String skuName;

    /** 商品图片 */
    private String image;
}
