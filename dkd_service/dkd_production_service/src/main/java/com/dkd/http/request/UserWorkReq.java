package com.dkd.http.request;

import lombok.Data;

/**
 * 用户工作量查询请求
 */
@Data
public class UserWorkReq {
    /**
     * 用户Id
     */
    private Integer userId;

    /**
     * 开始时间
     */
    private String start;

    /**
     * 结束时间
     */
    private String end;
}
