package com.ruoyi.ecommerce.order.dto;

import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

/**
 * 创建订单请求
 * <p>
 * 下单前必须先调 GET /api/order/token 获取幂等令牌，再在 token 字段中提交。
 *
 * @author 胡灵玉
 */
public class OrderCreateDTO
{
    /** 幂等令牌 */
    @NotBlank(message = "下单令牌不能为空")
    private String token;

    /** 下单的商品 ID 列表（只允许结算购物车中已选中的条目） */
    @NotEmpty(message = "请选择要下单的商品")
    private List<Long> productIds;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    public String getToken()
    {
        return token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }

    public List<Long> getProductIds()
    {
        return productIds;
    }

    public void setProductIds(List<Long> productIds)
    {
        this.productIds = productIds;
    }

    public String getReceiverName()
    {
        return receiverName;
    }

    public void setReceiverName(String receiverName)
    {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone()
    {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone)
    {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress()
    {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress)
    {
        this.receiverAddress = receiverAddress;
    }
}
