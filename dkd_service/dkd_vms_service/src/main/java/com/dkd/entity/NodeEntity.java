package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dkd.entity.AbstractEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_node")
public class NodeEntity extends AbstractEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String addr;

    @TableField("business_id")
    private Integer businessId;

    @TableField("region_id")
    private Long regionId;

    @TableField("create_user_id")
    private Integer createUserId;

    @TableField("owner_id")
    private Integer ownerId;

    @TableField("owner_name")
    private String ownerName;

    @TableField("area_code")
    private Integer areaCode;

    @TableField("lat")
    private String lat;

    @TableField("lon")
    private String lon;

    @TableField(exist = false)
    private Integer vmCount;
}
