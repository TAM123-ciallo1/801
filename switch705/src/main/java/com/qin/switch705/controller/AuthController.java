package com.qin.switch705.controller;

import com.qin.switch705.API.CommonResult;
import com.qin.switch705.API.VerificationCodeRequest;
import com.qin.switch705.service.SmsService;
import com.qin.switch705.service.TokenService;
import com.qin.switch705.service.UserService;
import com.qin.switch705.service.VerificationCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
@Slf4j
@RestController
@RequestMapping("api/auth")
public class AuthController {
    private final VerificationCodeService verificationCodeService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserService userService;
    private final SmsService smsService;
    public AuthController(VerificationCodeService verificationCodeService, SmsService smsService) {
        this.verificationCodeService = verificationCodeService;
        this.smsService = smsService;
    }

    @PostMapping("/send-code")
    public CommonResult<?> sendVerificationCode(@RequestBody VerificationCodeRequest request) {
        String phoneNumber= request.getPhoneNumber();
        System.out.println("接收到phoneNumber请求: " + phoneNumber);
        if (phoneNumber == null || !phoneNumber.matches("^1[3-9]\\d{9}$")) {
            return CommonResult.fail("手机号格式不正确");
        }
        Boolean CanFindPhone=userService.verifyPhone(phoneNumber);
        if(CanFindPhone){
            if (verificationCodeService.canSendCode(phoneNumber)) {
                if (verificationCodeService.isTestMode()) {
                    System.out.println("测试模式");
                    String testCode = verificationCodeService.getTestCode();
                    verificationCodeService.saveCode(phoneNumber, testCode);
                    return CommonResult.success("测试模式：验证码已发送（" + testCode + "）");
                } else {
                    String code = smsService.generateVerificationCode();
                    boolean sent = smsService.sendVerificationCode(phoneNumber, code);
                    if (sent) {
                        verificationCodeService.saveCode(phoneNumber, code);
                        return CommonResult.success("验证码已发送");
                    } else {
                        return CommonResult.fail("验证码发送失败（生产模式）");
                    }
                }
            } else {
                System.out.println("频率限制：已发送过验证码");
                return CommonResult.fail("发送频率过快，请稍后再试");
            }
//        if (verificationCodeService.canSendCode(phoneNumber)) {
//            String code = smsService.generateVerificationCode();
//            boolean sent = smsService.sendVerificationCode(phoneNumber, code);
//            if (sent) {
//                verificationCodeService.saveCode(phoneNumber, code);
//                return CommonResult.success("验证码已发送");
//            } else {
//                return CommonResult.fail("验证码发送失败");
//            }
//        } else {
//            return CommonResult.fail("发送频率过快，请稍后再试");
//        }
        }else return CommonResult.fail("未在数据库查找到该电话");

    }

    @PostMapping("/verify-code")
    public CommonResult<?> verifyCode(@RequestBody Map<String, String> request) {
        String phoneNumber = request.get("phoneNumber");
        String inputCode = request.get("verificationCode");
        boolean isValid = verificationCodeService.verify(phoneNumber, inputCode);
        if (isValid) {
            String token = tokenService.generateToken(phoneNumber);
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("phoneNumber", phoneNumber);
            result.put("expireIn", tokenService.getExpirationSeconds());

            return CommonResult.success(result);
        } else {
            return CommonResult.fail("验证码错误");
        }
    }
    @PostMapping("/check-token")
    public CommonResult<?> checkToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        boolean isValid = tokenService.validateToken(token);

        if (isValid) {
            boolean needRefresh = tokenService.isTokenAboutToExpire(token);
            return CommonResult.success(Map.of("needRefresh", needRefresh));
        } else {
            return CommonResult.fail("Token无效");
        }
    }

    @PostMapping("/refresh-token")
    public CommonResult<?> refreshToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");

        if (tokenService.validateToken(token)) {
            String phoneNumber = tokenService.getSubjectFromToken(token);
            String newToken = tokenService.generateToken(phoneNumber);
            return CommonResult.success(Map.of("token", newToken));
        } else {
            return CommonResult.fail("Token无效，请重新登录");
        }
    }
}
