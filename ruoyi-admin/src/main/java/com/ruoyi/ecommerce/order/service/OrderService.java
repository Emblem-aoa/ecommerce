package com.ruoyi.ecommerce.order.service;

import com.ruoyi.ecommerce.order.dto.OrderCreateDTO;
import com.ruoyi.ecommerce.order.vo.OrderVO;
import java.util.List;

/**
 * 订单 Service
 *
 * @author 胡灵玉
 */
public interface OrderService
{
    /**
     * 创建订单（事务内：校验库存 → 写主表 → 批量写明细 → CAS 扣库存；
     * 事务提交后再清购物车）
     *
     * @param userId 用户 ID
     * @param dto    下单请求（含幂等令牌）
     * @return 订单号
     */
    String createOrder(Long userId, OrderCreateDTO dto);

    /**
     * 查询我的订单列表
     */
    List<OrderVO> listMyOrders(Long userId);

    /**
     * 查询订单详情（只允许本人或管理员查看）
     */
    OrderVO getOrderDetail(Long userId, String orderNo);

    /**
     * 用户取消订单（状态机校验 + 数据库 CAS）；待支付取消时回滚库存
     */
    void cancelOrder(Long userId, String orderNo);

    /**
     * 后台发货（仅管理员）；待发货 → 已发货
     */
    void shipOrder(String orderNo);

    /**
     * 确认收货；已发货 → 已完成
     */
    void confirmReceive(Long userId, String orderNo);

    /**
     * 支付回调驱动的状态流转：待支付 → 已支付
     *
     * @return true 表示本次成功更新；false 表示状态已不是待支付（幂等）
     */
    boolean markPaid(String orderNo, String tradeNo, java.math.BigDecimal payAmount, String payType);
}
