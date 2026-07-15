package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.PolicyEntity;
import com.dkd.vo.Pager;
import com.dkd.vo.PolicyVmVO;
import com.dkd.vo.VmPolicyVO;

import java.util.List;

public interface PolicyService extends IService<PolicyEntity> {

    /**
     * 分页搜索策略
     */
    Pager<PolicyEntity> search(long pageIndex, long pageSize, String policyName);

    /**
     * 新增策略
     */
    boolean create(String policyName, Integer discount);

    /**
     * 修改策略
     */
    boolean update(Integer policyId, String policyName, Integer discount);

    /**
     * 删除策略
     */
    boolean remove(Integer policyId);

    /**
     * 策略列表（下拉）
     */
    List<PolicyEntity> listAll();

    /**
     * 查询售货机策略
     */
    VmPolicyVO getVmPolicy(String innerCode);

    /**
     * 根据策略分页查询售货机
     */
    Pager<PolicyVmVO> findVmPage(Integer policyId, long pageIndex, long pageSize);

    /**
     * 应用策略到售货机
     */
    boolean applyVmPolicy(List<String> innerCodeList, Integer policyId);

    /**
     * 取消售货机策略
     */
    boolean cancelVmPolicy(String innerCode, Integer policyId);
}
