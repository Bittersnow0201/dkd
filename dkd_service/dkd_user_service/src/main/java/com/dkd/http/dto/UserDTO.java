package com.dkd.http.dto;

import cn.elegent.token.dto.ElegentUser;
import lombok.Data;

import java.util.List;

@Data
public class UserDTO extends ElegentUser {

    // 原继承自 ElegentUser 的字段，临时补上
    private String userId;
    private String mobile; //手机号
    private List<String> roles; //角色列表
}
