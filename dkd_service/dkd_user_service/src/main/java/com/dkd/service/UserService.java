package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.UserEntity;
import com.dkd.http.request.AppUpdatePwdReq;
import com.dkd.http.request.LoginReq;
import com.dkd.http.response.AppUserProfileResp;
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

    /**
     * 获取用户基本信息
     * @param userId
     * @return
     */
    AppUserProfileResp getUserProfile(Integer userId);

    /**
     * 修改密码（短信验证码校验+新密码）
     * @param req
     * @return
     */
    boolean updatePassword(AppUpdatePwdReq req);
}
