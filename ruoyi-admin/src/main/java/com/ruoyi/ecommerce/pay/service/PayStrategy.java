package com.ruoyi.ecommerce.pay.service;

import com.ruoyi.ecommerce.order.entity.Order;

/**
 * 支付策略接口（体现开闭原则：可扩展支付宝 / 模拟支付 / 余额支付等）
 *
 * @author 胡灵玉
 */
public interface PayStrategy
{
    /** 支付方式标识 */
    String payType();

    /**
     * 发起支付，返回支付表单 HTML（支付宝）或跳转链接/结果
     *
     * @param order 待支付订单
     * @return 支付表单 HTML 或模拟支付结果
     */
    String createPay(Order order);
}
