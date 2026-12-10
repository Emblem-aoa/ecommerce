package com.ruoyi.order.mapper;

import java.util.List;
import com.ruoyi.order.domain.OrderMain;

/**
 * 管理订单Mapper接口
 * 
 * @author zhituan
 * @date 2026-01-02
 */
public interface OrderMainMapper 
{
    /**
     * 查询管理订单
     * 
     * @param orderId 管理订单主键
     * @return 管理订单
     */
    public OrderMain selectOrderMainByOrderId(Long orderId);

    /**
     * 查询管理订单列表
     * 
     * @param orderMain 管理订单
     * @return 管理订单集合
     */
    public List<OrderMain> selectOrderMainList(OrderMain orderMain);

    /**
     * 新增管理订单
     * 
     * @param orderMain 管理订单
     * @return 结果
     */
    public int insertOrderMain(OrderMain orderMain);

    /**
     * 修改管理订单
     * 
     * @param orderMain 管理订单
     * @return 结果
     */
    public int updateOrderMain(OrderMain orderMain);

    /**
     * 删除管理订单
     * 
     * @param orderId 管理订单主键
     * @return 结果
     */
    public int deleteOrderMainByOrderId(Long orderId);

    /**
     * 批量删除管理订单
     * 
     * @param orderIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteOrderMainByOrderIds(Long[] orderIds);
}
