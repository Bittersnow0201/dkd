package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 策略表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_policy")
public class PolicyEntity extends AbstractEntity {

    @TableId(value = "policy_id", type = IdType.AUTO)
    private Integer policyId;

    /** 策略名称 */
    @TableField("policy_name")
    private String policyName;

    /** 折扣，如：80代表8折 */
    private Integer discount;
}
