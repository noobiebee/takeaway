package com.example.takeaway.interceptor;

import com.example.takeaway.common.BaseContext;
import com.example.takeaway.common.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 商户端登录拦截器：用商户端密钥验签，验不过直接返回 401
 */
@Component
public class MerchantTokenInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public MerchantTokenInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求不带令牌，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("token");
        if (token == null) {
            token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
        }

        Claims claims = jwtUtil.parseMerchantToken(token);
        if (claims == null) {
            writeUnauthorized(response);
            return false;
        }

        BaseContext.setCurrentId(((Number) claims.get("id")).longValue());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.clear();
    }

    /**
     * HTTP 状态码保持 200，真正的未登录状态放在响应体 code 里，
     * 前端统一按 code 判断
     */
    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(200);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"msg\":\"登录已失效，请重新登录\",\"data\":null}");
    }
}
