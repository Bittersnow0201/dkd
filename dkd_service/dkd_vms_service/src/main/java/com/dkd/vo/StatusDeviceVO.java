package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 故障设备状态 VO
 */
@Data
public class StatusDeviceVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String innerCode;
    private String address;
    private String time;
}
