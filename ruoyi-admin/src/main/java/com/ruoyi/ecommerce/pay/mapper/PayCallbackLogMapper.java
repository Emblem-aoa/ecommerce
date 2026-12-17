package com.ruoyi.ecommerce.pay.mapper;

import com.ruoyi.ecommerce.pay.entity.PayCallbackLog;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 支付回调日志 Mapper
 *
 * @author 胡灵玉
 */
@Mapper
public interface PayCallbackLogMapper
{
    /** 新增回调日志（先留痕） */
    int insert(PayCallbackLog log);

    /** 更新回调处理结果 */
    int updateProcessStatus(@Param("id") Long id, @Param("processStatus") Integer processStatus,
                            @Param("errorMsg") String errorMsg);

    /** 查询已成功处理的回调记录数（幂等去重用） */
    int countSuccessByOrderNo(@Param("orderNo") String orderNo);

    /** 按订单号查询日志 */
    List<PayCallbackLog> selectByOrderNo(@Param("orderNo") String orderNo);
}
