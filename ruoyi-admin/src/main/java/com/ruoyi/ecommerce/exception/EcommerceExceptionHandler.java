package com.ruoyi.ecommerce.exception;

import com.ruoyi.ecommerce.vo.Result;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * <p>
 * 只作用于 com.ruoyi.ecommerce.controller 包下的控制器，
 * 不影响 RuoYi 自身的异常处理逻辑。
 *
 * @author 胡灵玉
 */
@RestControllerAdvice(basePackages = "com.ruoyi.ecommerce.controller")
public class EcommerceExceptionHandler
{
    private static final Logger log = LoggerFactory.getLogger(EcommerceExceptionHandler.class);

    /**
     * 业务异常（注册重名、密码错误、原密码不正确等）
     */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e)
    {
        log.warn("业务异常：{}", e.getMessage());
        return Result.error(e.getCode() == null ? 500 : e.getCode(), e.getMessage());
    }

    /**
     * @Valid 校验失败（@RequestBody 场景）
     * 把第一个字段错误信息返回给前端，便于定位
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException e)
    {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        log.warn("参数校验失败：{}", msg);
        return Result.error(400, msg.isEmpty() ? "参数校验失败" : msg);
    }

    /**
     * 表单绑定校验失败
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e)
    {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return Result.error(400, msg.isEmpty() ? "参数校验失败" : msg);
    }

    /**
     * 方法级权限校验失败（@PreAuthorize 拒绝）返回 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDenied(AccessDeniedException e)
    {
        return Result.error(403, "权限不足，该操作需要管理员权限");
    }

    /**
     * 兜底：其余未预期异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e)
    {
        log.error("系统异常", e);
        return Result.error(500, "服务器内部错误，请稍后重试");
    }
}
