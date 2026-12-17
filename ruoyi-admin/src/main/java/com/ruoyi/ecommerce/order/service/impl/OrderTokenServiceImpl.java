package com.ruoyi.ecommerce.order.service.impl;

import com.ruoyi.ecommerce.cart.RedisKeys;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.order.service.OrderTokenService;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

/**
 * 下单幂等 Token 服务实现
 * <p>
 * 令牌「校验 + 删除」用 Lua 原子执行，避免 GET 之后再 DEL 之间的竞态窗口（TOCTOU），
 * 保证同一令牌并发提交时只有一次能成功。
 *
 * @author 胡灵玉
 */
@Service
public class OrderTokenServiceImpl implements OrderTokenService
{
    /** GET + DEL 原子脚本：取出值并删除，返回原值 */
    private static final String CONSUME_LUA =
            "local v = redis.call('GET', KEYS[1]); " +
            "if v then redis.call('DEL', KEYS[1]); end; " +
            "return v";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /** 令牌有效期（毫秒），来自配置 order.idem-token-expire，默认 15 分钟 */
    @Value("${order.idem-token-expire:900000}")
    private long tokenExpireMs;

    @Override
    public String generateToken(Long userId)
    {
        String token = UUID.randomUUID().toString().replace("-", "");
        stringRedisTemplate.opsForValue().set(
                RedisKeys.ORDER_TOKEN + token,
                String.valueOf(userId),
                tokenExpireMs, TimeUnit.MILLISECONDS);
        return token;
    }

    @Override
    public void consumeToken(String token, Long userId)
    {
        if (token == null || token.trim().isEmpty())
        {
            throw new BizException(400, "下单令牌不能为空");
        }
        String key = RedisKeys.ORDER_TOKEN + token;
        DefaultRedisScript<String> script =
                new DefaultRedisScript<String>(CONSUME_LUA, String.class);
        String owner = stringRedisTemplate.execute(script, Collections.singletonList(key));
        if (owner == null || !owner.equals(String.valueOf(userId)))
        {
            // 令牌不存在、已过期、已被使用，或不属于当前用户
            throw new BizException(409, "请勿重复提交");
        }
    }
}
