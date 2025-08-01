package com.qin.switch705.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qin.switch705.domain.IOTDevice;
import com.qin.switch705.constant.MqttTopicConstants;
import com.qin.switch705.service.IOTDeviceService;
import com.qin.switch705.service.QrDeviceDataService;
import com.qin.switch705.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class MqttReceiver {
    @Autowired
    @Qualifier("IOTDeviceService")
    private IOTDeviceService deviceService;

    @Autowired
    private MessageChannel mqttOutboundChannel;

    @Autowired
    @Qualifier("QrDeviceDataService")
    private QrDeviceDataService deviceDataService;

    @Autowired
    private RedisUtils redisUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleDeviceStatus(Message<?> message) {
        Object payload = message.getPayload();
        String payloadString;


        if (payload instanceof String) {
            payloadString = (String) payload;
        } else if (payload instanceof byte[]) {
            payloadString = new String((byte[]) payload);
        } else {
            payloadString = payload.toString();
        }


        deviceDataService.processDeviceData(payloadString);

        String topic = message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC, String.class);

        if ("device/qrcode/generate".equals(topic)) {
            handleActivationRequest(payloadString);
        }
        // 处理设备激活响应
        else if ("device/qrcode/response".equals(topic)) {
            System.out.println("收到设备激活响应，内容：" + payloadString);
        }
        else
        {
            handleDeviceReport(topic, payloadString);
        }
    }

    private void handleActivationRequest(String payloadString) {
        try {
            System.out.println("收到设备激活请求，内容：" + payloadString);
            JSONObject json = JSON.parseObject(payloadString);
            String deviceId = json.getString("deviceId"); // 从payload提取设备ID

            // 校验设备ID
            if (deviceId == null || !deviceId.matches("^[a-zA-Z0-9]{15}$")) {
                System.out.println("设备ID格式错误：" + deviceId);
                sendAckResponse(deviceId, 400); // 发送错误响应
                return;
            }

            // 检查设备是否已存在
            IOTDevice existingDevice = deviceService.getById(deviceId);
            if (existingDevice != null) {
                System.out.println("设备[" + deviceId + "]已激活，无需重复操作");
                sendAckResponse(deviceId, 200); // 发送成功响应
                return;
            }

            // 执行激活逻辑
            System.out.println("设备[" + deviceId + "]开始激活...");
            boolean activateSuccess = deviceService.reportDeviceAndActivate(deviceId);

            if (activateSuccess) {
                System.out.println("设备[" + deviceId + "]激活成功");
                sendAckResponse(deviceId, 200); // 激活成功响应
            } else {
                System.out.println("设备[" + deviceId + "]激活失败");
                sendAckResponse(deviceId, 500); // 激活失败响应
            }
        } catch (Exception e) {
            System.out.println("处理激活请求失败：" + e.getMessage());
            // 异常情况下尝试提取设备ID发送错误响应
            String deviceId = extractDeviceIdFromPayload(payloadString);
            if (deviceId != null) {
                sendAckResponse(deviceId, 500);
            }
        }
    }

    /**
     * 处理设备状态上报
     */
    private void handleDeviceReport(String topic, String payloadString) {
        String deviceId = null;
        try {
            deviceId = extractDeviceIdFromTopic(topic);
            if (deviceId == null) {
                System.out.println("主题格式错误，无法提取设备ID：" + topic);
                return;
            }

            // 验证主题合法性
            String expectedTopic = MqttTopicConstants.getTopic(MqttTopicConstants.DEVICE_STATUS_REPORT, deviceId);
            if (!topic.equals(expectedTopic)) {
                System.out.println("忽略非法上报主题，实际：" + topic + "，预期：" + expectedTopic);
                return;
            }

            // 检查设备是否已激活
            IOTDevice existingDevice = deviceService.getById(deviceId);
            if (existingDevice == null) {
                System.out.println("设备[" + deviceId + "]未激活，拒绝处理上报");
                sendAckResponse(deviceId, 401); // 401表示未授权
                return;
            }

            // 解析上报数据并更新设备状态
            JSONObject json = JSON.parseObject(payloadString);
            boolean newSwitchStatus = json.getBooleanValue("Switch");

            // 打印状态变更日志
            if (existingDevice.getStatus() != newSwitchStatus) {
                System.out.println("设备[" + deviceId + "]开关状态变更：" +
                        (existingDevice.getStatus() ? "开" : "关") + " → " +
                        (newSwitchStatus ? "开" : "关"));
            }

            // 更新设备信息
            existingDevice.setStatus(newSwitchStatus);
            existingDevice.setError1(json.getBooleanValue("Error1"));
            existingDevice.setError2(json.getBooleanValue("Error2"));
            existingDevice.setError3(json.getBooleanValue("Error3"));
            existingDevice.setMessageTime(new Date(json.getLongValue("Timestamp") * 1000));
            deviceService.updateById(existingDevice);

            // 发送确认响应
            sendAckResponse(deviceId, 200);
            System.out.println("设备[" + deviceId + "]状态更新完成");
        } catch (Exception e) {
            System.out.println("处理设备[" + deviceId + "]上报失败：" + e.getMessage());
            if (deviceId != null) {
                sendAckResponse(deviceId, 400);
            }
        }
    }

    /**
     * 从payload中提取设备ID（用于激活请求）
     */
    private String extractDeviceIdFromPayload(String payloadString) {
        try {
            JSONObject json = JSON.parseObject(payloadString);
            return json.getString("deviceId");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从主题中提取设备ID（用于状态上报）
     */
    private String extractDeviceIdFromTopic(String topic) {
        if (topic == null || !topic.matches("^device/status/[a-zA-Z0-9]{15}$")) {
            return null;
        }
        return topic.split("/")[2];
    }

    /**
     * 发送MQTT响应消息
     */
    private void sendAckResponse(String deviceId, int code) {
        if (deviceId == null) {
            System.out.println("设备ID为空，无法发送响应");
            return;
        }
        String responsePayload = String.format("{\"Code\":%d, \"Timestamp\":%d}",
                code, System.currentTimeMillis() / 1000);
        String responseTopic = MqttTopicConstants.getTopic(MqttTopicConstants.SERVER_ACK_STATUS, deviceId);

        Message<?> response = MessageBuilder
                .withPayload(responsePayload)

                .setHeader(MqttHeaders.TOPIC, responseTopic)
                .setHeader(MqttHeaders.QOS, 1)
                .build();

        mqttOutboundChannel.send(response);
        System.out.println("发送响应到设备[" + deviceId + "]：" + responsePayload);
    }
}
