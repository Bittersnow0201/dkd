package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 自动补货任务配置实体类
 */
@Data
@TableName(value = "tb_job")
public class JobEntity implements Serializable {
    private static final long serialVersionUID = -7927524435834630113L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer alertValue;
}
