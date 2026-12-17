package com.ruoyi.ecommerce.order.service;

/**
 * 下单幂等 Token 服务
 *
 * @author 胡灵玉
 */
public interface OrderTokenService
{
    /**
     * 生成下单令牌，写入 Redis：order:token:{token} -> userId，TTL 15 分钟
     *
     * @param userId 用户 ID
     * @return 令牌字符串
     */
    String generateToken(Long userId);

    /**
     * 原子「校验 + 删除」令牌（Lua GET + DEL）
     * 校验失败（不存在或已被删除）抛出 409「请勿重复提交」
     *
     * @param token  令牌
     * @param userId 用户 ID
     */
    void consumeToken(String token, Long userId);
}
