package com.ruoyi.ecommerce.entity;

import java.util.Date;

/**
 * 用户实体类，对应数据表 t_user
 * <p>
 * 注意：password 字段存储的是 BCrypt 密文（形如 $2a$10$...），
 * 且本实体不得直接作为接口返回值对外暴露，需转为 UserVO。
 * <p>
 * 说明：本项目未启用 Lombok 注解处理（与 RuoYi 现有实体类风格一致），
 * 故此处手写 getter/setter。
 *
 * @author 胡灵玉
 */
public class User
{
    /** 用户ID */
    private Long id;

    /** 登录名，唯一索引 */
    private String username;

    /** BCrypt 加密后的密文，严禁明文存储 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 角色：ADMIN / USER */
    private String role;

    /** 状态：1正常 0禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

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

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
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

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }
}
