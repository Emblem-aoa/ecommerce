package com.ruoyi.order.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.order.mapper.OrderMainMapper;
import com.ruoyi.order.domain.OrderMain;
import com.ruoyi.order.service.IOrderMainService;

/**
 * 管理订单Service业务层处理
 * 
 * @author zhituan
 * @date 2026-01-02
 */
@Service
public class OrderMainServiceImpl implements IOrderMainService 
{
    @Autowired
    private OrderMainMapper orderMainMapper;

    /**
     * 查询管理订单
     * 
     * @param orderId 管理订单主键
     * @return 管理订单
     */
    @Override
    public OrderMain selectOrderMainByOrderId(Long orderId)
    {
        return orderMainMapper.selectOrderMainByOrderId(orderId);
    }

    /**
     * 查询管理订单列表
     * 
     * @param orderMain 管理订单
     * @return 管理订单
     */
    @Override
    public List<OrderMain> selectOrderMainList(OrderMain orderMain)
    {
        return orderMainMapper.selectOrderMainList(orderMain);
    }

    /**
     * 新增管理订单
     * 
     * @param orderMain 管理订单
     * @return 结果
     */
    @Override
    public int insertOrderMain(OrderMain orderMain)
    {
        orderMain.setCreateTime(DateUtils.getNowDate());
        return orderMainMapper.insertOrderMain(orderMain);
    }

    /**
     * 修改管理订单
     * 
     * @param orderMain 管理订单
     * @return 结果
     */
    @Override
    public int updateOrderMain(OrderMain orderMain)
    {
        return orderMainMapper.updateOrderMain(orderMain);
    }

    /**
     * 批量删除管理订单
     * 
     * @param orderIds 需要删除的管理订单主键
     * @return 结果
     */
    @Override
    public int deleteOrderMainByOrderIds(Long[] orderIds)
    {
        return orderMainMapper.deleteOrderMainByOrderIds(orderIds);
    }

    /**
     * 删除管理订单信息
     * 
     * @param orderId 管理订单主键
     * @return 结果
     */
    @Override
    public int deleteOrderMainByOrderId(Long orderId)
    {
        return orderMainMapper.deleteOrderMainByOrderId(orderId);
    }
}
