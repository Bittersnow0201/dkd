package com.dkd.http.request;

import lombok.Data;

@Data
public class TaskSearchRequest {
    private Integer pageIndex;
    private Integer pageSize;
    private String innerCode;
    private Integer userId;
    private String taskCode;
    private Integer status;
    private Boolean isRepair;
    private String start;
    private String end;
}
