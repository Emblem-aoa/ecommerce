package com.ruoyi.ecommerce.vo;

import java.io.Serializable;

/**
 * 统一返回结果封装
 * <p>
 * 全项目接口统一返回该结构：{"code":200,"msg":"操作成功","data":...}
 *
 * @author 胡灵玉
 */
public class Result<T> implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 业务状态码：200 成功，400 参数错误，401 未认证，403 无权限，500 业务/系统异常 */
    private Integer code;

    /** 提示信息 */
    private String msg;

    /** 业务数据 */
    private T data;

    public Result()
    {
    }

    public Result(Integer code, String msg, T data)
    {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 成功（无数据） */
    public static <T> Result<T> success()
    {
        return new Result<T>(200, "操作成功", null);
    }

    /** 成功（带数据） */
    public static <T> Result<T> success(T data)
    {
        return new Result<T>(200, "操作成功", data);
    }

    /** 成功（自定义提示 + 数据） */
    public static <T> Result<T> success(String msg, T data)
    {
        return new Result<T>(200, msg, data);
    }

    /** 失败（默认 500） */
    public static <T> Result<T> error(String msg)
    {
        return new Result<T>(500, msg, null);
    }

    /** 失败（自定义状态码） */
    public static <T> Result<T> error(Integer code, String msg)
    {
        return new Result<T>(code, msg, null);
    }

    public Integer getCode()
    {
        return code;
    }

    public void setCode(Integer code)
    {
        this.code = code;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }

    public T getData()
    {
        return data;
    }

    public void setData(T data)
    {
        this.data = data;
    }
}
