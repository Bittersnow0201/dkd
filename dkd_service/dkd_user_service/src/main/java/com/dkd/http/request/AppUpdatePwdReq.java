package com.dkd.http.request;

import lombok.Data;

/**
 * App端修改密码请求
 */
@Data
public class AppUpdatePwdReq {
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 短信验证码
     */
    private String code;
    /**
     * 新密码
     */
    private String newPassword;
}
