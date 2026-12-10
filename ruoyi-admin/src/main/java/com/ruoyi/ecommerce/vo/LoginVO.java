package com.ruoyi.ecommerce.vo;

/**
 * 登录返回对象
 * <p>
 * 仅返回 token、用户名与角色，绝不包含 password 字段。
 *
 * @author 胡灵玉
 */
public class LoginVO
{
    /** 访问令牌（JWT），请求头携带格式：Authorization: Bearer xxx */
    private String accessToken;

    /** 登录用户名 */
    private String username;

    /** 用户角色：ADMIN / USER */
    private String role;

    public String getAccessToken()
    {
        return accessToken;
    }

    public void setAccessToken(String accessToken)
    {
        this.accessToken = accessToken;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getRole()
    {
        return role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }
}
