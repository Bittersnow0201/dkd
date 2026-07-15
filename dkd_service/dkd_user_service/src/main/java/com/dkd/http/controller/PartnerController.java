//update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-合作商信息管理功能-----------
package com.dkd.http.controller;

import com.dkd.entity.PartnerEntity;
import com.dkd.http.request.PartnerUpdatePwdReq;
import com.dkd.service.PartnerService;
import com.dkd.vo.Pager;
import com.dkd.vo.PartnerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 合作商控制器
 */
@RestController
@RequestMapping("/partner")
@RequiredArgsConstructor
@Slf4j
public class PartnerController {
    private final PartnerService partnerService;

    /**
     * 分页搜索合作商
     * @param pageIndex 当前页码
     * @param pageSize 每页数量
     * @param name 合作商名称（可选）
     * @return
     */
    @GetMapping("/search")
    public Pager<PartnerVO> search(@RequestParam(defaultValue = "1") long pageIndex,
                                    @RequestParam(defaultValue = "10") long pageSize,
                                    @RequestParam(required = false) String name) {
        return partnerService.search(pageIndex, pageSize, name);
    }

    /**
     * 新增合作商
     * @param partner 合作商信息
     * @return
     */
    @PostMapping
    public Boolean create(@RequestBody PartnerEntity partner) {
        return partnerService.create(partner);
    }

    /**
     * 修改密码
     * @param id 合作商ID
     * @param req 旧密码+新密码
     * @return
     */
    @PutMapping("/updatePwd/{id}")
    public Boolean updatePwd(@PathVariable Integer id, @RequestBody PartnerUpdatePwdReq req) {
        return partnerService.updatePwd(id, req);
    }

    /**
     * 根据Id获取合作商详情
     * @param id 合作商ID
     * @return
     */
    @GetMapping("/{id}")
    public PartnerVO getById(@PathVariable Integer id) {
        return partnerService.getPartnerById(id);
    }

    /**
     * 更新合作商信息
     * @param id 合作商ID
     * @param partner 合作商信息
     * @return
     */
    @PutMapping("/{id}")
    public Boolean updatePartnerInfo(@PathVariable Integer id, @RequestBody PartnerEntity partner) {
        return partnerService.updatePartnerInfo(id, partner);
    }

    /**
     * 删除合作商
     * @param id 合作商ID
     * @return
     */
    @DeleteMapping("/{id}")
    public Boolean delete(@PathVariable Integer id) {
        return partnerService.deleteById(id);
    }

    /**
     * 重置合作商密码
     * @param id 合作商ID
     * @return
     */
    @PutMapping("/resetPwd/{id}")
    public Boolean resetPwd(@PathVariable Integer id) {
        return partnerService.resetPwd(id);
    }

    /**
     * 获取合作商总数
     */
    @GetMapping("/count")
    public Map<String, Long> count() {
        long total = partnerService.count();
        return java.util.Collections.singletonMap("count", total);
    }
}
//update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-合作商信息管理功能-----------
