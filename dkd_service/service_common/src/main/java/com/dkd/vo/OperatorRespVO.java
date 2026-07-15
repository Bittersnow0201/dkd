package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 运营/维修人员响应
 */
@Data
public class OperatorRespVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户Id
     */
    private Integer userId;

    /**
     * 用户名
     */
    private String userName;
}
