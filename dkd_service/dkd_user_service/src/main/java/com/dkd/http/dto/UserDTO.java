package com.dkd.http.dto;

// TODO 后续恢复: import cn.elegent.token.dto.ElegentUser;
import lombok.Data;

import java.util.List;

@Data
public class UserDTO {  // TODO 后续恢复: extends ElegentUser

    // 原本继承自 ElegentUser 的字段，临时补上
    private String userId;
    private String mobile; //手机号
    private List<String> roles; //角色列表
}
