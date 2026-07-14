package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 区域管理实体
 */
@Data
@TableName(value = "tb_region")
public class RegionEntity extends AbstractEntity implements Serializable {
    private static final long serialVersionUID = 5882842076360231725L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 区域名称
     */
    private String name;

    /**
     * 点位数量
     */
    private Integer nodeCount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 逻辑删除标识（0-未删除，1-已删除）
     */
    @TableLogic
    private Integer isDeleted;
}
