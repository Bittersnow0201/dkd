package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("tb_vm_type")
public class VmTypeEntity implements Serializable {
    @TableId(value = "type_id", type = IdType.AUTO)
    private Integer typeId;

    private Integer vmRow;

    private Integer vmCol;

    private String name;

    private Integer channelMaxCapacity;

    private String model;

    private String image;
}
