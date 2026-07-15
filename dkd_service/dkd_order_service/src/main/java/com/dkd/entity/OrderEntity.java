package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_order")
public class OrderEntity extends AbstractEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String orderNo;

    private String thirdNo;

    private String innerCode;

    private Long skuId;

    private String skuName;

    private Integer classId;

    private Integer status;

    private Integer amount;

    private Integer price;

    private String payType;

    private Integer payStatus;

    private Integer bill;

    private String addr;

    private Long regionId;

    private String regionName;

    private Integer businessId;

    private String businessName;

    private Integer ownerId;

    private String openId;

    private Long nodeId;

    private String nodeName;

    private String cancelDesc;

}

