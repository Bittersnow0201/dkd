package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 售货机
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_vending_machine")
public class VendingMachineEntity extends AbstractEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("vm_type")
    private Integer vmType;

    @TableField("inner_code")
    private String innerCode;

    @TableField("node_id")
    private Long nodeId;

    /** 0:未投放;1-运营;3-撤机 */
    @TableField("vm_status")
    private Integer vmStatus;

    @TableField("last_supply_time")
    private LocalDateTime lastSupplyTime;

    @TableField("city_code")
    private String cityCode;

    @TableField("area_id")
    private Integer areaId;

    @TableField("create_user_id")
    private Long createUserId;

    @TableField("create_user_name")
    private String createUserName;

    @TableField("client_id")
    private String clientId;

    private Double longitudes;

    private Double latitude;

    @TableField("owner_id")
    private Integer ownerId;

    @TableField("owner_name")
    private String ownerName;

    @TableField("business_id")
    private Integer businessId;

    @TableField("region_id")
    private Long regionId;
}
