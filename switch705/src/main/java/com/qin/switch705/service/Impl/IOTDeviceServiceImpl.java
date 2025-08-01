package com.qin.switch705.service.Impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qin.switch705.domain.IOTDevice;
import com.qin.switch705.handler.MqttReceiver;
import com.qin.switch705.mapper.IOTDeviceMapper;
import com.qin.switch705.service.IOTDeviceService;
import com.qin.switch705.service.WebSocketService;
import com.qin.switch705.utils.RedisUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketHandler;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
@Service
@Primary
@Qualifier("IOTDeviceService")
public class IOTDeviceServiceImpl extends ServiceImpl<IOTDeviceMapper, IOTDevice> implements IOTDeviceService {
    @Autowired
    private MessageChannel mqttOutboundChannel;
  @Autowired
  private WebSocketService webSocketService;
    @Autowired
    private IOTDeviceMapper iotDeviceMapper;//操作数据库
    private static final Logger log = LoggerFactory.getLogger(MqttReceiver.class);
    @Override
    public IOTDevice getDeviceByDeviceId(String deviceId) {
        if (deviceId == null || deviceId.trim().isEmpty()) {
            return null; // 设备ID为空时返回null
        }
        // 使用MyBatis-Plus查询设备
        QueryWrapper<IOTDevice> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("device_id", deviceId);
        return iotDeviceMapper.selectOne(queryWrapper);
    }
    @Override
    public boolean controlDeviceSwitch(String deviceId, boolean switchStatus) {
        Map<String, Object> payloadMap = new HashMap<>();
        payloadMap.put("DeviceId", deviceId);
        payloadMap.put("Control", switchStatus);
        String payload = JSON.toJSONString(payloadMap);
        String topic = "device/command/" + deviceId + "/control";
        Message<?> message = MessageBuilder.withPayload(payload)
                .setHeader(MqttHeaders.TOPIC, topic)
                .setHeader(MqttHeaders.QOS, 1)
                .build();
        boolean sent = mqttOutboundChannel.send(message);
        if (sent) {
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("Code", 200);

            String responsePayload = JSON.toJSONString(responseMap);
            String responseTopic = "device/result/" + deviceId + "/control";

            Message<?> responseMessage = MessageBuilder.withPayload(responsePayload)
                    .setHeader(MqttHeaders.TOPIC, responseTopic)
                    .setHeader(MqttHeaders.QOS, 1)
                    .build();

            mqttOutboundChannel.send(responseMessage);
        }
        return sent;
    }
    @Override
    public void updateDeviceStatus(
            String deviceId,
            boolean status,
            boolean error1,
            boolean error2,
            boolean error3,
            long timestamp
    ) {
        try {
            QueryWrapper<IOTDevice> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("device_id", deviceId);
            IOTDevice device = this.getOne(queryWrapper, false);//查到多条记录不抛异常选第一个
            Date messageTime = new Date(timestamp * 1000); // 转换Unix时间戳
            if (device == null) {
                device = new IOTDevice();//设备不存在则创建一个新IOTDevice对象
                device.setDeviceId(deviceId);//------------------------考虑注释掉-------------------------------------
                device.setStatus(status);//----------------------------------------------------------------------
                device.setError1(error1);//-----------------------------考虑注释掉---------------------------------
                device.setError2(error2);//--------------------------------------------------------------------------
                device.setError3(error3);//----------------------------------------------------------------------
                device.setMessageTime(messageTime);
                device.setActiveStatus(false);

                this.save(device);
                log.info("新增设备: {}, 状态: {}", deviceId, status ? "开启" : "关闭");
            } else {
                boolean statusChanged = device.getStatus() != status;

                device.setStatus(status);
                device.setError1(error1);
                device.setError2(error2);
                device.setError3(error3);
                device.setMessageTime(messageTime);

                this.updateById(device);

                if (statusChanged) {
                    log.info("设备状态变更: {} -> {}",
                            deviceId, status ? "开启" : "关闭");
                }
            }
        } catch (Exception e) {
            log.error("更新设备状态失败: {}", e.getMessage(), e);
        }
    }
    @Override
    public boolean reportDeviceAndActivate(String deviceId) {

        IOTDevice existDevice = lambdaQuery()
                .eq(IOTDevice::getDeviceId, deviceId)//Device::getDevice_id是一个方法引用，用于指定要比较的字段。
                .one();

        if (existDevice != null) {

            existDevice.setActiveStatus(true);
            existDevice.setMessageTime(new Date());
            return updateById(existDevice);
        } else {
            IOTDevice newDevice = new IOTDevice();
            newDevice.setDeviceId(deviceId);
            newDevice.setStatus(false);
            newDevice.setError1(false);
            newDevice.setError2(false);
            newDevice.setError3(false);
            newDevice.setActiveStatus(true);
            newDevice.setMessageTime(new Date());
            return save(newDevice);
        }
    }

}
