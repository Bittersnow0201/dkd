package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工单汇总信息（人员统计头部信息）
 */
@Data
public class TaskReportInfoVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工单总数
     */
    private Integer total;

    /**
     * 完成数
     */
    private Integer completedTotal;

    /**
     * 拒绝总数
     */
    private Integer cancelTotal;

    /**
     * 进行中总数
     */
    private Integer progressTotal;

    /**
     * 工作人数
     */
    private Integer workerCount;

    /**
     * 是否是运维工单统计
     */
    private Boolean repair;

    /**
     * 统计的日期
     */
    private String date;
}
