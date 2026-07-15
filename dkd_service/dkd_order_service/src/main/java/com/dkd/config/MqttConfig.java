package com.dkd.config;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

/**
 * MQTT 客户端配置
 */
@Slf4j
@Configuration
public class MqttConfig {

    @Value("${elegent.ac.host:192.168.200.128}")
    private String host;

    @Value("${elegent.ac.port:1883}")
    private int port;

    @Value("${elegent.ac.username:admin}")
    private String username;

    @Value("${elegent.ac.password:public}")
    private String password;

    @Bean
    public MqttClient mqttClient() throws MqttException {
        String broker = "tcp://" + host + ":" + port;
        String clientId = "order_service_" + UUID.randomUUID().toString().substring(0, 8);
        MqttClient client = new MqttClient(broker, clientId);
        
        MqttConnectOptions options = new MqttConnectOptions();
        options.setUserName(username);
        options.setPassword(password.toCharArray());
        options.setCleanSession(true);
        options.setAutomaticReconnect(true);
        options.setConnectionTimeout(10);
        
        client.connect(options);
        log.info("MQTT客户端连接成功, broker={}, clientId={}", broker, clientId);
        return client;
    }
}
