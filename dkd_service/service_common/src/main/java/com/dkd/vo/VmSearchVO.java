package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class VmSearchVO implements Serializable {
    private String innerCode;
    private String nodeName;
    private String addr;
    private String location;
    private Double distance;
    private String typeName;
}
