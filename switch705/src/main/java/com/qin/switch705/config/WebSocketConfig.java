package com.qin.switch705.config;
//注册WebSocket处理器和路径
import com.qin.switch705.interceptor.WebSocketTokenInterceptor;
import com.qin.switch705.service.WebSocketService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
////
@Configuration//标识这是Spring配置类
@EnableWebSocket//启用Spring的WebSocket功能
public class WebSocketConfig implements WebSocketConfigurer {
    private final WebSocketService webSocketService;//注入自定义处理的处理器
    private final WebSocketTokenInterceptor tokenInterceptor;
    public WebSocketConfig(WebSocketService webSocketService, WebSocketTokenInterceptor tokenInterceptor){
        this.webSocketService=webSocketService;
        this.tokenInterceptor = tokenInterceptor;
    }
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(webSocketService, "/ws/device/{deviceId}")
                .addInterceptors(tokenInterceptor)
                .setAllowedOrigins("*");//*表示允许所有前端域名访问
    }
//注册处理器“绑定到路径/ws/device/{deviceId}”允许所有域名访问
}