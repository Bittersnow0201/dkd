package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("tb_business")
public class BusinessEntity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 商圈名称 */
    private String name;

    /** 关联点位数量（非数据库字段） */
    @TableField(exist = false)
    private Integer nodeCount;
}