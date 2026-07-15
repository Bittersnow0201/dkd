package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 售货机设备
 */
@Data
@TableName(value = "tb_vending_machine")
public class VendingMachineEntity implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "vm_type")
    private Integer vmType;

    @TableField(value = "inner_code")
    private String innerCode;

    @TableField(value = "node_id")
    private Long nodeId;

    /** 0:未投放;1-运营;3-撤机 */
    @TableField(value = "vm_status")
    private Integer vmStatus;

    @TableField(value = "last_supply_time")
    private LocalDateTime lastSupplyTime;

    @TableField(value = "city_code")
    private String cityCode;

    @TableField(value = "area_id")
    private Integer areaId;

    @TableField(value = "create_user_id")
    private Long createUserId;

    @TableField(value = "create_user_name")
    private String createUserName;

    @TableField(value = "client_id")
    private String clientId;

    @TableField(value = "longitudes")
    private Double longitudes;

    @TableField(value = "latitude")
    private Double latitude;

    @TableField(value = "owner_id")
    private Integer ownerId;

    @TableField(value = "owner_name")
    private String ownerName;

    @TableField(value = "business_id")
    private Integer businessId;

    @TableField(value = "region_id")
    private Long regionId;

    @TableField(exist = false)
    private VmTypeEntity type;

    @TableField(exist = false)
    private NodeEntity node;

    @TableField(exist = false)
    private RegionEntity region;

    /** 是否故障 */
    @TableField(exist = false)
    private Boolean fault;

    /** 运行状态：10001在线/10002货道/10003传动轴，true正常 false异常 */
    @TableField(exist = false)
    private Map<String, Boolean> status;
}
