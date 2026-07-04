package com.dkd.http.dto;

import cn.elegent.token.dto.ElegentUser;
import lombok.Data;

import java.util.List;

@Data
public class UserDTO extends ElegentUser {

    private String mobile; //手机号
    private List<String> roles; //角色列表
}
