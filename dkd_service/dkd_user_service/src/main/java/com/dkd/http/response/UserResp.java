package com.dkd.http.response;

import lombok.Data;

@Data
public class UserResp {
    private Integer id;
    private String userName;
    private Long regionId;
}
