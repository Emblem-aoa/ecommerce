package com.ruoyi.ecommerce.order.service.impl;

import com.ruoyi.ecommerce.cart.service.CartService;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.order.dto.OrderCreateDTO;
import com.ruoyi.ecommerce.order.entity.Order;
import com.ruoyi.ecommerce.order.entity.OrderItem;
import com.ruoyi.ecommerce.order.mapper.EcommerceOrderItemMapper;
import com.ruoyi.ecommerce.order.mapper.OrderMapper;
import com.ruoyi.ecommerce.order.mapper.ProductStockMapper;
import com.ruoyi.ecommerce.order.service.OrderService;
import com.ruoyi.ecommerce.order.service.OrderTokenService;
import com.ruoyi.ecommerce.order.service.StockLuaService;
import com.ruoyi.ecommerce.order.statemachine.OrderStateMachine;
import com.ruoyi.ecommerce.order.statemachine.OrderStatus;
import com.ruoyi.ecommerce.order.util.SnowflakeIdGenerator;
import com.ruoyi.ecommerce.order.vo.OrderVO;
import com.ruoyi.qcl.product.domain.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 订单 Service 实现
 * <p>
 * 下单在单个数据库事务内完成；库存扣减使用 SQL CAS（stock >= qty）防超卖；
 * Redis 副作用（清购物车）放到事务提交之后（afterCommit）执行。
 *
 * @author 胡灵玉
 */
@Service
public class OrderServiceImpl implements OrderService
{
    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private EcommerceOrderItemMapper orderItemMapper;

    @Autowired
    private ProductStockMapper productStockMapper;

    @Autowired
    private OrderTokenService orderTokenService;

    @Autowired
    private CartService cartService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private StockLuaService stockLuaService;

    /** 库存扣减模式：sql 或 lua，来自配置 order.stock-mode */
    @Value("${order.stock-mode:sql}")
    private String stockMode;

