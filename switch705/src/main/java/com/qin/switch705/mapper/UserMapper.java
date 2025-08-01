package com.qin.switch705.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qin.switch705.domain.userMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<userMessage> {
    //手机号是否存在
    userMessage selectByPhoneNumber(String phoneNumber);
}
