package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 报表汇总 VO（订单数、收入、分成）
 */
@Data
public class ReportSummaryVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单总数
     */
    private Long orderCount;

    /**
     * 收入（分）
     */
    private Long orderAmount;

    /**
     * 分成金额（分）
     */
    private Long totalBill;
}
