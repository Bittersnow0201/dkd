package com.dkd.http.response;

import lombok.Data;

@Data
public class LoginResp{
    private Integer userId;
    private String userName;
    private String roleCode;

    private boolean success;
    private String regionId;
    private String msg;
    /**
     * 是否是运维人员
     */
    private boolean isRepair;
    //=================新增刷新Token==============

    private String token; //jwt令牌
    private String tokenLifeTime;//访问token有效期

    private String refreshToken;//刷新Token
    private String refreshLifeTime;//刷新token有效期

}
