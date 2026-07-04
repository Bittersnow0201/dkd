package com.lkd.client.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties("vm")
public class ClientConfig {
    private String innerCode = "A1000001";
    private String resultTopic = "server/vms/result";  //出货结果主题
    private String statusTopic = "server/vms/status";// 状态主题
}
