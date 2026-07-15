package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 人员排名 Top10
 */
@Data
public class UserWorkTop10VO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 完成工单数
     */
    private Integer workCount;
}
