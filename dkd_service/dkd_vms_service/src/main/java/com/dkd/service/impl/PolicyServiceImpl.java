package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.PolicyDao;
import com.dkd.dao.VendingMachineDao;
import com.dkd.dao.VmPolicyDao;
import com.dkd.entity.PolicyEntity;
import com.dkd.entity.VendingMachineEntity;
import com.dkd.entity.VmPolicyEntity;
import com.dkd.exception.LogicException;
import com.dkd.service.PolicyService;
import com.dkd.vo.Pager;
import com.dkd.vo.PolicyVmVO;
import com.dkd.vo.VmPolicyVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyServiceImpl
        extends ServiceImpl<PolicyDao, PolicyEntity>
        implements PolicyService {

    private final VmPolicyDao vmPolicyDao;
    private final VendingMachineDao vendingMachineDao;

    @Override
    public Pager<PolicyEntity> search(long pageIndex, long pageSize, String policyName) {
        Page<PolicyEntity> page = new Page<>(pageIndex, pageSize);
        this.page(page, Wrappers.<PolicyEntity>lambdaQuery()
                .like(!Strings.isNullOrEmpty(policyName), PolicyEntity::getPolicyName, policyName)
                .orderByDesc(PolicyEntity::getPolicyId));
        return Pager.build(page);
    }

    @Override
    public List<PolicyEntity> listAll() {
        return this.list(Wrappers.<PolicyEntity>lambdaQuery()
                .orderByDesc(PolicyEntity::getPolicyId));
    }

    @Override
    public boolean create(String policyName, Integer discount) {
        checkName(policyName);
        checkDiscount(discount);
        checkNameUnique(policyName, null);
        PolicyEntity entity = new PolicyEntity();
        entity.setPolicyName(policyName);
        entity.setDiscount(discount);
        return this.save(entity);
    }

    @Override
    public boolean update(Integer policyId, String policyName, Integer discount) {
        PolicyEntity entity = getPolicy(policyId);
        checkName(policyName);
        checkDiscount(discount);
        checkNameUnique(policyName, policyId);
        entity.setPolicyName(policyName);
        entity.setDiscount(discount);
        boolean updated = this.updateById(entity);
        if (updated) {
            this.baseMapper.syncVmPolicy(policyId, policyName, discount);
        }
        return updated;
    }

    @Override
    public boolean remove(Integer policyId) {
        getPolicy(policyId);
        Integer vmCount = this.baseMapper.countVmByPolicyId(policyId);
        if (vmCount != null && vmCount > 0) {
            throw new LogicException("该策略已应用到售货机，无法删除");
        }
        return this.removeById(policyId);
    }

    @Override
    public VmPolicyVO getVmPolicy(String innerCode) {
        if (Strings.isNullOrEmpty(innerCode)) {
            throw new LogicException("售货机编号不能为空");
        }
        return vmPolicyDao.selectVmPolicyByInnerCode(innerCode);
    }

    @Override
    public Pager<PolicyVmVO> findVmPage(Integer policyId, long pageIndex, long pageSize) {
        getPolicy(policyId);
        Page<PolicyVmVO> page = new Page<>(pageIndex, pageSize);
        vmPolicyDao.selectVmPageByPolicyId(page, policyId);
        return Pager.build(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyVmPolicy(List<String> innerCodeList, Integer policyId) {
        if (CollectionUtils.isEmpty(innerCodeList)) {
            throw new LogicException("售货机编号列表不能为空");
        }
        PolicyEntity policy = getPolicy(policyId);
        for (String innerCode : innerCodeList) {
            if (Strings.isNullOrEmpty(innerCode)) {
                continue;
            }
            VendingMachineEntity vm = vendingMachineDao.selectOne(Wrappers.<VendingMachineEntity>lambdaQuery()
                    .eq(VendingMachineEntity::getInnerCode, innerCode)
                    .last("LIMIT 1"));
            if (vm == null) {
                throw new LogicException("售货机不存在: " + innerCode);
            }
            // 一台售货机只保留一条策略，先清后建
            vmPolicyDao.delete(Wrappers.<VmPolicyEntity>lambdaQuery()
                    .eq(VmPolicyEntity::getInnerCode, innerCode));
            VmPolicyEntity entity = new VmPolicyEntity();
            entity.setVmId(vm.getId());
            entity.setInnerCode(innerCode);
            entity.setPolicyId(policy.getPolicyId());
            entity.setPolicyName(policy.getPolicyName());
            entity.setDiscount(policy.getDiscount());
            vmPolicyDao.insert(entity);
        }
        return true;
    }

    @Override
    public boolean cancelVmPolicy(String innerCode, Integer policyId) {
        if (Strings.isNullOrEmpty(innerCode)) {
            throw new LogicException("售货机编号不能为空");
        }
        getPolicy(policyId);
        long removed = vmPolicyDao.delete(Wrappers.<VmPolicyEntity>lambdaQuery()
                .eq(VmPolicyEntity::getInnerCode, innerCode)
                .eq(VmPolicyEntity::getPolicyId, policyId));
        if (removed <= 0) {
            throw new LogicException("该售货机未应用此策略");
        }
        return true;
    }

    private PolicyEntity getPolicy(Integer policyId) {
        if (policyId == null) {
            throw new LogicException("策略Id不能为空");
        }
        PolicyEntity entity = this.getById(policyId);
        if (entity == null) {
            throw new LogicException("策略不存在");
        }
        return entity;
    }

    private void checkName(String policyName) {
        if (Strings.isNullOrEmpty(policyName)) {
            throw new LogicException("策略名称不能为空");
        }
    }

    private void checkDiscount(Integer discount) {
        if (discount == null) {
            throw new LogicException("折扣比例不能为空");
        }
        if (discount < 1 || discount > 100) {
            throw new LogicException("折扣比例须在1-100之间");
        }
    }

    private void checkNameUnique(String policyName, Integer excludePolicyId) {
        long count = this.count(Wrappers.<PolicyEntity>lambdaQuery()
                .eq(PolicyEntity::getPolicyName, policyName)
                .ne(excludePolicyId != null, PolicyEntity::getPolicyId, excludePolicyId));
        if (count > 0) {
            throw new LogicException("策略名称已存在");
        }
    }
}
