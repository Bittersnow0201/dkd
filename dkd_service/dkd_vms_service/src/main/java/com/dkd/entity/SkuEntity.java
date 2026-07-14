package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tb_sku")
public class SkuEntity extends AbstractEntity implements Serializable {

    @TableId(value = "sku_id", type = IdType.ASSIGN_ID)
    private Long skuId;

    @TableField(value = "sku_name")
    private String skuName;

    @TableField(value = "sku_image")
    private String skuImage;

    @TableField(value = "price")
    private Integer price;

    @TableField(value = "class_id")
    private Integer classId;

    @TableField(value = "is_discount")
    private Boolean discount;

    @TableField(value = "unit")
    private String unit;

    @TableField(value = "brand_name")
    private String brandName;

    @TableField(exist = false)
    private SkuClassEntity skuClass;
}
