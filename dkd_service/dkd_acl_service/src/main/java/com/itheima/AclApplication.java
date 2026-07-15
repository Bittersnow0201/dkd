package com.itheima;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 立可得设备认证微服务
 * 负责售货机设备的身份认证、Token 管理
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.itheima.dao")
@EnableTransactionManagement
public class AclApplication {

    public static void main(String[] args) {
        SpringApplication.run(AclApplication.class, args);
    }

}
