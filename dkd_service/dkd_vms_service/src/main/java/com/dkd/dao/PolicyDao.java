package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.PolicyEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface PolicyDao extends BaseMapper<PolicyEntity> {

    @Select("SELECT COUNT(*) FROM tb_vm_policy WHERE policy_id = #{policyId}")
    Integer countVmByPolicyId(@Param("policyId") Integer policyId);

    @Update("UPDATE tb_vm_policy SET policy_name = #{policyName}, discount = #{discount}, update_time = NOW() WHERE policy_id = #{policyId}")
    int syncVmPolicy(@Param("policyId") Integer policyId,
                     @Param("policyName") String policyName,
                     @Param("discount") Integer discount);
}
