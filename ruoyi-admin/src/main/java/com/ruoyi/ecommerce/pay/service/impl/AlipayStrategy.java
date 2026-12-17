package com.ruoyi.ecommerce.pay.service.impl;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.order.entity.Order;
import com.ruoyi.ecommerce.pay.config.AlipayConfig;
import com.ruoyi.ecommerce.pay.service.PayStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 支付宝沙箱支付策略
 *
 * @author 胡灵玉
 */
@Component("alipayStrategy")
public class AlipayStrategy implements PayStrategy
{
    /** 支付方式标识 */
    public static final String PAY_TYPE = "alipay";

    @Autowired
    private AlipayConfig alipayConfig;

    @Override
    public String payType()
    {
        return PAY_TYPE;
    }

    /**
     * 创建支付宝交易：构造 AlipayTradePagePayRequest（out_trade_no=订单号，total_amount=toPlainString）
     *
     * @return 支付表单 HTML
     */
    @Override
    public String createPay(Order order)
    {
        if (!alipayConfig.isSandboxEnabled()
                || alipayConfig.getMerchantPrivateKey() == null
                || alipayConfig.getMerchantPrivateKey().trim().isEmpty())
        {
            throw new BizException(400, "支付宝沙箱未配置，请先填写 alipay 配置或使用模拟支付");
        }
        try
        {
            AlipayClient client = new DefaultAlipayClient(
                    alipayConfig.getGatewayUrl(),
                    alipayConfig.getAppId(),
                    alipayConfig.getMerchantPrivateKey(),
                    "json", "utf-8", alipayConfig.getAlipayPublicKey(), "RSA2");

            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setReturnUrl(alipayConfig.getReturnUrl());
            request.setNotifyUrl(alipayConfig.getNotifyUrl());

            String subject = "电商订单-" + order.getOrderNo();
            String bizContent = "{"
                    + "\"out_trade_no\":\"" + order.getOrderNo() + "\","
                    + "\"product_code\":\"FAST_INSTANT_TRADE_PAY\","
                    + "\"total_amount\":\"" + order.getPayAmount().toPlainString() + "\","
                    + "\"subject\":\"" + subject + "\""
                    + "}";
            request.setBizContent(bizContent);
            return client.pageExecute(request).getBody();
        }
        catch (Exception e)
        {
            throw new BizException(500, "创建支付宝支付失败：" + e.getMessage());
        }
    }
}
