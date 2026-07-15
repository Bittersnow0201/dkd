package com.dkd.http.response;

import lombok.Data;

/**
 * 用户基本信息（兼容生产服务 Feign：id/userName/regionId）
 */
@Data
public class UserResp {
    private Integer id;
    /** YApi：获取用户基本信息 */
    private Integer userId;
    private String userName;
    private Long regionId;
    private String roleName;
    private String regionName;
    private String image;
    private String mobile;
    private Integer roleId;
    private String roleCode;
    private Boolean status;
}
