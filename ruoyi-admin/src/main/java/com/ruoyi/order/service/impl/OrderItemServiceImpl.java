package com.ruoyi.order.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.order.domain.OrderMain;
import com.ruoyi.order.mapper.OrderItemMapper;
import com.ruoyi.order.domain.OrderItem;
import com.ruoyi.order.service.IOrderItemService;

/**
 * 订单明细Service业务层处理
 * 
 * @author zhituan
 * @date 2026-01-02
 */
@Service
public class OrderItemServiceImpl implements IOrderItemService 
{
    @Autowired
    private OrderItemMapper orderItemMapper;

    /**
     * 查询订单明细
     * 
     * @param itemId 订单明细主键
     * @return 订单明细
     */
    @Override
    public OrderItem selectOrderItemByItemId(Long itemId)
    {
        return orderItemMapper.selectOrderItemByItemId(itemId);
    }

    /**
     * 查询订单明细列表
     * 
     * @param orderItem 订单明细
     * @return 订单明细
     */
    @Override
    public List<OrderItem> selectOrderItemList(OrderItem orderItem)
    {
        return orderItemMapper.selectOrderItemList(orderItem);
    }

    /**
     * 新增订单明细
     * 
     * @param orderItem 订单明细
     * @return 结果
     */
    @Transactional
    @Override
    public int insertOrderItem(OrderItem orderItem)
    {
        orderItem.setCreateTime(DateUtils.getNowDate());
        int rows = orderItemMapper.insertOrderItem(orderItem);
        insertOrderMain(orderItem);
        return rows;
    }

    /**
     * 修改订单明细
     * 
     * @param orderItem 订单明细
     * @return 结果
     */
    @Transactional
    @Override
    public int updateOrderItem(OrderItem orderItem)
    {
        orderItemMapper.deleteOrderMainByOrderId(orderItem.getItemId());
        insertOrderMain(orderItem);
        return orderItemMapper.updateOrderItem(orderItem);
    }

    /**
     * 批量删除订单明细
     * 
     * @param itemIds 需要删除的订单明细主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteOrderItemByItemIds(Long[] itemIds)
    {
        orderItemMapper.deleteOrderMainByOrderIds(itemIds);
        return orderItemMapper.deleteOrderItemByItemIds(itemIds);
    }

    /**
     * 删除订单明细信息
     * 
     * @param itemId 订单明细主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteOrderItemByItemId(Long itemId)
    {
        orderItemMapper.deleteOrderMainByOrderId(itemId);
        return orderItemMapper.deleteOrderItemByItemId(itemId);
    }

    /**
     * 新增管理订单信息
     * 
     * @param orderItem 订单明细对象
     */
    public void insertOrderMain(OrderItem orderItem)
    {
        List<OrderMain> orderMainList = orderItem.getOrderMainList();
        Long itemId = orderItem.getItemId();
        if (StringUtils.isNotNull(orderMainList))
        {
            List<OrderMain> list = new ArrayList<OrderMain>();
            for (OrderMain orderMain : orderMainList)
            {
                orderMain.setOrderId(itemId);
                list.add(orderMain);
            }
            if (list.size() > 0)
            {
                orderItemMapper.batchOrderMain(list);
            }
        }
    }
}
