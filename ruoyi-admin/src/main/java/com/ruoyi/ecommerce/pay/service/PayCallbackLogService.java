package com.ruoyi.ecommerce.pay.service;

import com.ruoyi.ecommerce.pay.entity.PayCallbackLog;
import com.ruoyi.ecommerce.pay.mapper.PayCallbackLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 支付回调日志服务
 * <p>
 * 独立 Bean，保证 @Transactional(REQUIRES_NEW) 通过代理生效：
 * 回调日志使用独立事务在验签之前落库，保证"先留痕、再处理"。
 *
 * @author 胡灵玉
 */
@Service
public class PayCallbackLogService
{
    @Autowired
    private PayCallbackLogMapper callbackLogMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 以独立事务（REQUIRES_NEW）写入回调日志
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public Long saveLog(Map<String, String> params)
    {
        PayCallbackLog logEntity = new PayCallbackLog();
        logEntity.setOrderNo(params.get("out_trade_no"));
        logEntity.setTradeNo(params.get("trade_no"));
        logEntity.setTradeStatus(params.get("trade_status"));
        try
        {
            logEntity.setTotalAmount(new BigDecimal(params.get("total_amount")));
        }
        catch (Exception e)
        {
            logEntity.setTotalAmount(BigDecimal.ZERO);
        }
        logEntity.setProcessStatus(0);
        try
        {
            logEntity.setRawParams(objectMapper.writeValueAsString(params));
        }
        catch (Exception e)
        {
            logEntity.setRawParams(String.valueOf(params));
        }
        callbackLogMapper.insert(logEntity);
        return logEntity.getId();
    }

    public void updateLog(Long logId, int status, String errorMsg)
    {
        if (logId != null)
        {
            callbackLogMapper.updateProcessStatus(logId, status, errorMsg);
        }
    }
}
