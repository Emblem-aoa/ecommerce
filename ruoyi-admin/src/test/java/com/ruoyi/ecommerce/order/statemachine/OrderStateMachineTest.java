package com.ruoyi.ecommerce.order.statemachine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ruoyi.ecommerce.exception.BizException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 订单状态机单元测试
 *
 * @author 胡灵玉
 */
public class OrderStateMachineTest
{
    @Test
    @DisplayName("合法流转：待支付 → 已支付")
    public void testPendingToPaid()
    {
        OrderStateMachine.assertTransit(OrderStatus.PENDING_PAY, OrderStatus.PAID);
    }

    @Test
    @DisplayName("合法流转：待支付 → 已取消")
    public void testPendingToCancelled()
    {
        OrderStateMachine.assertTransit(OrderStatus.PENDING_PAY, OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("合法流转：已支付 → 已发货")
    public void testPaidToShipped()
    {
        OrderStateMachine.assertTransit(OrderStatus.PAID, OrderStatus.SHIPPED);
    }

    @Test
    @DisplayName("合法流转：已发货 → 已完成")
    public void testShippedToCompleted()
    {
        OrderStateMachine.assertTransit(OrderStatus.SHIPPED, OrderStatus.COMPLETED);
    }

    @Test
    @DisplayName("非法流转：已取消 → 已支付")
    public void testCancelledToPaidIllegal()
    {
        BizException e = assertThrows(BizException.class,
                () -> OrderStateMachine.assertTransit(OrderStatus.CANCELLED, OrderStatus.PAID));
        assertEquals(409, e.getCode().intValue());
    }

    @Test
    @DisplayName("非法流转：已完成 → 已发货")
    public void testCompletedToShippedIllegal()
    {
        BizException e = assertThrows(BizException.class,
                () -> OrderStateMachine.assertTransit(OrderStatus.COMPLETED, OrderStatus.SHIPPED));
        assertEquals(409, e.getCode().intValue());
    }

    @Test
    @DisplayName("非法流转：待支付 → 已完成（跳过支付与发货）")
    public void testPendingToCompletedIllegal()
    {
        BizException e = assertThrows(BizException.class,
                () -> OrderStateMachine.assertTransit(OrderStatus.PENDING_PAY, OrderStatus.COMPLETED));
        assertEquals(409, e.getCode().intValue());
    }

    @Test
    @DisplayName("合法流转：已支付 → 已取消")
    public void testPaidToCancelled()
    {
        OrderStateMachine.assertTransit(OrderStatus.PAID, OrderStatus.CANCELLED);
    }
}
