package com.ruoyi.ecommerce.config;

import com.ruoyi.ecommerce.interceptor.RateLimitInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 实验三 Web MVC 配置：注册限流拦截器
 * <p>
 * 拦截范围限定在下单、支付、订单状态流转等写接口上。
 *
 * @author 胡灵玉
 */
@Configuration
public class EcommerceWebConfig implements WebMvcConfigurer
{
    @Autowired
    private RateLimitInterceptor rateLimitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns(
                        "/api/order",
                        "/api/order/**",
                        "/api/pay/**",
                        "/api/cart",
                        "/api/cart/**"
                );
    }
}
