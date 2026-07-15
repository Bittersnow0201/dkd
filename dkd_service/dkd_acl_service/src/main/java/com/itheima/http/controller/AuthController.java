package com.itheima.http.controller;

import com.itheima.entity.VendingMachineEntity;
import com.itheima.service.VendingMachineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 设备认证控制器
 * 提供售货机设备的认证登录、Token验证、登出等接口
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final VendingMachineService vendingMachineService;

    /**
     * 设备认证登录
     * POST /auth/login
     *
     * @param params 请求参数：innerCode(必须), secret(可选)
     * @return 认证结果，成功时包含 token
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        String innerCode = params.get("innerCode");
        String secret = params.get("secret");

        if (innerCode == null || innerCode.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "innerCode不能为空");
            return error;
        }

        return vendingMachineService.login(innerCode, secret);
    }

    /**
     * 验证 Token 是否有效
     * GET /auth/verify?token=xxx
     *
     * @param token 认证令牌
     * @return 验证结果和设备信息
     */
    @GetMapping("/verify")
    public Map<String, Object> verify(@RequestParam String token) {
        Map<String, Object> result = new HashMap<>();

        if (token == null || token.isEmpty()) {
            result.put("success", false);
            result.put("message", "token不能为空");
            return result;
        }

        VendingMachineEntity machine = vendingMachineService.verifyToken(token);
        if (machine == null) {
            result.put("success", false);
            result.put("message", "token无效或设备状态异常");
            return result;
        }

        result.put("success", true);
        result.put("message", "token有效");
        result.put("innerCode", machine.getInnerCode());
        result.put("ownerName", machine.getOwnerName());
        result.put("vmStatus", machine.getVmStatus());
        result.put("nodeId", machine.getNodeId());
        result.put("regionId", machine.getRegionId());
        return result;
    }

    /**
     * 设备登出
     * POST /auth/logout
     *
     * @param params 请求参数：innerCode(必须)
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Map<String, Object> logout(@RequestBody Map<String, String> params) {
        String innerCode = params.get("innerCode");
        Map<String, Object> result = new HashMap<>();

        if (innerCode == null || innerCode.isEmpty()) {
            result.put("success", false);
            result.put("message", "innerCode不能为空");
            return result;
        }

        boolean success = vendingMachineService.logout(innerCode);
        result.put("success", success);
        result.put("message", success ? "登出成功" : "设备不存在");
        return result;
    }
}
