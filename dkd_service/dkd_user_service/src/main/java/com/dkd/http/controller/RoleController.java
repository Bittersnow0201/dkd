package com.dkd.http.controller;

import com.dkd.entity.RoleEntity;
import com.dkd.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 运营PC端-员工管理-角色列表
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /** 角色列表 */
    @GetMapping
    public List<RoleEntity> findList() {
        return roleService.list();
    }
}
