package com.qin.switch705.service;

import com.qin.switch705.utils.RedisUtils;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;
@Data
// 存储，验证，发送限制一分钟
@Service
public class VerificationCodeService {
    // 从配置文件读取测试模式开关（默认关闭）
    @Value("${app.test-mode:false}")
    private boolean testMode;
    // 从配置文件读取测试验证码（默认888888）
    @Value("${app.test-code:888888}")
    private String testCode;
    @Autowired
    private StringRedisTemplate redisTemplate;
    // Redis键前缀统一定义保持所有方法使用相同的前缀）
    private static final String SEND_FREQUENCY_KEY = "verification:frequency:";
    private static final String VERIFY_CODE_KEY = "verification:code:";
    private static final long FREQUENCY_LIMIT_SECONDS = 60;
    private static final long CODE_EXPIRE_MINUTES = 5; //验证码5分钟后过期
    private static final Logger log = LoggerFactory.getLogger(VerificationCodeService.class);
    public boolean isTestMode() {
        return testMode;
    }
    public String getTestCode() {
        return testCode;
    }
    public boolean verify(String phone, String code) {
        if (testMode && testCode.equals(code)) {
            log.warn("测试模式：验证码{}通过验证，手机号：{}", testCode, phone);
            return true;
        }
        return validateCode(phone, code);
    }
    // 验证码比对和删除操作
    public boolean validateCode(String phoneNumber, String inputCode) {
        String storedCode = getCode(phoneNumber);
        boolean isValid = storedCode != null && storedCode.equals(inputCode);

        if (isValid) {
            redisTemplate.delete(VERIFY_CODE_KEY + phoneNumber);
            log.info("验证码验证成功，已删除，手机号：{}", phoneNumber);
        } else {
            log.warn("验证码验证失败，手机号：{}，输入验证码：{}，存储验证码：{}",
                    phoneNumber, inputCode, storedCode);
        }
        return isValid;
    }
    // 保存验证码使用统一前缀和常量
    public void saveCode(String phoneNumber, String code) {
        redisTemplate.opsForValue().set(
                VERIFY_CODE_KEY + phoneNumber,
                code,
                CODE_EXPIRE_MINUTES,
                TimeUnit.MINUTES
        );
    }
    // 获取验证码使用统一前缀
    public String getCode(String phoneNumber) {
        return redisTemplate.opsForValue().get(VERIFY_CODE_KEY + phoneNumber);
    }
    // 发送频率限制
    public boolean canSendCode(String phoneNumber) {
        String key = SEND_FREQUENCY_KEY + phoneNumber;
        Boolean exists = redisTemplate.hasKey(key);
        if (exists != null && exists) {
            return false; // 距离上次发送不足1分钟
        }
        redisTemplate.opsForValue().set(key, "1", FREQUENCY_LIMIT_SECONDS, TimeUnit.SECONDS);
        return true;
    }
}