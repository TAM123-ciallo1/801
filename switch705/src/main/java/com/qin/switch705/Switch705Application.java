package com.qin.switch705;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling//启动定时任务
@EnableAsync
@SpringBootApplication
@ConfigurationPropertiesScan("com.qin.switch705.domain")
@MapperScan(basePackages ="com.qin.switch705.mapper")
public class Switch705Application {
    public static void main(String[] args) {
        SpringApplication.run(Switch705Application.class, args);
    }

}
