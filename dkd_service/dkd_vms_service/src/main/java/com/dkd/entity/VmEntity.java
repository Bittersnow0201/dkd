package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_vending_machine")
public class VmEntity extends AbstractEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer vmType;

    private String innerCode;

    private Long nodeId;

    private Integer vmStatus;

    private LocalDateTime lastSupplyTime;

    private String cityCode;

    private Integer areaId;

    private Long createUserId;

    private String createUserName;

    private Integer businessId;

    private Long regionId;

    private Integer ownerId;

    private String ownerName;

    private String clientId;

    private Double longitudes;

    private Double latitude;
}
