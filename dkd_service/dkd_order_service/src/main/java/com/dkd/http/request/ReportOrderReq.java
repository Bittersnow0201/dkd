package com.dkd.http.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 本周/月总收入情况请求参数
 */
@Data
public class ReportOrderReq {

    private String partnerId;

    private LocalDateTime start;

    private LocalDateTime end;



}
