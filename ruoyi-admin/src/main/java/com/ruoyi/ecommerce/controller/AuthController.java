package com.ruoyi.ecommerce.controller;

import com.ruoyi.ecommerce.cart.controller.GuestCartController;
import com.ruoyi.ecommerce.cart.service.CartService;
import com.ruoyi.ecommerce.dto.LoginDTO;
import com.ruoyi.ecommerce.dto.RegisterDTO;
import com.ruoyi.ecommerce.entity.User;
import com.ruoyi.ecommerce.service.UserService;
import com.ruoyi.ecommerce.vo.LoginVO;
import com.ruoyi.ecommerce.vo.Result;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器：注册与登录
 * <p>
 * 两个接口均为公开访问（SecurityConfig 中 /api/auth/** 放行）。
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController
{
    @Autowired
    private UserService userService;

    /** 实验三：登录后合并未登录临时购物车 */
    @Autowired
    private CartService cartService;

    /**
     * 用户注册
     * 业务顺序：@Valid 参数校验 → 用户名查重 → BCrypt 加密 → 入库（默认角色 USER）
     *
     * @param dto 注册请求
     * @return 统一结果，成功返回 data=null
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto)
    {
        userService.register(dto);
        return Result.success(null);
    }

    /**
     * 用户登录
     * 登录失败时统一返回"用户名或密码错误"，不区分用户不存在与密码错误
     *
     * @param dto 登录请求
     * @return 统一结果，data 为 LoginVO（含 access_token 与用户名）
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request)
    {
        LoginVO vo = userService.login(dto);
        // 实验三：登录成功后合并未登录临时购物车（Cookie 中的 GUEST_CART_ID）
        if (request != null && request.getCookies() != null)
        {
            for (Cookie c : request.getCookies())
            {
                if (GuestCartController.GUEST_COOKIE.equals(c.getName())
                        && c.getValue() != null && !c.getValue().trim().isEmpty())
                {
                    try
                    {
                        User user = userService.getByUsername(dto.getUsername());
                        if (user != null)
                        {
                            cartService.mergeGuestCart(c.getValue().trim(), user.getId());
                        }
                    }
                    catch (Exception e)
                    {
                        // 合并失败不影响登录
                    }
                    break;
                }
            }
        }
        return Result.success(vo);
    }
}
