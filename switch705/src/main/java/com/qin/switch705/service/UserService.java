package com.qin.switch705.service;

import com.qin.switch705.domain.userMessage;
import com.qin.switch705.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
//控制权限查询
    public boolean verifyControlByPhoneNumber(String phoneNumber, String inputControl) {
        userMessage user = userMapper.selectByPhoneNumber(phoneNumber);
        // 检查用户是否存在
        if (user == null) {
            System.out.println("该用户不存在"+phoneNumber);
            return false; // 用户不存在
        }
        return user.getControl().equals(inputControl);
    }
    public boolean verifyPhone(String phoneNumber){
        userMessage user=userMapper.selectByPhoneNumber(phoneNumber);
if(user==null){
    return false;
        }else return true;
    }
}
