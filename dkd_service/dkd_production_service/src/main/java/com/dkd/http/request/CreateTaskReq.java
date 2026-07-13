package com.dkd.http.request;

import lombok.Data;

import java.util.List;

@Data
public class CreateTaskReq {
    private Integer createType;
    private String innerCode;
    private Integer userId;
    private Integer productType;
    private String desc;
    private List<TaskDetailReq> details;
}
