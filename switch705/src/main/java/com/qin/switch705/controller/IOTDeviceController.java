package com.qin.switch705.controller;

import com.qin.switch705.API.CommonResult;
import com.qin.switch705.domain.IOTDevice;
import com.qin.switch705.domain.DeviceControlRequest;
import com.qin.switch705.service.IOTDeviceService;
import com.qin.switch705.service.TokenService;
import com.qin.switch705.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/device")
public class IOTDeviceController {
    @Autowired
    private IOTDeviceService iotDeviceService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserService userService;
    @GetMapping(value = "/{deviceId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResult<IOTDevice> getDevice(@PathVariable String deviceId) {
        IOTDevice device = iotDeviceService.getDeviceByDeviceId(deviceId);
        if (device != null) {
            return CommonResult.success(device);
        } else {
            return CommonResult.fail("没有发现设备");
        }
    }
    @PostMapping("/{deviceId}/control")
    public CommonResult<Boolean> controlDevice(
            @PathVariable String deviceId,
            @RequestBody DeviceControlRequest request,
            HttpServletRequest httpServletRequest
    ) {
        String token = httpServletRequest.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉 "Bearer " 前缀
        }
        String phone = null;
        try {
            phone = tokenService.getSubjectFromToken(token);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.fail("无效的 token");
        }
        Boolean couldControl=userService.verifyControlByPhoneNumber(phone,deviceId);
        if(couldControl){
        boolean switchStatus = request.isSwitchStatus();
        boolean result = iotDeviceService.controlDeviceSwitch(deviceId, switchStatus);
        if (result) {
            return CommonResult.success(true, "control is success");
        } else {
            return CommonResult.fail("控制设备失败");
        }}else return CommonResult.fail("该用户没有对应的该设备控制权限");
    }

    @GetMapping("/{deviceId}/status")
    public CommonResult<Map<String, Object>> getDeviceStatus(@PathVariable String deviceId) {
        IOTDevice device = iotDeviceService.getDeviceByDeviceId(deviceId);
        if (device != null) {
            Map<String, Object> statusMap = device.getMap();
            statusMap.put("Error1", device.getError1());
            statusMap.put("Error2", device.getError2());
            statusMap.put("Error3", device.getError3());
            return CommonResult.success(statusMap);
        } else {
            return CommonResult.fail("没有发现设备");
        }
    }
}