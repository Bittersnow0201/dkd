package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.UserEntity;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.UserReq;
import com.dkd.http.response.LoginResp;
import com.dkd.http.response.UserResp;
import com.dkd.vo.Pager;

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

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------
    /**
     * 人员搜索(列表页)
     */
    Pager<UserEntity> findPage(long pageIndex, long pageSize, String userName, Integer roleId, Boolean isRepair);

    /**
     * 获取用户基本信息
     */
    UserResp getUserInfo(Integer id);

    /**
     * 新增人员
     */
    boolean addUser(UserReq req);

    /**
     * 修改人员
     */
    boolean updateUser(Integer id, UserReq req);
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------
}
