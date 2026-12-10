package com.ruoyi.ecommerce.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 修改个人资料请求对象（当前登录用户只能改昵称、手机号、邮箱）
 *
 * @author 胡灵玉
 */
public class UpdateProfileDTO
{
    /** 昵称 */
    @Size(max = 50, message = "昵称长度不能超过 50 个字符")
    private String nickname;

    /** 手机号：11 位，1 开头；允许为空串表示清空 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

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
}
