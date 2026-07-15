package com.dkd.http.response;

import lombok.Data;

/**
 * App端用户基本信息响应
 */
@Data
public class AppUserProfileResp {
    /**
     * 用户ID
     */
    private Integer id;
    /**
     * 用户名称
     */
    private String userName;
    /**
     * 登录名
     */
    private String loginName;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 角色编号
     */
    private String roleCode;
    /**
     * 所属区域Id
     */
    private Long regionId;
    /**
     * 所属区域名称
     */
    private String regionName;
    /**
     * 头像地址
     */
    private String image;
    /**
     * 是否启用
     */
    private Boolean status;
}
