package com.qin.switch705.interceptor;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import com.qin.switch705.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
////WebSocket 握手阶段的 Token 验证拦截器
@Component
public class WebSocketTokenInterceptor implements HandshakeInterceptor {
    private final TokenService tokenService;
    public WebSocketTokenInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }
    @Override
// 握手阶段验证Token，确保只有合法用户能建立WebSocket连接
    public boolean beforeHandshake(
            ServerHttpRequest request,    // 握手阶段的HTTP请求对象
            ServerHttpResponse response,  // 握手阶段的HTTP响应对象
            WebSocketHandler wsHandler,   // 后续处理消息的WebSocket处理器
            Map<String, Object> attributes // 用于传递上下文信息的容器（Spring自动传入）
    ) throws Exception {
        // 1. 验证请求类型，确保能获取原生HTTP请求对象
        if (!(request instanceof ServletServerHttpRequest)) {
            // 非Servlet环境请求，直接拒绝
            return false;
        }
        // 2. 转换为原生HTTP请求对象，获取Token
        ServletServerHttpRequest servletRequestWrapper = (ServletServerHttpRequest) request;
        HttpServletRequest servletRequest = servletRequestWrapper.getServletRequest();
        String token = servletRequest.getHeader("Authorization");
        // 3. 验证Token格式
        if (token == null || !token.trim().startsWith("Bearer ")) {
            // Token为空或格式错误（缺少Bearer前缀）
            return false;
        }
        // 4. 提取纯Token字符串（去除Bearer前缀）
        String actualToken = token.substring(7).trim();
        if (actualToken.isEmpty()) {
            // 去除前缀后Token为空
            return false;
        }
        // 5. 验证Token有效性
        if (!tokenService.validateToken(actualToken)) {
            // Token无效（过期、签名错误等）
            return false;
        }
        // 6. 解析用户信息并存入上下文（供后续处理器使用）
        String phone = tokenService.getSubjectFromToken(actualToken);
        if (phone == null || phone.trim().isEmpty()) {
            // 用户信息解析失败
            return false;
        }
        attributes.put("userId", phone); //使用更清晰的键名
        // 所有验证通过，允许建立连接
        return true;
    }
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 握手后可进行一些清理或记录操作，目前无需求则为空实现
    }
}