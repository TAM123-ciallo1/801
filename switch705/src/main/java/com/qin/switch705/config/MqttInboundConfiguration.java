package com.qin.switch705.config;

import com.qin.switch705.service.IOTDeviceService;
import com.qin.switch705.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.*;

import java.util.Arrays;

@Configuration
@IntegrationComponentScan
public class MqttInboundConfiguration {

    //创建日志记录器
    @Autowired
    private IOTDeviceService deviceService;
    @Autowired
    private MqttConfiguration mqttConfiguration;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private MqttPahoClientFactory mqttClientFactory;
    @Bean
    public MessageChannel mqttInputChannel(){
        return new DirectChannel();
    }
@Bean
    public MessageProducer mqttInboundAdapter(){
    String[] topics = mqttConfiguration.getSubTopic().split(",");
    //下面适配器用于将 MQTT 消息转换为 Spring Integration 消息
    MqttPahoMessageDrivenChannelAdapter adapter =
            new MqttPahoMessageDrivenChannelAdapter(
                    mqttConfiguration.getSubClientId(),
                    mqttClientFactory,
                    topics
            );
    int[] qosLevels = new int[topics.length];
    Arrays.fill(qosLevels, 1); // 为每个主题设置QoS为1
    adapter.setQos(qosLevels);
    adapter.setConverter(new DefaultPahoMessageConverter());
    adapter.setOutputChannel(mqttInputChannel());
    return adapter;
    }

}
