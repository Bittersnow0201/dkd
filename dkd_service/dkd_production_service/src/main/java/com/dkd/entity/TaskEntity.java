package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单主表实体类
 * 记录所有类型工单（投放/补货/维修/撤机）的通用信息，包括设备、负责人、状态、区域等
 */
@Data
@TableName(value = "tb_task")
public class TaskEntity extends AbstractEntity implements Serializable {
    private static final long serialVersionUID = 4946873148086189436L;

    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;

    private String taskCode;

    private Integer taskStatus;

    private Integer createType;

    private String innerCode;

    private Integer userId;

    private String userName;

    private Long regionId;

    @TableField(value = "`desc`")
    private String desc;

    private Integer productTypeId;

    private LocalDateTime expect;

    private Integer assignorId;

    private String addr;
}
