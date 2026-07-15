package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 图表数据行 VO（MyBatis 映射用，每行一个数据点）
 */
@Data
public class ChartVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String xAxis;
    private Long series;
}
