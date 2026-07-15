package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 合作商点位汇总 VO
 */
@Data
public class NodeCollectVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private Integer value;
}
