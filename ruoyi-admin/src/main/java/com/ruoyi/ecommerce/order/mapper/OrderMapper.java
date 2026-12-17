package com.ruoyi.ecommerce.order.mapper;

import com.ruoyi.ecommerce.order.entity.Order;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单主表 Mapper
 *
 * @author 胡灵玉
 */
@Mapper
public interface OrderMapper
{
    /** 新增订单 */
    int insert(Order order);

    /** 按订单号查询 */
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /** 按用户查询订单列表（按创建时间倒序） */
    List<Order> selectByUserId(@Param("userId") Long userId);

    /** 状态 CAS 更新：仅当当前状态 = fromStatus 时才更新 */
    int updateStatusCas(@Param("orderNo") String orderNo,
                        @Param("fromStatus") Integer fromStatus,
                        @Param("toStatus") Integer toStatus);

    /** 支付成功时更新状态并回写 trade_no、pay_time、pay_amount（带状态 CAS） */
    int markPaidCas(@Param("orderNo") String orderNo,
                    @Param("fromStatus") Integer fromStatus,
                    @Param("toStatus") Integer toStatus,
                    @Param("tradeNo") String tradeNo,
                    @Param("payAmount") java.math.BigDecimal payAmount,
                    @Param("payType") String payType);
}
