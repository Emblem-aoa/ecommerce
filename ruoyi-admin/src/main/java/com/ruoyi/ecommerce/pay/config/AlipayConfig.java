package com.ruoyi.ecommerce.pay.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 支付宝沙箱配置
 *
 * @author 胡灵玉
 */
@Component
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig
{
    /** 应用 ID */
    private String appId;

    /** 商户私钥 */
    private String merchantPrivateKey;

    /** 支付宝公钥 */
    private String alipayPublicKey;

    /** 网关地址 */
    private String gatewayUrl;

    /** 异步回调地址 */
    private String notifyUrl;

    /** 同步返回地址 */
    private String returnUrl;

    /** 是否启用沙箱真实对接 */
    private boolean sandboxEnabled;

    public String getAppId()
    {
        return appId;
    }

    public void setAppId(String appId)
    {
        this.appId = appId;
    }

    public String getMerchantPrivateKey()
    {
        return merchantPrivateKey;
    }

    public void setMerchantPrivateKey(String merchantPrivateKey)
    {
        this.merchantPrivateKey = merchantPrivateKey;
    }

    public String getAlipayPublicKey()
    {
        return alipayPublicKey;
    }

    public void setAlipayPublicKey(String alipayPublicKey)
    {
        this.alipayPublicKey = alipayPublicKey;
    }

    public String getGatewayUrl()
    {
        return gatewayUrl;
    }

    public void setGatewayUrl(String gatewayUrl)
    {
        this.gatewayUrl = gatewayUrl;
    }

    public String getNotifyUrl()
    {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl)
    {
        this.notifyUrl = notifyUrl;
    }

    public String getReturnUrl()
    {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl)
    {
        this.returnUrl = returnUrl;
    }

    public boolean isSandboxEnabled()
    {
        return sandboxEnabled;
    }

    public void setSandboxEnabled(boolean sandboxEnabled)
    {
        this.sandboxEnabled = sandboxEnabled;
    }
}
