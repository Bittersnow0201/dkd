package com.dkd.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class PayUrlVO implements Serializable {
    private String codeUrl;
}
