package com.dkd.http.request;

import lombok.Data;

/**
 * 新增售货机请求
 */
@Data
public class CreateVmReq {

    /** 售货机类型Id */
    private Integer vmType;

    /** 所属点位Id */
    private String nodeId;

    /** 创建人Id */
    private Integer createUserId;
}
