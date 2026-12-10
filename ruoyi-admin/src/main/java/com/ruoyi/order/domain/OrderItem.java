package com.ruoyi.order.domain;

import java.util.List;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 订单明细对象 order_item
 * 
 * @author zhituan
 * @date 2026-01-02
 */
public class OrderItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long itemId;

    /** 订单ID */
    @Excel(name = "订单ID")
    private Long orderId;

    /** 客户ID */
    @Excel(name = "客户ID")
    private Long customerId;

    /** 购买数量 */
    @Excel(name = "购买数量")
    private Long buyQuantity;

    /** 管理订单信息 */
    private List<OrderMain> orderMainList;

    public void setItemId(Long itemId) 
    {
        this.itemId = itemId;
    }

    public Long getItemId() 
    {
        return itemId;
    }

    public void setOrderId(Long orderId) 
    {
        this.orderId = orderId;
    }

    public Long getOrderId() 
    {
        return orderId;
    }

    public void setCustomerId(Long customerId) 
    {
        this.customerId = customerId;
    }

    public Long getCustomerId() 
    {
        return customerId;
    }

    public void setBuyQuantity(Long buyQuantity) 
    {
        this.buyQuantity = buyQuantity;
    }

    public Long getBuyQuantity() 
    {
        return buyQuantity;
    }

    public List<OrderMain> getOrderMainList()
    {
        return orderMainList;
    }

    public void setOrderMainList(List<OrderMain> orderMainList)
    {
        this.orderMainList = orderMainList;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("itemId", getItemId())
            .append("orderId", getOrderId())
            .append("customerId", getCustomerId())
            .append("buyQuantity", getBuyQuantity())
            .append("createTime", getCreateTime())
            .append("orderMainList", getOrderMainList())
            .toString();
    }
}
