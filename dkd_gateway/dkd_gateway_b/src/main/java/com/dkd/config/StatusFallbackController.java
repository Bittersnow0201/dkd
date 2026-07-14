package com.dkd.config;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class StatusFallbackController {

    /**
     * 拦截所有 /status-service/** 的请求，返回空 JSON
     * 因为 status-service 服务不存在
     */
    @RequestMapping("/status-service/**")
    public Mono<String> fallback() {
        return Mono.just("{}");
    }
}
