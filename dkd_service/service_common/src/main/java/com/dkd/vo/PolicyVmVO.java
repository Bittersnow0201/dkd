package com.dkd.vo;

import lombok.Data;

/**
 * 策略关联的售货机
 */
@Data
public class PolicyVmVO {

    /** 售货机编号 */
    private String innerCode;

    /** 点位名称 */
    private String nodeName;
}
