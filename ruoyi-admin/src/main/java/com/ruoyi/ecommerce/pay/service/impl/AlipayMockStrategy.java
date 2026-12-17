package com.ruoyi.ecommerce.pay.service.impl;

import com.ruoyi.ecommerce.order.entity.Order;
import com.ruoyi.ecommerce.pay.service.PayStrategy;
import org.springframework.stereotype.Component;

/**
 * 模拟支付策略（本地演示用）
 * <p>
 * 当支付宝沙箱未配置时，/api/pay/{orderNo} 会返回一个可直接调用的模拟回调地址，
 * 调用它即可完成"支付成功 → 订单状态变为已支付"的完整演示。
 *
 * @author 胡灵玉
 */
@Component("alipayMockStrategy")
public class AlipayMockStrategy implements PayStrategy
{
    /** 支付方式标识 */
    public static final String PAY_TYPE = "alipay_mock";

    @Override
    public String payType()
    {
        return PAY_TYPE;
    }

    /**
     * 返回模拟支付的结果说明（含回调演示地址）
     */
    @Override
    public String createPay(Order order)
    {
        return "{\"mock\":true,\"orderNo\":\"" + order.getOrderNo()
                + "\",\"amount\":\"" + order.getPayAmount().toPlainString()
                + "\",\"notifyHint\":\"POST /api/alipay/notify 并带上 out_trade_no、trade_no、trade_status=TRADE_SUCCESS、total_amount 等参数\"}";
    }
}
