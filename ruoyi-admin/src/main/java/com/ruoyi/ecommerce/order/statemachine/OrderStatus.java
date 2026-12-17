package com.ruoyi.ecommerce.order.statemachine;

/**
 * 订单状态枚举
 * <p>
 * 状态机：待支付(0) → 已支付(1) → 已发货(2) → 已完成(3)
 * 任意可取消状态 → 已取消(4)
 *
 * @author 胡灵玉
 */
public enum OrderStatus
{
    /** 待支付 */
    PENDING_PAY(0, "待支付"),

    /** 已支付 */
    PAID(1, "已支付"),

    /** 已发货 */
    SHIPPED(2, "已发货"),

    /** 已完成 */
    COMPLETED(3, "已完成"),

    /** 已取消 */
    CANCELLED(4, "已取消");

    private final int code;
    private final String label;

    OrderStatus(int code, String label)
    {
        this.code = code;
        this.label = label;
    }

    public int getCode()
    {
        return code;
    }

    public String getLabel()
    {
        return label;
    }

    /** 根据状态码查找枚举 */
    public static OrderStatus of(Integer code)
    {
        if (code == null)
        {
            return null;
        }
        for (OrderStatus s : values())
        {
            if (s.code == code)
            {
                return s;
            }
        }
        return null;
    }
}
