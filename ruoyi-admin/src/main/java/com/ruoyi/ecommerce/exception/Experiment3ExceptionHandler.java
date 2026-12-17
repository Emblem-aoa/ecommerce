package com.ruoyi.ecommerce.exception;

import com.ruoyi.ecommerce.vo.Result;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 实验三（购物车 / 订单 / 支付）专用全局异常处理器
 * <p>
 * 与实验二的 EcommerceExceptionHandler 分开：
 * 实验三要求业务异常转换为对应的 HTTP 状态码（库存不足 409、参数错误 400 等）。
 * 仅作用于 cart / order / pay 三个子包下的控制器，不影响实验一、二。
 *
 * @author 胡灵玉
 */
@RestControllerAdvice(basePackages = {
        "com.ruoyi.ecommerce.cart",
        "com.ruoyi.ecommerce.order",
        "com.ruoyi.ecommerce.pay"
})
@Order(Ordered.HIGHEST_PRECEDENCE)
public class Experiment3ExceptionHandler
{
    private static final Logger log = LoggerFactory.getLogger(Experiment3ExceptionHandler.class);

    /**
     * 业务异常：按业务码映射 HTTP 状态码（如 409 库存不足 / 令牌无效，400 参数错误）
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> handleBizException(BizException e)
    {
        int code = e.getCode() == null ? 500 : e.getCode();
        HttpStatus status = resolveStatus(code);
        log.warn("业务异常[{}]：{}", code, e.getMessage());
        return ResponseEntity.status(status).body(Result.error(code, e.getMessage()));
    }

    /**
     * @Valid 参数校验失败 -> 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidException(MethodArgumentNotValidException e)
    {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return ResponseEntity.badRequest().body(Result.error(400, msg.isEmpty() ? "参数校验失败" : msg));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBindException(BindException e)
    {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
        return ResponseEntity.badRequest().body(Result.error(400, msg.isEmpty() ? "参数校验失败" : msg));
    }

    /**
     * 方法级权限校验失败 -> 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<Void>> handleAccessDenied(AccessDeniedException e)
    {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Result.error(403, "权限不足，该操作需要管理员权限"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e)
    {
        log.error("实验三系统异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "服务器内部错误，请稍后重试"));
    }

    private HttpStatus resolveStatus(int code)
    {
        switch (code)
        {
            case 400:
                return HttpStatus.BAD_REQUEST;
            case 401:
                return HttpStatus.UNAUTHORIZED;
            case 403:
                return HttpStatus.FORBIDDEN;
            case 404:
                return HttpStatus.NOT_FOUND;
            case 409:
                return HttpStatus.CONFLICT;
            case 429:
                return HttpStatus.TOO_MANY_REQUESTS;
            default:
                return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }
}
