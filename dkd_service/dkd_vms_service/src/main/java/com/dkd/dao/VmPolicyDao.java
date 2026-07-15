package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dkd.entity.VmPolicyEntity;
import com.dkd.vo.PolicyVmVO;
import com.dkd.vo.VmPolicyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface VmPolicyDao extends BaseMapper<VmPolicyEntity> {

    @Select("SELECT CAST(IFNULL(vm.id, vp.vm_id) AS CHAR) AS vmId, " +
            "vp.policy_id AS policyId, " +
            "vp.policy_name AS policyName, " +
            "vp.discount AS discount " +
            "FROM tb_vm_policy vp " +
            "LEFT JOIN tb_vending_machine vm ON vp.inner_code = vm.inner_code " +
            "WHERE vp.inner_code = #{innerCode} " +
            "LIMIT 1")
    VmPolicyVO selectVmPolicyByInnerCode(@Param("innerCode") String innerCode);

    @Select("SELECT vp.inner_code AS innerCode, n.name AS nodeName " +
            "FROM tb_vm_policy vp " +
            "LEFT JOIN tb_vending_machine vm ON vp.inner_code = vm.inner_code " +
            "LEFT JOIN tb_node n ON vm.node_id = n.id " +
            "WHERE vp.policy_id = #{policyId}")
    IPage<PolicyVmVO> selectVmPageByPolicyId(Page<PolicyVmVO> page, @Param("policyId") Integer policyId);
}
