package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 工单类型字典实体类
 * 定义工单的四种类型：投放工单(1)、补货工单(2)、维修工单(3)、撤机工单(4)
 * 并区分所属大类：运维工单(1) / 运营工单(2)
 */
@Data
@TableName(value = "tb_task_type")
public class TaskTypeEntity implements Serializable {
    private static final long serialVersionUID = -3610930783436308692L;

    @TableId(value = "type_id", type = IdType.INPUT)
    private Integer typeId;

    private String typeName;

    private Integer type;
}
