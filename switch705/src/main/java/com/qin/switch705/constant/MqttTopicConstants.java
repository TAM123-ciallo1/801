package com.qin.switch705.constant;


public class MqttTopicConstants {


    public static final String SERVER_ACK_STATUS = "device/ack/%s/status";
    public static final String DEVICE_STATUS_REPORT = "device/status/%s";

    public static String getTopic(String template, String deviceId) {
        return String.format(template, deviceId);
    }
}