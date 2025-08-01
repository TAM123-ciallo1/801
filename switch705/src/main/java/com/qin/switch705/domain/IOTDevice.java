package com.qin.switch705.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@TableName("iot_device")
public class IOTDevice {
    @TableId("device_id")
    private String deviceId;  // 15位字符串

    @TableField("status")
    private Boolean status;   // 开/关状态

    @TableField("error1")
    private Boolean error1;   // 异常1

    @TableField("error2")
    private Boolean error2;   // 异常2

    @TableField("error3")
    private Boolean error3;   // 异常3

    @TableField("message_time")
    private Date messageTime; // 消息时间

    @TableField("active_status")
    private Boolean activeStatus; // 激活状态
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Boolean getError1() {
        return error1;
    }

    public void setError1(Boolean error1) {
        this.error1 = error1;
    }

    public Boolean getError2() {
        return error2;
    }

    public void setError2(Boolean error2) {
        this.error2 = error2;
    }

    public Boolean getError3() {
        return error3;
    }

    public void setError3(Boolean error3) {
        this.error3 = error3;
    }

    public Date getMessageTime() {
        return messageTime;
    }

    public void setMessageTime(Date messageTime) {
        this.messageTime = messageTime;
    }

    public Boolean getActiveStatus() {
        return activeStatus;
    }

    public void setActiveStatus(Boolean activeStatus) {
        this.activeStatus = activeStatus;
    }
    public Map<String, Object> getMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("deviceId", this.deviceId);      // 设备ID
        map.put("status", this.status);          // 开关状态
        map.put("messageTime", this.messageTime);    // 消息时间
        //error1/2/3在控制器中会单独添加
        return map;
    }
}