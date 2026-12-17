package com.ruoyi.ecommerce.pay.entity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付回调日志实体 t_pay_callback_log
 * <p>
 * "先留痕、再处理"：验签之前先落一条回调记录，用于对账与事后排查，
 * 同时通过唯一索引实现回调去重。
 *
 * @author 胡灵玉
 */
public class PayCallbackLog
{
    /** 主键 */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 第三方交易号 */
    private String tradeNo;

    /** 交易状态（TRADE_SUCCESS / TRADE_FINISHED 等） */
    private String tradeStatus;

    /** 回调金额 */
    private BigDecimal totalAmount;

    /** 处理结果：0 处理中 / 1 成功 / 2 失败 */
    private Integer processStatus;

    /** 失败原因 */
    private String errorMsg;

    /** 原始回调参数（JSON 字符串） */
    private String rawParams;

    /** 创建时间 */
    private Date createdAt;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getOrderNo()
    {
        return orderNo;
    }

    public void setOrderNo(String orderNo)
    {
        this.orderNo = orderNo;
    }

    public String getTradeNo()
    {
        return tradeNo;
    }

    public void setTradeNo(String tradeNo)
    {
        this.tradeNo = tradeNo;
    }

    public String getTradeStatus()
    {
        return tradeStatus;
    }

    public void setTradeStatus(String tradeStatus)
    {
        this.tradeStatus = tradeStatus;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public Integer getProcessStatus()
    {
        return processStatus;
    }

    public void setProcessStatus(Integer processStatus)
    {
        this.processStatus = processStatus;
    }

    public String getErrorMsg()
    {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg)
    {
        this.errorMsg = errorMsg;
    }

    public String getRawParams()
    {
        return rawParams;
    }

    public void setRawParams(String rawParams)
    {
        this.rawParams = rawParams;
    }

    public Date getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt)
    {
        this.createdAt = createdAt;
    }
}
