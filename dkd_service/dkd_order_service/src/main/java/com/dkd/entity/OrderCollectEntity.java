package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_order_collect")
public class OrderCollectEntity extends AbstractEntity implements Serializable {
    @TableId(type = IdType.INPUT)
    private Long id;
    private int ownerId;
    private String ownerName;
    private long orderTotalMoney;
    private LocalDateTime date;
    private int totalBill;
    private int nodeAmount;
    private Long nodeId;
    private String nodeName;
    private int orderCount;
    private int ratio;

    @TableField(exist = false)
    private LocalDateTime createTime;
    @TableField(exist = false)
    private LocalDateTime updateTime;

}
