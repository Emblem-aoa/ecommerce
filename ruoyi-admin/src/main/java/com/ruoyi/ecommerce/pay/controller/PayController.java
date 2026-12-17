package com.ruoyi.ecommerce.pay.controller;

import com.ruoyi.ecommerce.order.entity.Order;
import com.ruoyi.ecommerce.order.mapper.OrderMapper;
import com.ruoyi.ecommerce.order.statemachine.OrderStatus;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.pay.config.AlipayConfig;
import com.ruoyi.ecommerce.pay.service.PayCallbackService;
import com.ruoyi.ecommerce.pay.service.PayStrategy;
import com.ruoyi.ecommerce.pay.service.impl.AlipayMockStrategy;
import com.ruoyi.ecommerce.pay.service.impl.AlipayStrategy;
import com.ruoyi.ecommerce.util.CurrentUserUtil;
import com.ruoyi.ecommerce.vo.Result;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付控制器
 * <p>
 * POST /api/pay/{orderNo}        发起支付（登录用户）
 * POST /api/alipay/notify        支付宝异步回调（公开，需验签）
 * POST /api/pay/mock/{orderNo}   模拟支付回调（本地演示用）
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api")
public class PayController
{
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PayCallbackService payCallbackService;

    @Autowired
    private AlipayConfig alipayConfig;

    @Autowired
    private CurrentUserUtil currentUserUtil;

    @Autowired
    private AlipayStrategy alipayStrategy;

    @Autowired
    private AlipayMockStrategy alipayMockStrategy;

    /**
     * 发起支付：校验订单存在、状态为待支付且属于当前用户，返回支付表单 HTML 或模拟结果
     */
    @PostMapping("/pay/{orderNo}")
    public Result<String> pay(@PathVariable("orderNo") String orderNo)
    {
        Long userId = currentUserUtil.currentUserId();
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            throw new BizException(404, "订单不存在");
        }
        if (!order.getUserId().equals(userId))
        {
            throw new BizException(403, "无权支付该订单");
        }
        if (order.getStatus() == null || order.getStatus() != OrderStatus.PENDING_PAY.getCode())
        {
            throw new BizException(409, "订单状态不是待支付，无法发起支付");
        }

        PayStrategy strategy = alipayConfig.isSandboxEnabled()
                ? alipayStrategy : alipayMockStrategy;
        return Result.success(strategy.createPay(order));
    }

    /**
     * 支付宝异步回调（公开接口，需验签）
     */
    @PostMapping("/alipay/notify")
    public String alipayNotify(@RequestParam Map<String, String> params)
    {
        return payCallbackService.handleNotify(params);
    }

    /**
     * 模拟支付成功回调（本地演示用，不验签）
     * <p>
     * 直接以订单号发起模拟回调，走与支付宝回调相同的幂等与金额校验逻辑。
     */
    @PostMapping("/pay/mock/{orderNo}")
    public Result<String> mockPaid(@PathVariable("orderNo") String orderNo)
    {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            throw new BizException(404, "订单不存在");
        }
        Map<String, String> params = new java.util.HashMap<String, String>();
        params.put("out_trade_no", order.getOrderNo());
        params.put("trade_no", "MOCK" + System.currentTimeMillis());
        params.put("trade_status", "TRADE_SUCCESS");
        params.put("total_amount", order.getPayAmount().toPlainString());
        String r = payCallbackService.handleMockNotify(params);
        return Result.success("模拟回调结果：" + r, r);
    }
}
