package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 点位管理返回对象（含区域、商圈嵌套信息）
 */
@Data
public class NodeVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 点位ID */
    private Long id;

    /** 点位名称 */
    private String name;

    /** 详细地址 */
    private String addr;

    /** 商圈ID */
    private Integer businessId;

    /** 区域ID */
    private Long regionId;

    /** 创建人ID */
    private Integer createUserId;

    /** 业主ID */
    private Integer ownerId;

    /** 业主名称 */
    private String ownerName;

    /** 地区编码 */
    private Integer areaCode;

    /** 售货机数量 */
    private Integer vmCount;

    /** 区域信息 */
    private RegionVO region;

    /** 商圈信息 */
    private BusinessVO businessType;
}
