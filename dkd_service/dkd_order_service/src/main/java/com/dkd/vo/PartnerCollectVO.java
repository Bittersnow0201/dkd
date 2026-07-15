package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 合作商分成汇总 VO
 */
@Data
public class PartnerCollectVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 日期
     */
    private String date;

    /**
     * 合作商名称
     */
    private String ownerName;

    /**
     * 分成比例(整数)
     */
    private Integer ratio;

    /**
     * 收入（分）
     */
    private Integer orderTotalMoney;

    /**
     * 笔数
     */
    private Integer orderCount;

    /**
     * 分成金额（分）
     */
    private Integer totalBill;
}
