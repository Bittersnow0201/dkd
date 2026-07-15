package com.dkd.http.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 商品 Excel 导入行（与模板列一致）
 */
@Data
public class SkuImportRow {

    @ExcelProperty("商品名称")
    private String skuName;

    /** 类别：支持类型Id或类型名称 */
    @ExcelProperty("类别")
    private String classValue;

    @ExcelProperty("图片url")
    private String skuImage;

    /** 价格，单位：分 */
    @ExcelProperty("价格")
    private String price;

    @ExcelProperty("净含量")
    private String unit;

    @ExcelProperty("品牌")
    private String brandName;
}
