package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 工单状态实体类
 */
@Data
@TableName(value = "tb_task_status_type")
public class TaskStatusEntity implements Serializable {
    private static final long serialVersionUID = -3610930783436308692L;

    @TableId(value = "status_id", type = IdType.AUTO)
    private Integer statusId;

    private String statusName;

}
