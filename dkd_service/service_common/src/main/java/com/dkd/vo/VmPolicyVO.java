package com.dkd.vo;

import lombok.Data;

/**
 * 售货机策略
 */
@Data
public class VmPolicyVO {

    /** 售货机Id */
    private String vmId;

    /** 策略Id */
    private Integer policyId;

    /** 策略名 */
    private String policyName;

    /** 折扣数据 */
    private Integer discount;
}
