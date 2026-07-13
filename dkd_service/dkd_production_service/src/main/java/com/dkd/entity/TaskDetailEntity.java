package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 工单补货明细实体类
 * 仅补货工单使用，记录每个货道的补货商品信息（商品、数量、图片等）
 */
@Data
@TableName(value = "tb_task_details")
public class TaskDetailEntity implements Serializable {
    private static final long serialVersionUID = -8862750103462987693L;

    @TableId(value = "details_id", type = IdType.AUTO)
    private Long detailsId;

    private Long taskId;

    private String channelCode;

    private Integer expectCapacity;

    private Long skuId;

    private String skuName;

    private String skuImage;
}
