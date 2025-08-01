package com.qin.switch705.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class SmsService {
    @Value("${aliyun.accessKeyId}")
    private String accessKeyId;
    @Value("${aliyun.accessKeySecret}")
    private String accessKeySecret;
    @Value("${aliyun.sms.signName}")
    private String signName;
    @Value("${aliyun.sms.templateCode}")
    private String templateCode;
    //发送短信是否成功
    public boolean sendVerificationCode(String phoneNumber,String code){
        System.out.println("开始尝试发送验证码，手机号为"+phoneNumber);
        try{
            Config config=new Config().setAccessKeyId(accessKeyId).setAccessKeySecret(accessKeySecret);
        config.endpoint = "dysmsapi.aliyuncs.com";
            Client client = new Client(config);
            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phoneNumber)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam("{\"code\":\"" + code + "\"}");
            System.out.println("短信请求构造成功"+sendSmsRequest);
            SendSmsResponse response = client.sendSms(sendSmsRequest);
            System.out.println("收到短信服务响应"+response);
            boolean success = "OK".equals(response.getBody().getCode());
            if (success) {
                System.out.println("验证码发送成功，手机号码" + phoneNumber);
            } else {
                System.out.println("验证码发送失败，响应状态码：" + response.getBody().getCode() + ", 响应消息：" + response.getBody().getMessage());
            }
            return success;
        }catch (Exception e) {
            System.out.println("验证码发送异常");
            e.printStackTrace();
            return false;
        }
    }
    public String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));//生成验证码
    }
}
