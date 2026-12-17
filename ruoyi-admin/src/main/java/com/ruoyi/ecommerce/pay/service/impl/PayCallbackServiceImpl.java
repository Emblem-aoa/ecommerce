package com.ruoyi.ecommerce.pay.service.impl;

import com.alipay.api.internal.util.AlipaySignature;
import com.ruoyi.ecommerce.cart.RedisKeys;
import com.ruoyi.ecommerce.order.entity.Order;
import com.ruoyi.ecommerce.order.mapper.OrderMapper;
import com.ruoyi.ecommerce.order.service.OrderService;
import com.ruoyi.ecommerce.pay.config.AlipayConfig;
import com.ruoyi.ecommerce.pay.service.PayCallbackService;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 支付回调处理 Service 实现
 * <p>
 * 处理顺序：先留痕（独立事务 REQUIRES_NEW 写回调日志）→ 验签 → Redis 去重标记
 * → 金额校验 → 订单状态 CAS 更新 → 更新日志处理结果。
 * <p>
 * 幂等：同一笔交易重复回调时，回调记录表去重、订单状态 CAS、Redis 去重标记三层防护，
 * 不会重复改单。
 *
 * @author 胡灵玉
 */
@Service
public class PayCallbackServiceImpl implements PayCallbackService
{
    private static final Logger log = LoggerFactory.getLogger(PayCallbackServiceImpl.class);

    @Autowired
    private AlipayConfig alipayConfig;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderService orderService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private com.ruoyi.ecommerce.pay.service.PayCallbackLogService callbackLogService;

    /**
     * 处理支付宝异步回调（真实沙箱）
     */
    @Override
    public String handleNotify(Map<String, String> params)
    {
        // 1. 先留痕：独立事务记录回调（验签之前落库）
        Long logId = callbackLogService.saveLog(params);

        // 2. 验签：rsaCheckV1 会就地删除 sign/sign_type，这里传入副本
        Map<String, String> verifyParams = new HashMap<String, String>(params);
        boolean signOk;
        try
        {
            signOk = AlipaySignature.rsaCheckV1(
                    verifyParams,
                    alipayConfig.getAlipayPublicKey(),
                    "utf-8", "RSA2");
        }
        catch (Exception e)
        {
            log.warn("支付宝回调验签异常：{}", e.getMessage());
            callbackLogService.updateLog(logId, 2, "验签异常：" + e.getMessage());
            return "failure";
        }
        if (!signOk)
        {
            log.warn("支付宝回调验签失败");
            callbackLogService.updateLog(logId, 2, "验签失败");
            return "failure";
        }

        String result = processPaid(params, logId, "alipay");
        return "SUCCESS".equals(result) || "REPEAT".equals(result) ? "success" : "failure";
    }

    /**
     * 模拟支付回调（本地演示用，跳过验签，走同样的幂等与金额校验）
     */
    @Override
    public String handleMockNotify(Map<String, String> params)
    {
        Long logId = callbackLogService.saveLog(params);
        return processPaid(params, logId, "alipay_mock");
    }

    /**
     * 回调核心处理：去重 → 金额校验 → 状态流转 → 更新日志
     */
    private String processPaid(Map<String, String> params, Long logId, String payType)
    {
        String orderNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String tradeStatus = params.get("trade_status");
        String amountStr = params.get("total_amount");

        if (orderNo == null || tradeNo == null)
        {
            callbackLogService.updateLog(logId, 2, "缺少订单号或交易号");
            return "failure";
        }

        // 2. Redis 去重标记（第三层幂等）：同一 orderNo+tradeNo 只处理一次
        String dupKey = RedisKeys.PAY_CALLBACK_DUP + orderNo + ":" + tradeNo;
        Boolean firstSet = stringRedisTemplate.opsForValue()
                .setIfAbsent(dupKey, "1", 24, TimeUnit.HOURS);
        if (Boolean.FALSE.equals(firstSet))
        {
            // 已处理过：幂等返回，不改单
            callbackLogService.updateLog(logId, 2, "重复回调，已忽略");
            return "REPEAT";
        }

        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            callbackLogService.updateLog(logId, 2, "订单不存在");
            stringRedisTemplate.delete(dupKey);
            return "failure";
        }

        // 3. 金额校验：回调金额必须与订单应付金额一致（compareTo）
        BigDecimal amount;
        try
        {
            amount = new BigDecimal(amountStr);
        }
        catch (Exception e)
        {
            callbackLogService.updateLog(logId, 2, "金额格式错误");
            stringRedisTemplate.delete(dupKey);
            return "failure";
        }
        if (order.getPayAmount() == null || amount.compareTo(order.getPayAmount()) != 0)
        {
            log.error("回调金额不一致，订单 {} 应付 {}，实回调 {}", orderNo,
                    order.getPayAmount() == null ? "null" : order.getPayAmount().toPlainString(),
                    amount.toPlainString());
            callbackLogService.updateLog(logId, 2, "回调金额与订单应付金额不一致");
            stringRedisTemplate.delete(dupKey);
            return "failure";
        }

        // 4. 校验交易状态
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus))
        {
            callbackLogService.updateLog(logId, 2, "交易状态非成功：" + tradeStatus);
            stringRedisTemplate.delete(dupKey);
            return "failure";
        }

        // 5. 订单状态 CAS：只有待支付才更新（第二层幂等）
        boolean updated = orderService.markPaid(orderNo, tradeNo, amount, payType);
        if (!updated)
        {
            // 订单已不是待支付（已处理或已取消）
            callbackLogService.updateLog(logId, 2, "订单已非待支付状态，幂等忽略");
            stringRedisTemplate.delete(dupKey);
            return "REPEAT";
        }

        callbackLogService.updateLog(logId, 1, null);
        return "SUCCESS";
    }


}
