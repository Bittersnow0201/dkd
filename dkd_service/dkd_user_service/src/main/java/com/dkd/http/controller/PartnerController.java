//update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-合作商信息管理功能-----------
package com.dkd.http.controller;

import com.dkd.entity.PartnerEntity;
import com.dkd.http.request.PartnerUpdatePwdReq;
import com.dkd.service.PartnerService;
import com.dkd.vo.PartnerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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
    @PutMapping("/partnerInfo/{id}")
    public Boolean updatePartnerInfo(@PathVariable Integer id, @RequestBody PartnerEntity partner) {
        return partnerService.updatePartnerInfo(id, partner);
    }

    /**
     * 重置合作商密码
     * @param id 合作商ID
     * @return
     */
    @GetMapping("/resetPwd/{id}")
    public Boolean resetPwd(@PathVariable Integer id) {
        return partnerService.resetPwd(id);
    }
}
//update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-合作商信息管理功能-----------
