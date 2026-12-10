package com.ruoyi.ecommerce.exception;

/**
 * 业务异常
 * <p>
 * 用于注册重名、密码错误、原密码不正确等可预期的业务失败，
 * 由 GlobalExceptionHandler 统一捕获并包装为 Result。
 *
 * @author 胡灵玉
 */
public class BizException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    /** 业务状态码 */
    private final Integer code;

    public BizException(String message)
    {
        super(message);
        this.code = 500;
    }

    public BizException(Integer code, String message)
    {
        super(message);
        this.code = code;
    }

    public Integer getCode()
    {
        return code;
    }
}
