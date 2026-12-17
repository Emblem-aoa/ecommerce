package com.ruoyi.ecommerce.cart.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ecommerce.cart.RedisKeys;
import com.ruoyi.ecommerce.order.mapper.ProductStockMapper;
import com.ruoyi.qcl.product.domain.Product;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 商品信息缓存服务（Cache-Aside 模式）
 * <p>
 * 1) 先查缓存，未命中查库，命中后回写（TTL 1800 + 0~600 秒随机，避免同时失效）；
 * 2) 不存在的商品写入空值标记（TTL 5 分钟）防止缓存穿透；
 * 3) 热点商品用 SET NX 分布式锁 + 双重检查防止缓存击穿。
 *
 * @author 胡灵玉
 */
@Service
public class ProductCacheService
{
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ProductStockMapper productStockMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取商品信息（优先缓存）
     */
    public Product getProduct(Long id)
    {
        if (id == null)
        {
            return null;
        }
        String cacheKey = RedisKeys.PRODUCT_CACHE + id;
        String nullKey = RedisKeys.PRODUCT_NULL + id;

        // 空值缓存：直接返回 null，避免穿透到数据库
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(nullKey)))
        {
            return null;
        }

        // 1. 查缓存
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null)
        {
            return parse(cached);
        }

        // 2. 未命中：SET NX 分布式锁（10 秒过期）
        String lockKey = RedisKeys.LOCK_PRODUCT + id;
        Boolean locked = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(locked))
        {
            try
            {
                // 双重检查
                cached = stringRedisTemplate.opsForValue().get(cacheKey);
                if (cached != null)
                {
                    return parse(cached);
                }
                Product product = productStockMapper.selectProductById(id);
                if (product == null)
                {
                    // 缓存空值，TTL 5 分钟，防穿透
                    stringRedisTemplate.opsForValue().set(nullKey, "NULL", 5, TimeUnit.MINUTES);
                    return null;
                }
                // 缓存有效值，TTL 1800 + 随机 0~600 秒
                long ttl = 1800L + ThreadLocalRandom.current().nextInt(601);
                try
                {
                    stringRedisTemplate.opsForValue()
                            .set(cacheKey, objectMapper.writeValueAsString(product), ttl, TimeUnit.SECONDS);
                }
                catch (Exception ignore)
                {
                }
                return product;
            }
            finally
            {
                stringRedisTemplate.delete(lockKey);
            }
        }

        // 3. 未抢到锁：直接查库兜底（避免请求一直等待）
        Product product = productStockMapper.selectProductById(id);
        if (product == null)
        {
            stringRedisTemplate.opsForValue().set(nullKey, "NULL", 5, TimeUnit.MINUTES);
        }
        return product;
    }

    private Product parse(String json)
    {
        try
        {
            return objectMapper.readValue(json, Product.class);
        }
        catch (Exception e)
        {
            return null;
        }
    }
}
