package com.ruoyi.ecommerce.vo;

import java.util.Date;

/**
 * 用户信息返回对象（对外暴露）
 * <p>
 * 刻意不包含 password 字段，从源头上避免密码泄露。
 * 手机号、邮箱字段存放的是脱敏后的值（如 138****5678）。
 *
 * @author 胡灵玉
 */
public class UserVO
{
    /** 用户ID */
    private Long id;

    /** 登录名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 手机号（脱敏后，如 138****5678） */
    private String phone;

    /** 邮箱（脱敏后，如 a***@qq.com） */
    private String email;

    /** 角色：ADMIN / USER */
    private String role;

    /** 状态：1正常 0禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getNickname()
    {
        return nickname;
    }

    public void setNickname(String nickname)
    {
        this.nickname = nickname;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getRole()
    {
        return role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    public Integer getStatus()
    {
        return status;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }
}
