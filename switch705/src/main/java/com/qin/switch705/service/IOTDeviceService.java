package com.qin.switch705.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qin.switch705.domain.IOTDevice;



public interface IOTDeviceService extends IService<IOTDevice> {
// IService提供CRUD（增删改查）操作。
//指定服务接口操作的实体类
IOTDevice getDeviceByDeviceId(String deviceId);
//根据设备ID查询该设备数据库的信息
boolean controlDeviceSwitch(String deviceId,boolean switchStatus);
//控制设备开关
void updateDeviceStatus(
        String deviceId,
        boolean switchStatus,
        boolean error1,
        boolean error2,
        boolean error3,
        long timestamp
);
    boolean reportDeviceAndActivate(String deviceId);
}
