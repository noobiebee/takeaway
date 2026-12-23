package com.example.takeaway.config;

import com.example.takeaway.interceptor.MerchantTokenInterceptor;
import com.example.takeaway.interceptor.UserTokenInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 层配置：注册登录拦截器、注册 BCrypt 密码加密器
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final MerchantTokenInterceptor merchantTokenInterceptor;
    private final UserTokenInterceptor userTokenInterceptor;

    public WebMvcConfig(MerchantTokenInterceptor merchantTokenInterceptor,
                        UserTokenInterceptor userTokenInterceptor) {
        this.merchantTokenInterceptor = merchantTokenInterceptor;
        this.userTokenInterceptor = userTokenInterceptor;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 商户端：注册和登录公开，其余接口必须带商户端令牌
        registry.addInterceptor(merchantTokenInterceptor)
                .addPathPatterns("/api/merchant/**")
                .excludePathPatterns("/api/merchant/register", "/api/merchant/login");

        // 用户端：注册、登录、发送短信验证码公开，其余接口必须带用户端令牌
        registry.addInterceptor(userTokenInterceptor)
                .addPathPatterns("/api/user/**")
                .excludePathPatterns("/api/user/register", "/api/user/login",
                        "/api/user/sms-code", "/api/user/login-sms");
    }
}
