package com.qin.switch705.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qin.switch705.API.CommonResult;
import com.qin.switch705.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

@Component
public class JwtInterceptor implements HandlerInterceptor {
    private final TokenService tokenService;


    public JwtInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取 Token
        String token = request.getHeader("Authorization");

        // 如果请求头中没有 Token，返回未授权错误
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");

            PrintWriter writer = response.getWriter();
            writer.write(new ObjectMapper().writeValueAsString(
                    CommonResult.fail("未登录或 Token 无效")
            ));
            writer.flush();
            writer.close();

            return false;
        }

        // 提取Token 部分
        token = token.substring(7);

        // 验证Token
        try {
            if (tokenService.validateToken(token)) {
                //验证通过将用户信息存入 request
                String phone = tokenService.getSubjectFromToken(token);
                request.setAttribute("phone", phone);
                return true;
            }
        } catch (Exception e) {
            //Token验证失败
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");

            PrintWriter writer = response.getWriter();
            writer.write(new ObjectMapper().writeValueAsString(
                    CommonResult.fail("Token验证失败")
            ));
            writer.flush();
            writer.close();

            return false;
        }

        return false;
    }


}
