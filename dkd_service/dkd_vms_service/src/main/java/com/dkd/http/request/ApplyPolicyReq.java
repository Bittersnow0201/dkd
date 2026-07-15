package com.dkd.http.request;

import lombok.Data;

import java.util.List;

/**
 * 应用策略请求
 */
@Data
public class ApplyPolicyReq {

    /** 售货机编号列表 */
    private List<String> innerCodeList;

    /** 策略Id */
    private Integer policyId;
}
