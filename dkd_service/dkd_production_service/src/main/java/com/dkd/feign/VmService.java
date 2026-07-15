package com.dkd.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

/**
 * 调用售货机微服务的 Feign 客户端
 */
@FeignClient(value = "vm-service")
public interface VmService {

    /**
     * 获取所有运营中的售货机列表
     */
    @GetMapping("/status/operating")
    List<Map<String, Object>> getOperatingVms();
}
