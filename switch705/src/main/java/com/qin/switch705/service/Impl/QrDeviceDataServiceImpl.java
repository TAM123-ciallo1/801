package com.qin.switch705.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.qin.switch705.domain.DeviceData;
import com.qin.switch705.service.QrDeviceDataService;
import com.qin.switch705.utils.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
@Service
@Qualifier("QrDeviceDataService")
public class QrDeviceDataServiceImpl implements QrDeviceDataService {
    private final ConcurrentLinkedQueue<DeviceData> deviceDataQueue = new ConcurrentLinkedQueue<>();

    // 从配置文件读取触发模式：time（定时）/ count（定量）
    @Value("${export.trigger.mode:count}")
    private String triggerMode;

    // 定量触发阈值（仅在count模式下生效）
    @Value("${export.trigger.count:10}")
    private int exportCount;

    @Value("${excel.file.path}")
    private String excelFilePath;

    @Value("${mqtt.response.topic}")
    private String responseTopic;

    @Autowired
    private MessageChannel mqttOutboundChannel;

    @Override
    public void processDeviceData(String jsonPayload) {
        try {
            JSONObject jsonObject = JSONObject.parseObject(jsonPayload);
            String deviceId = jsonObject.getString("deviceId");

            if (deviceId != null) {
                // 检查是否为响应消息
                if (jsonObject.containsKey("Code")) {
                    //响应消息，直接返回
                    System.out.println("收到响应消息，忽略处理");
                    return;
                }
                DeviceData data = new DeviceData(jsonPayload, deviceId);
                deviceDataQueue.add(data);
                // 定量模式：达到阈值时触发导出
                if ("count".equals(triggerMode) && deviceDataQueue.size() >= exportCount) {
                    exportToExcel();
                }
                sendResponse(deviceId, 200);
            } else {
                sendResponse("unknown", 400);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 处理异常，发送错误响应
            sendResponse("unknown", 500);
        }
    }



    private void sendResponse(String deviceId, int code) {
        String payload = String.format("{\"deviceId\":\"%s\",\"Code\":%d}", deviceId, code);

        Message<String> message = MessageBuilder
                .withPayload(payload)
                .setHeader(MqttHeaders.TOPIC, responseTopic)
                .setHeader(MqttHeaders.QOS, 1)
                .build();

        mqttOutboundChannel.send(message);
    }
    @Override
    @Scheduled(cron = "${export.trigger.cron:0/30 * * * * ?}")
    public synchronized void exportToExcel() {
        // 队列为空时不执行导出
        if (deviceDataQueue.isEmpty()) {
            return;
        }
        // 定时模式：直接导出；定量模式：确保达到阈值才导出
        if ("time".equals(triggerMode) || deviceDataQueue.size() >= exportCount) {
            // 取出所有数据
            List<DeviceData> dataList = new ArrayList<>();
            while (!deviceDataQueue.isEmpty()) {
                dataList.add(deviceDataQueue.poll());
            }

            ExcelUtil.writeToExcel(excelFilePath, dataList, DeviceData.class, "设备数据");
        }
    }
}

