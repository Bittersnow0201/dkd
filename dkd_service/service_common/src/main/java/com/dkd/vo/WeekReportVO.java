package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class WeekReportVO implements Serializable {
    private String currentAmount;
    private String percent;
}
