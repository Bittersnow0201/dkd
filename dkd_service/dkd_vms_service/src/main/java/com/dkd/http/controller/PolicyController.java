package com.dkd.http.controller;

import com.dkd.entity.PolicyEntity;
import com.dkd.service.PolicyService;
import com.dkd.vo.Pager;
import com.dkd.vo.PolicyVmVO;
import com.dkd.vo.VmPolicyVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/policy")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    /** 策略列表（下拉） */
    @GetMapping
    public List<PolicyEntity> listAll() {
        return policyService.listAll();
    }

    /** 策略搜索（分页） */
    @GetMapping("/search")
    public Pager<PolicyEntity> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "policyName", required = false) String policyName) {
        return policyService.search(pageIndex, pageSize, policyName);
    }

    /** 查询售货机策略 */
    @GetMapping("/vmPolicy/{innerCode}")
    public VmPolicyVO vmPolicy(@PathVariable String innerCode) {
        return policyService.getVmPolicy(innerCode);
    }

    /** 根据策略搜索售货机 */
    @GetMapping("/vmList/{policyId}")
    public Pager<PolicyVmVO> vmList(
            @PathVariable Integer policyId,
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize) {
        return policyService.findVmPage(policyId, pageIndex, pageSize);
    }

    /** 新增策略 */
    @PostMapping
    public boolean create(@RequestBody PolicyEntity policy) {
        return policyService.create(policy.getPolicyName(), policy.getDiscount());
    }

    /** 修改策略 */
    @PutMapping("/{policyId}")
    public boolean update(@PathVariable Integer policyId, @RequestBody PolicyEntity policy) {
        return policyService.update(policyId, policy.getPolicyName(), policy.getDiscount());
    }

    /** 删除策略 */
    @DeleteMapping("/{policyId}")
    public boolean remove(@PathVariable Integer policyId) {
        return policyService.remove(policyId);
    }
}
