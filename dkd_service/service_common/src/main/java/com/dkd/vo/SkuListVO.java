package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class SkuListVO implements Serializable {
    private Long skuId;
    private String skuName;
    private String image;
    private Integer realPrice;
    private Boolean soldOut;
}
