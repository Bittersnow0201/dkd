package com.dkd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 机器和策略关联表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_vm_policy")
public class VmPolicyEntity extends AbstractEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("vm_id")
    private Long vmId;

    @TableField("inner_code")
    private String innerCode;

    @TableField("policy_id")
    private Integer policyId;

    @TableField("policy_name")
    private String policyName;

    private Integer discount;
}
