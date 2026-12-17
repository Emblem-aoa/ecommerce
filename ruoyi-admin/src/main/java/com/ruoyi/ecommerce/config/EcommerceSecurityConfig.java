package com.ruoyi.ecommerce.config;

import com.ruoyi.ecommerce.filter.JwtAuthFilter;
import com.ruoyi.ecommerce.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 实验二：用户安全认证与权限控制 —— 独立安全配置
 * <p>
 * 与 RuoYi 原有 SecurityConfig 共存：
 * 本配置使用 @Order(1)，优先级高于 RuoYi 的过滤器链（未标注 @Order，默认最低），
 * 并通过 antMatcher("/api/**") 把本链的生效范围限定在 /api/** 开头的请求。
 * 因此 RuoYi 自身的 /login、/captchaImage、/qcl/** 等接口完全不受影响。
 * <p>
 * 权限规则：
 *   /api/auth/**  公开（注册、登录）
 *   /api/admin/** 仅 ROLE_ADMIN
 *   /api/**       需登录认证
 *
 * @author 胡灵玉
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Order(1)
public class EcommerceSecurityConfig
{
    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 实验二的过滤器链，仅拦截 /api/**
     * <p>
     * antMatcher("/api/**") 表示：只有 /api/** 的请求才进入本链，
     * 其余请求直接跳过本链，由 RuoYi 的默认过滤器链处理。
     */
    @Bean
    public SecurityFilterChain ecommerceFilterChain(HttpSecurity http) throws Exception
    {
        http
            // 仅接管 /api/** 开头的请求
            .antMatcher("/api/**")
            // 前后端分离、基于 Token，无需 CSRF
            .csrf(csrf -> csrf.disable())
            // 禁用 session，采用无状态认证
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 未认证返回 401 JSON，而不是重定向到 RuoYi 的登录页
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) ->
                        writeJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                                Result.error(401, "未登录或登录已失效，请先获取 Token")))
                // 已认证但权限不足（如 USER 访问 /api/admin/**）返回 403 JSON
                .accessDeniedHandler((request, response, accessDeniedException) ->
                        writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                                Result.error(403, "权限不足，该操作需要管理员权限")))
            )
            // URL 级权限控制：规则按从上到下的顺序匹配，先匹配先生效
            .authorizeRequests(requests -> requests
                // 注册、登录放行
                .antMatchers("/api/auth/**").permitAll()
                // 实验三：支付宝异步回调公开（需验签，支付宝服务器无 JWT）
                .antMatchers("/api/alipay/notify").permitAll()
                // 实验三：模拟支付回调公开（本地演示用）
                .antMatchers("/api/pay/mock/**").permitAll()
                // 实验三：未登录临时购物车（Cookie 标识）
                .antMatchers("/api/guest/**").permitAll()
                // 后台管理接口仅 ADMIN 可访问
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                // 其余 /api/** 需登录认证
                .antMatchers("/api/**").authenticated()
                // 理论上不会走到这里（本链只处理 /api/**），兜底放行
                .anyRequest().permitAll()
            )
            // 自定义 JWT 过滤器插入到用户名密码认证过滤器之前
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 输出统一 JSON 结果
     */
    private void writeJson(HttpServletResponse response, int status, Result<?> body) throws java.io.IOException
    {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
