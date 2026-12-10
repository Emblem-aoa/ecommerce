package com.ruoyi.ecommerce.controller;

import com.ruoyi.ecommerce.dto.ChangePasswordDTO;
import com.ruoyi.ecommerce.dto.UpdateProfileDTO;
import com.ruoyi.ecommerce.service.UserService;
import com.ruoyi.ecommerce.vo.Result;
import com.ruoyi.ecommerce.vo.UserVO;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户信息控制器
 * <p>
 * /api/user/** 需要登录认证（由 SecurityConfig 的 antMatchers("/api/**").authenticated() 保证）。
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api/user")
public class UserController
{
    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户信息
     * 返回前对手机号、邮箱做脱敏处理
     *
     * @return 用户信息（不含 password 字段）
     */
    @GetMapping("/profile")
    public Result<UserVO> getProfile()
    {
        return Result.success(userService.getCurrentUserVO());
    }

    /**
     * 修改当前用户个人资料（昵称、手机号、邮箱）
     *
     * @param dto 资料请求
     * @return 统一结果
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileDTO dto)
    {
        userService.updateProfile(dto);
        return Result.success();
    }

    /**
     * 修改当前用户密码
     * 必须先校验原密码，禁止仅凭登录态直接改密
     *
     * @param dto 改密请求
     * @return 统一结果
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto)
    {
        userService.changePassword(dto);
        return Result.success("密码修改成功", null);
    }
}
