package com.ruoyi.ecommerce.order.service;

import com.ruoyi.ecommerce.cart.RedisKeys;
import com.ruoyi.ecommerce.order.mapper.ProductStockMapper;
import com.ruoyi.qcl.product.domain.Product;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

/**
 * Redis Lua 原子扣库存服务
 * <p>
 * 与 SQL CAS 方案对比：
 *  - SQL CAS：数据库原子更新（stock >= qty），强一致，但高并发下数据库压力大；
 *  - Redis Lua：Redis 单线程执行脚本，性能高，适合秒杀等超高并发，但需处理与数据库最终一致。
 * 本实验提供两种模式，通过 order.stock-mode = sql | lua 切换。
 *
 * @author 胡灵玉
 */
@Service
public class StockLuaService
{
    /** Lua 原子扣减：库存 >= qty 则扣减返回 1，否则返回 0 */
    private static final String DECR_LUA =
            "local v = redis.call('get', KEYS[1]); " +
            "if v then " +
            "  if tonumber(v) >= tonumber(ARGV[1]) then " +
            "    redis.call('decrby', KEYS[1], ARGV[1]); return 1; " +
            "  else return 0; end " +
            "end; " +
            "return -1";

    /** Lua 原子回加（补偿） */
    private static final String INCR_LUA =
            "local v = redis.call('get', KEYS[1]); " +
            "if v then redis.call('incrby', KEYS[1], ARGV[1]); end; " +
            "return 1";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ProductStockMapper productStockMapper;

    /**
     * 原子扣减库存
     *
     * @return true 扣减成功；false 库存不足
     */
    public boolean decrease(Long productId, int qty)
    {
        String key = RedisKeys.STOCK + productId;
        DefaultRedisScript<Long> script = new DefaultRedisScript<Long>(DECR_LUA, Long.class);
        Long r = stringRedisTemplate.execute(script, Collections.singletonList(key), String.valueOf(qty));
        if (r != null && r == -1L)
        {
            // 首次使用：从数据库初始化 Redis 库存
            Product p = productStockMapper.selectProductById(productId);
            long stock = (p == null || p.getStock() == null) ? 0 : p.getStock();
            stringRedisTemplate.opsForValue().setIfAbsent(key, String.valueOf(stock));
            r = stringRedisTemplate.execute(script, Collections.singletonList(key), String.valueOf(qty));
        }
        return r != null && r == 1L;
    }

    /**
     * 回滚补偿：Redis 库存回加
     */
    public void increase(Long productId, int qty)
    {
        String key = RedisKeys.STOCK + productId;
        DefaultRedisScript<Long> script = new DefaultRedisScript<Long>(INCR_LUA, Long.class);
        stringRedisTemplate.execute(script, Collections.singletonList(key), String.valueOf(qty));
    }
}
