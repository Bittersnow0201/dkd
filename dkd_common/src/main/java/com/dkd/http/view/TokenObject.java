package com.dkd.http.view;

import lombok.Data;

import java.util.List;

/**
 * JWT令牌包装对象
 */
@Data
public class TokenObject{
    /**
     * 手机号
     */
    private String mobile;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 登录类型 0：后台；1：运营运维端；2：合作商后台
     */
    private Integer loginType;

    /**
     * 角色列表
     * 一个用户可能有多个角色，但是目前系统中只有一个角色，为了考虑拓展性，这里用数组存储
     */
    private List<String> roleNames;

}
