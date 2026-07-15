package com.dkd.entity;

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
@TableName("tb_channel")
public class ChannelEntity extends AbstractEntity implements Serializable {
    @TableId(value = "channel_id", type = IdType.AUTO)
    private Long channelId;

    private String channelCode;

    private Long skuId;

    private Long vmId;

    private String innerCode;

    private Integer maxCapacity;

    private Integer price;

    private Integer currentCapacity;

    private LocalDateTime lastSupplyTime;
}
