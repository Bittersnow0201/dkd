package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 售货机类型
 */
@Data
@TableName("tb_vm_type")
public class VmTypeEntity implements Serializable {

    @TableId(value = "type_id", type = IdType.AUTO)
    private Integer typeId;

    @TableField("vm_row")
    private Integer vmRow;

    @TableField("vm_col")
    private Integer vmCol;

    private String name;

    @TableField("channel_max_capacity")
    private Integer channelMaxCapacity;

    private String model;

    private String image;
}
