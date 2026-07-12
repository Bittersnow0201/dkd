package com.dkd.service.impl;


// TODO 后续恢复: import cn.elegent.token.dto.ElegentUser;
// TODO 后续恢复: import cn.elegent.token.refresh.service.UserService;
import com.dkd.config.constant.LoginType;
import com.dkd.entity.UserEntity;
import com.dkd.http.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * UserDetailServiceImpl
 *
 * @author: wgl
 * @date: 2022/12/28 10:10
 */
@Service
public class UserDetailServiceImpl {  // TODO 后续恢复: implements UserService

    @Autowired
    private com.dkd.service.UserService dkdUserService;

    //  TODO 后续恢复: @Override
    public UserDTO getUserDetail(String id, Map params) {  // TODO 后续恢复: return type ElegentUser
        UserEntity userEntity = dkdUserService.getById(Integer.valueOf(id));
        UserDTO userDTO=new UserDTO();
        userDTO.setUserId(userEntity.getId()+"");
        userDTO.setMobile(userEntity.getMobile());
        List<String> roles=new ArrayList<>();
        //帝可得目前一个端一个角色
        LoginType loginType = LoginType.getByCode(Integer.valueOf(params.get("loginType").toString()));
        roles.add(loginType.getName());
        userDTO.setRoles(roles);
        return userDTO;
    }
}
