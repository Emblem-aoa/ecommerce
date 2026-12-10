package com.ruoyi.ecommerce.dto;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求对象
 *
 * @author 胡灵玉
 */
public class LoginDTO
{
    /** 登录名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码（明文，仅用于本次请求校验，不落库、不打印日志） */
    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }
}
