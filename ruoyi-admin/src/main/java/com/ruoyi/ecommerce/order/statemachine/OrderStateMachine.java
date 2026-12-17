package com.ruoyi.ecommerce.order.statemachine;

import com.ruoyi.ecommerce.exception.BizException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

/**
 * 订单状态机
 * <p>
 * 使用显式转移表（Map<状态, EnumSet<可达状态>>）定义合法流转：
 * <pre>
 *  待支付(0) → 已支付(1)、已取消(4)
 *  已支付(1) → 已发货(2)、已取消(4)
 *  已发货(2) → 已完成(3)
 *  已完成(3) → 无（终态）
 *  已取消(4) → 无（终态）
 * </pre>
 * 非法流转统一抛出 409 业务异常。
 *
 * @author 胡灵玉
 */
public final class OrderStateMachine
{
    /** 显式转移表 */
    private static final Map<OrderStatus, EnumSet<OrderStatus>> TRANSITIONS =
            new EnumMap<OrderStatus, EnumSet<OrderStatus>>(OrderStatus.class);

    static
    {
        TRANSITIONS.put(OrderStatus.PENDING_PAY,
                EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED));
        TRANSITIONS.put(OrderStatus.PAID,
                EnumSet.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED));
        TRANSITIONS.put(OrderStatus.SHIPPED,
                EnumSet.of(OrderStatus.COMPLETED));
        TRANSITIONS.put(OrderStatus.COMPLETED,
                EnumSet.noneOf(OrderStatus.class));
        TRANSITIONS.put(OrderStatus.CANCELLED,
                EnumSet.noneOf(OrderStatus.class));
    }

    private OrderStateMachine()
    {
    }

    /**
     * 校验状态流转是否合法
     *
     * @param from 原状态
     * @param to   目标状态
     * @throws BizException 非法流转抛出 409
     */
    public static void assertTransit(OrderStatus from, OrderStatus to)
    {
        if (from == null || to == null)
        {
            throw new BizException(400, "订单状态不合法");
        }
        EnumSet<OrderStatus> allowed = TRANSITIONS.get(from);
        if (allowed == null || !allowed.contains(to))
        {
            throw new BizException(409,
                    "非法的状态流转：" + from.getLabel() + " → " + to.getLabel());
        }
    }

    /**
     * 判断某状态是否可取消
     */
    public static boolean canCancel(OrderStatus status)
    {
        return status == OrderStatus.PENDING_PAY || status == OrderStatus.PAID;
    }
}
