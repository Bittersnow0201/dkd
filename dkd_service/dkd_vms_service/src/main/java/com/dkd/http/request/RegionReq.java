package com.dkd.http.request;

import lombok.Data;

/**
 * 区域管理请求参数
 */
@Data
public class RegionReq {

    /**
     * 区域名称
     */
    private String name;

    /**
     * 备注
     */
    private String remark;
}
