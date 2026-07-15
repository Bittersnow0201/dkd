package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class RankVO implements Serializable {
    /**
     * 总人数（固定10）
     */
    private Integer total;
    /**
     * 用户排名（1-10）
     */
    private Integer rank;
}
