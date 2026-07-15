package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.UserEntity;
import com.dkd.http.request.AppUpdatePwdReq;
import com.dkd.http.request.LoginReq;
import com.dkd.http.response.AppUserProfileResp;
import com.dkd.http.response.LoginResp;
import com.dkd.vo.OperatorRespVO;
import com.dkd.vo.Pager;
import com.dkd.vo.UserWorkVO;

import java.io.IOException;
import java.util.List;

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
     * 分页查询人员工作量列表
     * @param pageIndex
     * @param pageSize
     * @param userName
     * @param roleId
     * @param isRepair
     * @return
     */
    Pager<UserWorkVO> searchUserWork(Long pageIndex, Long pageSize, String userName, Integer roleId, Boolean isRepair);

    /**
     * 根据售货机获取运营人员列表
     * @param innerCode
     * @return
     */
    List<OperatorRespVO> getOperatorList(String innerCode);

    /**
     * 根据售货机获取维修人员列表
     * @param innerCode
     * @return
     */
    List<OperatorRespVO> getRepairerList(String innerCode);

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