package com.itheima.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.dao.VendingMachineDao;
import com.itheima.entity.VendingMachineEntity;
import com.itheima.service.VendingMachineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 售货机认证服务实现
 */
@Slf4j
@Service
public class VendingMachineServiceImpl
        extends ServiceImpl<VendingMachineDao, VendingMachineEntity>
        implements VendingMachineService {

    // 设备状态常量
    private static final int VM_STATUS_OPERATING = 1;  // 运营中
    private static final int VM_STATUS_FAULT = 2;       // 故障
    private static final int VM_STATUS_REVOKE = 3;      // 撤机

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> login(String innerCode, String secret) {
        Map<String, Object> result = new HashMap<>();

        // 1. 查询设备
        VendingMachineEntity machine = baseMapper.findByInnerCode(innerCode);
        if (machine == null) {
            log.warn("设备认证失败：设备不存在 - innerCode: {}", innerCode);
            result.put("success", false);
            result.put("message", "设备不存在");
            return result;
        }

        // 2. 检查设备状态
        Integer vmStatus = machine.getVmStatus();
        if (vmStatus == null || vmStatus != VM_STATUS_OPERATING) {
            String statusMsg;
            if (vmStatus == null || vmStatus == 0) {
                statusMsg = "设备未投放";
            } else if (vmStatus == VM_STATUS_FAULT) {
                statusMsg = "设备故障中";
            } else if (vmStatus == VM_STATUS_REVOKE) {
                statusMsg = "设备已撤机";
            } else {
                statusMsg = "设备状态异常";
            }
            log.warn("设备认证失败：{} - innerCode: {}, vmStatus: {}", statusMsg, innerCode, vmStatus);
            result.put("success", false);
            result.put("message", statusMsg);
            return result;
        }

        // 3. 生成 token 并保存
        String token = generateToken();
        machine.setClientId(token);
        updateById(machine);

        // 4. 返回认证结果
        log.info("设备认证成功 - innerCode: {}, token: {}", innerCode, token);
        result.put("success", true);
        result.put("message", "认证成功");
        result.put("token", token);
        result.put("innerCode", machine.getInnerCode());
        result.put("ownerName", machine.getOwnerName());
        return result;
    }

    @Override
    public VendingMachineEntity verifyToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        VendingMachineEntity machine = baseMapper.findByClientId(token);
        if (machine == null) {
            log.warn("Token验证失败：无效token - {}", token);
            return null;
        }
        // 验证设备状态
        Integer vmStatus = machine.getVmStatus();
        if (vmStatus == null || vmStatus != VM_STATUS_OPERATING) {
            log.warn("Token验证失败：设备状态异常 - innerCode: {}, status: {}", machine.getInnerCode(), vmStatus);
            return null;
        }
        return machine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean logout(String innerCode) {
        VendingMachineEntity machine = baseMapper.findByInnerCode(innerCode);
        if (machine == null) {
            return false;
        }
        machine.setClientId(null);
        return updateById(machine);
    }

    /**
     * 生成设备认证 Token
     */
    private String generateToken() {
        return "VM-" + UUID.randomUUID().toString().replace("-", "").toUpperCase()
                + "-" + System.currentTimeMillis();
    }
}
