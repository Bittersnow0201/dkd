package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 设备状态类型
 */
@Data
@TableName(value = "tb_status_type")
public class StatusTypeEntity implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /** 状态代码 */
    @TableField(value = "status_code")
    private String statusCode;

    /** 状态描述 */
    @TableField(value = "descr")
    private String descr;
}
