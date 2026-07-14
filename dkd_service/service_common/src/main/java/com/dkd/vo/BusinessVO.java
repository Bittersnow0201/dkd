package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 商圈类型返回对象
 */
@Data
public class BusinessVO implements Serializable {
    private static final long serialVersionUID = -7031695515450517989L;

    /**
     * 商圈ID
     */
    private Integer id;

    /**
     * 商圈名称
     */
    private String name;
}
