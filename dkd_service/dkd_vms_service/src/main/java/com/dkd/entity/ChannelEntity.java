package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 货道
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_channel")
public class ChannelEntity extends AbstractEntity {

    @TableId(value = "channel_id", type = IdType.AUTO)
    private Long channelId;

    @TableField("channel_code")
    private String channelCode;

    @TableField("sku_id")
    private Long skuId;

    @TableField("vm_id")
    private Long vmId;

    @TableField("inner_code")
    private String innerCode;

    @TableField("max_capacity")
    private Integer maxCapacity;

    private Integer price;

    @TableField("current_capacity")
    private Integer currentCapacity;

    @TableField("last_supply_time")
    private LocalDateTime lastSupplyTime;
}