    /**
     * 创建订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, OrderCreateDTO dto)
    {
        // 1. 校验并原子消费幂等令牌（失败抛 409）
        orderTokenService.consumeToken(dto.getToken(), userId);

        List<Long> productIds = dto.getProductIds();
        if (productIds == null || productIds.isEmpty())
        {
            throw new BizException(400, "请选择要下单的商品");
        }

        // 2. 读取购物车数量 + 校验商品与库存，组装订单明细
        List<OrderItem> items = new ArrayList<OrderItem>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        String orderNo = snowflakeIdGenerator.nextOrderNo();

        for (Long productId : productIds)
        {
            int qty = cartService.getCartQty(userId, productId);
            if (qty <= 0)
            {
                throw new BizException(400, "购物车中没有该商品：" + productId);
            }
            Product product = productStockMapper.selectProductById(productId);
            if (product == null || product.getStatus() == null || product.getStatus() != 1)
            {
                throw new BizException(404, "商品不存在或已下架：" + productId);
            }
            if (product.getStock() == null || product.getStock() < qty)
            {
                throw new BizException(409, "库存不足：" + product.getName());
            }

            BigDecimal price = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
            BigDecimal subtotal = price.multiply(new BigDecimal(qty));

            OrderItem item = new OrderItem();
            item.setOrderNo(orderNo);
            item.setProductId(productId);
            item.setProductName(product.getName());
            item.setProductPrice(price);
            item.setQuantity(qty);
            item.setTotalPrice(subtotal);
            items.add(item);
            totalAmount = totalAmount.add(subtotal);
        }

        // 3. 写入订单主表
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setPayType(null);
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        orderMapper.insert(order);

        // 4. 批量写入订单明细
        for (OrderItem item : items)
        {
            item.setOrderId(order.getId());
        }
        orderItemMapper.insertBatch(items);

        // 5. 库存扣减防超卖
        boolean useLua = "lua".equalsIgnoreCase(stockMode);
        for (OrderItem item : items)
        {
            if (useLua)
            {
                // Redis Lua 原子扣减（防超卖）；失败立即抛异常
                boolean ok = stockLuaService.decrease(item.getProductId(), item.getQuantity());
                if (!ok)
                {
                    throw new BizException(409, "库存不足，下单失败：" + item.getProductName());
                }
                // 同时写回数据库（Lua 模式：Redis 作为并发闸门，DB 保持最终一致）
                int affected = productStockMapper.decreaseStockCas(item.getProductId(), item.getQuantity());
                if (affected == 0)
                {
                    stockLuaService.increase(item.getProductId(), item.getQuantity());
                    throw new BizException(409, "库存不足，下单失败：" + item.getProductName());
                }
            }
            else
            {
                // SQL CAS 扣减：只有 stock >= qty 才更新，失败立即抛异常回滚
                int affected = productStockMapper.decreaseStockCas(item.getProductId(), item.getQuantity());
                if (affected == 0)
                {
                    throw new BizException(409, "库存不足，下单失败：" + item.getProductName());
                }
            }
        }
        // Lua 模式下事务回滚时，补偿回加 Redis 库存
        if (useLua && TransactionSynchronizationManager.isSynchronizationActive())
        {
            final List<OrderItem> luaItems = new ArrayList<OrderItem>(items);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization()
            {
                @Override
                public void afterCompletion(int status)
                {
                    if (status != STATUS_COMMITTED)
                    {
                        for (OrderItem it : luaItems)
                        {
                            try { stockLuaService.increase(it.getProductId(), it.getQuantity()); } catch (Exception ignore) { }
                        }
                    }
                }
            });
        }

        // 6. Redis 副作用（清购物车）放到事务提交之后执行
        final List<Long> orderedIds = new ArrayList<Long>(productIds);
        if (TransactionSynchronizationManager.isSynchronizationActive())
        {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization()
                    {
                        @Override
                        public void afterCommit()
                        {
                            try
                            {
                                cartService.removeOrderedItems(userId, orderedIds);
                            }
                            catch (Exception e)
                            {
                                log.warn("事务提交后清理购物车失败：{}", e.getMessage());
                            }
                        }
                    });
        }
        else
        {
            cartService.removeOrderedItems(userId, orderedIds);
        }

        return orderNo;
    }

    @Override
    public List<OrderVO> listMyOrders(Long userId)
    {
        List<Order> orders = orderMapper.selectByUserId(userId);
        List<OrderVO> result = new ArrayList<OrderVO>();
        for (Order o : orders)
        {
            result.add(toVO(o, orderItemMapper.selectByOrderNo(o.getOrderNo())));
        }
        return result;
    }

    @Override
    public OrderVO getOrderDetail(Long userId, String orderNo)
    {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            throw new BizException(404, "订单不存在");
        }
        if (!order.getUserId().equals(userId))
        {
            throw new BizException(403, "无权查看该订单");
        }
        return toVO(order, orderItemMapper.selectByOrderNo(orderNo));
    }

    /**
     * 取消订单：状态机校验 + 数据库 CAS；待支付取消时回滚库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, String orderNo)
    {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            throw new BizException(404, "订单不存在");
        }
        if (!order.getUserId().equals(userId))
        {
            throw new BizException(403, "无权操作该订单");
        }
        OrderStatus from = OrderStatus.of(order.getStatus());
        OrderStateMachine.assertTransit(from, OrderStatus.CANCELLED);

        int affected = orderMapper.updateStatusCas(orderNo,
                from.getCode(), OrderStatus.CANCELLED.getCode());
        if (affected == 0)
        {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }

        // 待支付 / 已支付订单取消：库存回滚（支付的场景按退款处理）
        if (from == OrderStatus.PENDING_PAY || from == OrderStatus.PAID)
        {
            List<OrderItem> items = orderItemMapper.selectByOrderNo(orderNo);
            for (OrderItem item : items)
            {
                productStockMapper.increaseStock(item.getProductId(), item.getQuantity());
            }
        }
    }

    /**
     * 后台发货：已支付 → 已发货
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shipOrder(String orderNo)
    {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            throw new BizException(404, "订单不存在");
        }
        OrderStatus from = OrderStatus.of(order.getStatus());
        OrderStateMachine.assertTransit(from, OrderStatus.SHIPPED);

        int affected = orderMapper.updateStatusCas(orderNo,
                from.getCode(), OrderStatus.SHIPPED.getCode());
        if (affected == 0)
        {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
    }

    /**
     * 确认收货：已发货 → 已完成
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long userId, String orderNo)
    {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null)
        {
            throw new BizException(404, "订单不存在");
        }
        if (!order.getUserId().equals(userId))
        {
            throw new BizException(403, "无权操作该订单");
        }
        OrderStatus from = OrderStatus.of(order.getStatus());
        OrderStateMachine.assertTransit(from, OrderStatus.COMPLETED);

        int affected = orderMapper.updateStatusCas(orderNo,
                from.getCode(), OrderStatus.COMPLETED.getCode());
        if (affected == 0)
        {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
    }

    /**
     * 支付回调驱动：待支付 → 已支付（CAS）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markPaid(String orderNo, String tradeNo, BigDecimal payAmount, String payType)
    {
        int affected = orderMapper.markPaidCas(orderNo,
                OrderStatus.PENDING_PAY.getCode(),
                OrderStatus.PAID.getCode(),
                tradeNo, payAmount, payType);
        return affected > 0;
    }

    private OrderVO toVO(Order o, List<OrderItem> items)
    {
        OrderVO vo = new OrderVO();
        vo.setOrderNo(o.getOrderNo());
        vo.setStatus(o.getStatus());
        OrderStatus st = OrderStatus.of(o.getStatus());
        vo.setStatusLabel(st == null ? "" : st.getLabel());
        vo.setTotalAmount(o.getTotalAmount());
        vo.setPayAmount(o.getPayAmount());
        vo.setPayType(o.getPayType());
        vo.setPayTime(o.getPayTime());
        vo.setTradeNo(o.getTradeNo());
        vo.setReceiverName(o.getReceiverName());
        vo.setReceiverPhone(o.getReceiverPhone());
        vo.setReceiverAddress(o.getReceiverAddress());
        vo.setCreatedAt(o.getCreatedAt());
        vo.setItems(items);
        return vo;
    }
}
