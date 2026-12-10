package com.ruoyi.order.mapper;

import java.util.List;
import com.ruoyi.order.domain.OrderItem;
import com.ruoyi.order.domain.OrderMain;

/**
 * 订单明细Mapper接口
 * 
 * @author zhituan
 * @date 2026-01-02
 */
public interface OrderItemMapper 
{
    /**
     * 查询订单明细
     * 
     * @param itemId 订单明细主键
     * @return 订单明细
     */
    public OrderItem selectOrderItemByItemId(Long itemId);

    /**
     * 查询订单明细列表
     * 
     * @param orderItem 订单明细
     * @return 订单明细集合
     */
    public List<OrderItem> selectOrderItemList(OrderItem orderItem);

    /**
     * 新增订单明细
     * 
     * @param orderItem 订单明细
     * @return 结果
     */
    public int insertOrderItem(OrderItem orderItem);

    /**
     * 修改订单明细
     * 
     * @param orderItem 订单明细
     * @return 结果
     */
    public int updateOrderItem(OrderItem orderItem);

    /**
     * 删除订单明细
     * 
     * @param itemId 订单明细主键
     * @return 结果
     */
    public int deleteOrderItemByItemId(Long itemId);

    /**
     * 批量删除订单明细
     * 
     * @param itemIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteOrderItemByItemIds(Long[] itemIds);

    /**
     * 批量删除管理订单
     * 
     * @param itemIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteOrderMainByOrderIds(Long[] itemIds);
    
    /**
     * 批量新增管理订单
     * 
     * @param orderMainList 管理订单列表
     * @return 结果
     */
    public int batchOrderMain(List<OrderMain> orderMainList);
    

    /**
     * 通过订单明细主键删除管理订单信息
     * 
     * @param itemId 订单明细ID
     * @return 结果
     */
    public int deleteOrderMainByOrderId(Long itemId);
}
