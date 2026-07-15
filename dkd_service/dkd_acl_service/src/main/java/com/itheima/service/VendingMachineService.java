package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.VendingMachineEntity;

import java.util.Map;

/**
 * 售货机认证服务接口
 */
public interface VendingMachineService extends IService<VendingMachineEntity> {

    /**
     * 设备认证登录
     * 设备提供 innerCode 和可选密钥，服务端验证后返回认证 token
     *
     * @param innerCode 售货机软编号
     * @param secret    设备密钥（预留，可扩展）
     * @return 包含 token 和设备信息的 Map
     */
    Map<String, Object> login(String innerCode, String secret);

    /**
     * 验证 token 是否有效
     *
     * @param token 认证令牌
     * @return 验证通过返回设备信息，不通过返回 null
     */
    VendingMachineEntity verifyToken(String token);

    /**
     * 设备登出，清除 token
     *
     * @param innerCode 售货机软编号
     * @return 是否成功
     */
    boolean logout(String innerCode);
}
