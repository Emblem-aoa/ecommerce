package com.ruoyi.ecommerce.interceptor;

import com.ruoyi.ecommerce.cart.RedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ecommerce.vo.Result;
import java.util.concurrent.TimeUnit;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 基于 Redis 的接口限流拦截器
 * <p>
 * 以客户端 IP 为维度计数，key = rate:{ip}，INCR 计数并在首次计数时设置 60 秒过期；
 * 超过阈值（100 次/分钟）返回 HTTP 429 与统一错误响应体。
 * <p>
 * 限流放在拦截器而不是散落在各个 Controller：统一入口、集中配置、可复用，
 * Controller 保持业务逻辑纯粹。
 *
 * @author 胡灵玉
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor
{
    /** 每分钟最大请求数 */
    private static final int MAX_PER_MINUTE = 100;

    /** 计数窗口（秒） */
    private static final long WINDOW_SECONDS = 60L;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception
    {
        String ip = resolveIp(request);
        String key = RedisKeys.RATE_LIMIT + ip;
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L)
        {
            stringRedisTemplate.expire(key, WINDOW_SECONDS, TimeUnit.SECONDS);
        }
        if (count != null && count > MAX_PER_MINUTE)
        {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(
                    Result.error(429, "请求过于频繁，请稍后再试")));
            return false;
        }
        return true;
    }

    private String resolveIp(HttpServletRequest request)
    {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.trim().isEmpty())
        {
            int idx = ip.indexOf(',');
            return idx > 0 ? ip.substring(0, idx).trim() : ip.trim();
        }
        return request.getRemoteAddr();
    }
}
