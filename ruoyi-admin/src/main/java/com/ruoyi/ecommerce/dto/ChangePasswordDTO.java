package com.ruoyi.ecommerce.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 修改密码请求对象
 * <p>
 * 必须提供原密码，防止仅凭登录态即可改密。
 *
 * @author 胡灵玉
 */
public class ChangePasswordDTO
{
    /** 原密码（明文，用于与库中 BCrypt 密文做 matches 校验） */
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "新密码长度须为 6~20 个字符")
    private String newPassword;

    public String getOldPassword()
    {
        return oldPassword;
    }

    public void setOldPassword(String oldPassword)
    {
        this.oldPassword = oldPassword;
    }

    public String getNewPassword()
    {
        return newPassword;
    }

    public void setNewPassword(String newPassword)
    {
        this.newPassword = newPassword;
    }
}
