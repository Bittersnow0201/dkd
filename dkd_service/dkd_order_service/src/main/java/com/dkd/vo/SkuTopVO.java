package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 商品销售排名 VO
 */
@Data
public class SkuTopVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String skuName;
    private Long count;
}
