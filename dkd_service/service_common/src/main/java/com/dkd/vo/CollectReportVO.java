package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工单状态统计
 */
@Data
public class CollectReportVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 完成数
     */
    private Integer finishCount;

    /**
     * 进行中总数
     */
    private Integer progressCount;

    /**
     * 取消的工单数
     */
    private Integer cancelCount;

    /**
     * 发生日期
     */
    private String collectDate;
}
