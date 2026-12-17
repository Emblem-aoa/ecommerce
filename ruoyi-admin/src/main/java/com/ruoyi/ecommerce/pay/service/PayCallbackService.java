package com.ruoyi.ecommerce.pay.service;

import java.util.Map;

/**
 * 支付回调处理 Service
 *
 * @author 胡灵玉
 */
public interface PayCallbackService
{
    /**
     * 处理支付宝异步回调
     * <p>
     * 三层幂等防护：回调记录表去重 + 订单状态 CAS + Redis 去重标记；
     * 金额校验：回调金额必须与订单应付金额一致；
     * 验签失败直接返回 "failure"。
     *
     * @param params 回调参数
     * @return "success" 或 "failure"
     */
    String handleNotify(Map<String, String> params);

    /**
     * 模拟支付回调（本地演示用，跳过验签，走同样的幂等与金额校验逻辑）
     *
     * @param params 回调参数
     * @return 处理结果说明
     */
    String handleMockNotify(Map<String, String> params);
}
