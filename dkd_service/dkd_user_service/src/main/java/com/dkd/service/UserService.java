package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.UserEntity;
import com.dkd.http.request.LoginReq;
import com.dkd.http.response.LoginResp;

import java.io.IOException;

public interface UserService extends IService<UserEntity> {

    /**
     * 后台登录
     *
     * @param req
     * @return
     * @throws IOException
     */
    LoginResp login(LoginReq req) throws IOException;

    /**
     * 发送短信验证码
     * @param mobile
     */
    void sendCode(String mobile);
}
