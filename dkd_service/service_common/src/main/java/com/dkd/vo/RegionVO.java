package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 区域管理返回对象
 */
@Data
public class RegionVO implements Serializable {
    private static final long serialVersionUID = -4045425158386553287L;

    /**
     * 区域ID
     */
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
}
