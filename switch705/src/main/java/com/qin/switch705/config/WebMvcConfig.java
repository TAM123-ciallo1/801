//package com.qin.switch705.config;
//
//import com.alibaba.fastjson.serializer.SerializerFeature;
//import com.alibaba.fastjson.support.config.FastJsonConfig;
//import com.alibaba.fastjson.support.spring.FastJsonHttpMessageConverter;
//import com.qin.switch705.interceptor.JwtInterceptor;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.MediaType;
//import org.springframework.http.converter.HttpMessageConverter;
//import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Configuration
//public class WebMvcConfig implements WebMvcConfigurer {
//    private final JwtInterceptor jwtInterceptor;
//
//    public WebMvcConfig(JwtInterceptor jwtInterceptor) {
//        this.jwtInterceptor = jwtInterceptor;
//    }
//
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(jwtInterceptor)
//                .addPathPatterns("/api/device/**")  // 拦截所有设备相关接口
//                .excludePathPatterns("/api/auth/**","/api/device/{deviceId}");  // 排除认证相关接口
//    }
//    @Override
//    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
//        // 创建 FastJSON 消息转换器
//        FastJsonHttpMessageConverter converter = new FastJsonHttpMessageConverter();
//
//
//        FastJsonConfig config = new FastJsonConfig();
//        config.setSerializerFeatures(
//                SerializerFeature.WriteMapNullValue,           // 输出空值字段
//                SerializerFeature.WriteNullStringAsEmpty,      // 空字符串输出 ""
//                SerializerFeature.WriteNullListAsEmpty,        // 空列表输出 []
//                SerializerFeature.PrettyFormat                 // 格式化输出
//        );
//        converter.setFastJsonConfig(config);
//
//        List<MediaType> mediaTypes = new ArrayList<>();
//        mediaTypes.add(MediaType.APPLICATION_JSON);
//        converter.setSupportedMediaTypes(mediaTypes);
//
//        // 将 FastJSON 转换器添加到转换器列表（优先级最高）
//        converters.add(0, converter);
//    }
//}