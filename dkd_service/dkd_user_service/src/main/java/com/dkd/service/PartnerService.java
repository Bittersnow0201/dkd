package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.PartnerEntity;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.PartnerUpdatePwdReq;
import com.dkd.http.response.LoginResp;
import com.dkd.vo.Pager;
import com.dkd.vo.PartnerVO;

import java.io.IOException;

/**
 * 合作商接口
 */
public interface PartnerService extends IService<PartnerEntity> {
    /**
     * 登录
     * @param req
     * @return
     * @throws IOException
     */
    LoginResp login(LoginReq req) throws IOException;

    //update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-修改密码+信息管理功能-----------
    /**
     * 分页搜索合作商
     * @param pageIndex 当前页码
     * @param pageSize 每页数量
     * @param name 合作商名称（可选）
     * @return
     */
    Pager<PartnerVO> search(long pageIndex, long pageSize, String name);

    /**
     * 修改密码
     * @param id 合作商ID
     * @param req 旧密码+新密码
     * @return
     */
    Boolean updatePwd(Integer id, PartnerUpdatePwdReq req);

    /**
     * 根据ID获取合作商详情
     * @param id 合作商ID
     * @return
     */
    PartnerVO getPartnerById(Integer id);

    /**
     * 更新合作商信息
     * @param id 合作商ID
     * @param partner 合作商信息
     * @return
     */
    Boolean updatePartnerInfo(Integer id, PartnerEntity partner);

    /**
     * 新增合作商
     * @param partner 合作商信息
     * @return
     */
    Boolean create(PartnerEntity partner);

    /**
     * 删除合作商
     * @param id 合作商ID
     * @return
     */
    Boolean deleteById(Integer id);

    /**
     * 重置合作商密码
     * @param id 合作商ID
     * @return
     */
    Boolean resetPwd(Integer id);
    //update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-修改密码+信息管理功能-----------
}
