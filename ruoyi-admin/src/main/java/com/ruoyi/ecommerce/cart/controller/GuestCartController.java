package com.ruoyi.ecommerce.cart.controller;

import com.ruoyi.ecommerce.cart.dto.CartAddDTO;
import com.ruoyi.ecommerce.cart.service.CartService;
import com.ruoyi.ecommerce.cart.vo.CartItemVO;
import com.ruoyi.ecommerce.vo.Result;
import java.util.List;
import java.util.UUID;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 未登录临时购物车控制器
 * <p>
 * 用 Cookie 中的 GUEST_CART_ID 作为会话标识，购物车存放在 Redis 的 cart:guest:{sessionId}。
 * 登录成功后（/api/auth/login），AuthController 会读取同一 Cookie 并合并到用户购物车。
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api/guest/cart")
public class GuestCartController
{
    /** Cookie 名称 */
    public static final String GUEST_COOKIE = "GUEST_CART_ID";

    @Autowired
    private CartService cartService;

    /** 获取或生成会话标识（写入 Cookie，7 天有效） */
    private String getOrCreateSessionId(HttpServletRequest request, HttpServletResponse response)
    {
        Cookie[] cookies = request.getCookies();
        if (cookies != null)
        {
            for (Cookie c : cookies)
            {
                if (GUEST_COOKIE.equals(c.getName()) && c.getValue() != null
                        && !c.getValue().trim().isEmpty())
                {
                    return c.getValue().trim();
                }
            }
        }
        String sid = UUID.randomUUID().toString().replace("-", "");
        Cookie cookie = new Cookie(GUEST_COOKIE, sid);
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 3600);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return sid;
    }

    @GetMapping
    public Result<List<CartItemVO>> list(HttpServletRequest request, HttpServletResponse response)
    {
        return Result.success(cartService.listGuestCart(getOrCreateSessionId(request, response)));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto,
                            HttpServletRequest request, HttpServletResponse response)
    {
        cartService.addToGuestCart(getOrCreateSessionId(request, response), dto.getProductId(), dto.getQty());
        return Result.success();
    }

    @PutMapping("/{productId}")
    public Result<Void> updateQty(@PathVariable("productId") Long productId,
                                  @RequestParam("qty") Integer qty,
                                  HttpServletRequest request, HttpServletResponse response)
    {
        cartService.updateGuestQty(getOrCreateSessionId(request, response), productId, qty);
        return Result.success();
    }

    @PutMapping("/checked")
    public Result<Void> setChecked(@RequestParam(value = "productId", required = false) Long productId,
                                   @RequestParam("checked") Boolean checked,
                                   HttpServletRequest request, HttpServletResponse response)
    {
        cartService.setGuestChecked(getOrCreateSessionId(request, response), productId,
                Boolean.TRUE.equals(checked));
        return Result.success();
    }

    @DeleteMapping("/{productId}")
    public Result<Void> remove(@PathVariable("productId") Long productId,
                               HttpServletRequest request, HttpServletResponse response)
    {
        cartService.removeGuestItem(getOrCreateSessionId(request, response), productId);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> clear(HttpServletRequest request, HttpServletResponse response)
    {
        cartService.clearGuestCart(getOrCreateSessionId(request, response));
        return Result.success();
    }
}
