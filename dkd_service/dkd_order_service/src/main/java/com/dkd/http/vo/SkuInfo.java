package com.dkd.http.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * SKU简要信息（用于订单创建时参考，避免跨模块依赖）
 */
@Data
public class SkuInfo implements Serializable {

    private Long skuId;
    private String skuName;
    private Integer price;
    private Integer classId;
    private String unit;
    private String image;
}
