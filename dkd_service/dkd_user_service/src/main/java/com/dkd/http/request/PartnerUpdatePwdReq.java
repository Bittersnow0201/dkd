//update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-修改密码功能-----------
package com.dkd.http.request;

import lombok.Data;

@Data
public class PartnerUpdatePwdReq {
    /**
     * 旧密码
     */
    private String password;
    /**
     * 新密码
     */
    private String newPassword;
}
//update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-修改密码功能-----------
