package com.dkd.mqtt;

import com.alibaba.fastjson.JSON;
import com.dkd.config.TopicConfig;
import com.dkd.config.constant.OrderStatus;
import com.dkd.contract.VendoutResultContract;
import com.dkd.entity.OrderEntity;
import com.dkd.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Objects;

/**
 * 出货结果上报 MQTT 处理器
 * 监听终端上报的 vendout 结果，更新订单状态
 */
@Slf4j
@Component
public class VendoutResultHandler implements MqttCallback {

    private final MqttClient mqttClient;
    private final OrderService orderService;

    public VendoutResultHandler(MqttClient mqttClient, OrderService orderService) {
        this.mqttClient = mqttClient;
        this.orderService = orderService;
    }

    @PostConstruct
    public void init() {
        try {
            mqttClient.setCallback(this);
            mqttClient.subscribe(TopicConfig.VMS_RESULT_TOPIC, 2);
            log.info("订阅出货结果主题成功: {}", TopicConfig.VMS_RESULT_TOPIC);
        } catch (Exception e) {
            log.error("订阅出货结果主题失败", e);
        }
    }

    @PreDestroy
    public void destroy() {
        try {
            if (mqttClient.isConnected()) {
                mqttClient.disconnect();
                log.info("MQTT客户端已断开");
            }
        } catch (Exception e) {
            log.error("MQTT断开失败", e);
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.error("MQTT连接丢失", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        try {
            String payload = new String(message.getPayload());
            log.info("收到出货结果: topic={}, payload={}", topic, payload);

            VendoutResultContract contract = JSON.parseObject(payload, VendoutResultContract.class);
            if (contract == null || contract.getVendoutData() == null) {
                log.warn("出货结果报文格式无效");
                return;
            }

            String orderNo = contract.getVendoutData().getOrderNo();
            boolean success = contract.isSuccess();

            OrderEntity entity = orderService.lambdaQuery()
                    .eq(OrderEntity::getOrderNo, orderNo).one();
            if (entity == null) {
                log.warn("订单不存在: {}", orderNo);
                return;
            }

            if (Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS)
                    || Objects.equals(entity.getStatus(), OrderStatus.ORDER_STATUS_VENDOUT_FAIL)) {
                log.info("订单 {} 已处理过出货结果，跳过", orderNo);
                return;
            }

            OrderEntity update = new OrderEntity();
            update.setId(entity.getId());
            if (success) {
                update.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_SUCCESS);
                log.info("订单 {} 出货成功", orderNo);
            } else {
                update.setStatus(OrderStatus.ORDER_STATUS_VENDOUT_FAIL);
                log.info("订单 {} 出货失败", orderNo);
            }
            orderService.updateById(update);

            // 发布通知到屏幕端主题，告知出货完成
            String screenTopic = "$share/screen/vm/" + entity.getInnerCode() + "/vendout";
            mqttClient.publish(screenTopic,
                    ("{\"orderNo\":\"" + orderNo + "\",\"success\":" + success + "}").getBytes(),
                    2, false);
            log.info("已发布出货通知到屏幕端: {}", screenTopic);

        } catch (Exception e) {
            log.error("处理出货结果异常", e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // 消息发送完成回调
    }
}
