package com.dkd.http.request;

import lombok.Data;

/**
 * 新增/修改人员请求
 */
@Data
public class UserReq {
    private String userName;
    private Integer roleId;
    private String mobile;
    private String regionId;
    private String regionName;
    private Boolean status;
    private String image;
}
