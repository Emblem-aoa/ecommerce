package com.ruoyi.ecommerce.order.mapper;

import com.ruoyi.ecommerce.order.entity.OrderItem;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单明细 Mapper
 *
 * @author 胡灵玉
 */
@Mapper
public interface EcommerceOrderItemMapper
{
    /** 批量插入订单明细 */
    int insertBatch(@Param("items") List<OrderItem> items);

    /** 按订单号查询明细 */
    List<OrderItem> selectByOrderNo(@Param("orderNo") String orderNo);
}
