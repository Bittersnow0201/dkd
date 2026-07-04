package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.PartnerEntity;
import com.dkd.http.request.LoginReq;
import com.dkd.http.response.LoginResp;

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

}
