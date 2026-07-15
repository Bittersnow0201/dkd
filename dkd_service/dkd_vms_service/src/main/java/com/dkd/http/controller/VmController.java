package com.dkd.http.controller;

import com.dkd.http.request.ApplyPolicyReq;
import com.dkd.http.request.CreateVmReq;
import com.dkd.service.PolicyService;
import com.dkd.service.VendingMachineService;
import com.dkd.vo.Pager;
import com.dkd.vo.VmListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vm")
@RequiredArgsConstructor
public class VmController {

    private final PolicyService policyService;
    private final VendingMachineService vendingMachineService;

    /** 搜索售货机（列表） */
    @GetMapping("/search")
    public Pager<VmListVO> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "innerCode", required = false) String innerCode) {
        return vendingMachineService.search(pageIndex, pageSize, status, innerCode);
    }

    /** 新增售货机 */
    @PostMapping
    public boolean create(@RequestBody CreateVmReq req) {
        return vendingMachineService.create(req);
    }

    /** 修改售货机点位 */
    @PutMapping("/{id}/{nodeId}")
    public boolean updateNode(@PathVariable Long id, @PathVariable Long nodeId) {
        return vendingMachineService.updateNode(id, nodeId);
    }

    /** 应用策略 */
    @PutMapping("/applyPolicy")
    public boolean applyPolicy(@RequestBody ApplyPolicyReq req) {
        return policyService.applyVmPolicy(req.getInnerCodeList(), req.getPolicyId());
    }

    /** 取消策略 */
    @PutMapping("/cancelPolicy/{innerCode}/{policyId}")
    public boolean cancelPolicy(@PathVariable String innerCode, @PathVariable Integer policyId) {
        return policyService.cancelVmPolicy(innerCode, policyId);
    }
}
