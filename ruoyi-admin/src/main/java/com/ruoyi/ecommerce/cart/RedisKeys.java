package com.ruoyi.ecommerce.cart;

/**
 * Redis key 统一前缀常量
 * <p>
 * 实验三所有业务 Redis key 都集中定义在此，避免散落在各处导致冲突。
 *
 * @author 胡灵玉
 */
public final class RedisKeys
{
    private RedisKeys()
    {
    }

    /** 登录用户购物车：cart:{userId}，Hash，field=productId，value=数量 */
    public static final String CART = "cart:";

    /** 未登录用户临时购物车：cart:guest:{sessionId}，Hash */
    public static final String CART_GUEST = "cart:guest:";

    /** 购物车选中集合：cart:checked:{userId}，Set，存放被选中的 productId */
    public static final String CART_CHECKED = "cart:checked:";

    /** 未登录购物车选中集合：cart:checked:guest:{sessionId} */
    public static final String CART_CHECKED_GUEST = "cart:checked:guest:";

    /** 商品信息缓存：product:{id}，Value，TTL 1800s+随机 */
    public static final String PRODUCT_CACHE = "product:";

    /** 商品缓存空值标记（防缓存穿透），TTL 5 分钟 */
    public static final String PRODUCT_NULL = "product:null:";

    /** 商品缓存分布式锁：lock:product:{id} */
    public static final String LOCK_PRODUCT = "lock:product:";

    /** 下单幂等令牌：order:token:{token}，value=userId，TTL 15 分钟 */
    public static final String ORDER_TOKEN = "order:token:";

    /** 支付回调去重标记：pay:callback:{orderNo}:{tradeNo} */
    public static final String PAY_CALLBACK_DUP = "pay:callback:";

    /** 接口限流：rate:{ip}，INCR 计数，60 秒过期 */
    public static final String RATE_LIMIT = "rate:";

    /** 库存（Lua 模式）：stock:product:{id} */
    public static final String STOCK = "stock:product:";

    /** 订单超时关单集合（ZSet）：order:timeout，score=到期时间戳 */
    public static final String ORDER_TIMEOUT = "order:timeout";
}
