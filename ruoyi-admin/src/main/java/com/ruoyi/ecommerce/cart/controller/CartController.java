package com.ruoyi.ecommerce.cart.controller;

import com.ruoyi.ecommerce.cart.dto.CartAddDTO;
import com.ruoyi.ecommerce.cart.service.CartService;
import com.ruoyi.ecommerce.cart.vo.CartItemVO;
import com.ruoyi.ecommerce.util.CurrentUserUtil;
import com.ruoyi.ecommerce.vo.Result;
import java.util.List;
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
 * 购物车控制器
 * <p>
 * 所有接口 userId 一律从登录态获取，禁止由前端传入。
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api/cart")
public class CartController
{
    @Autowired
    private CartService cartService;

    @Autowired
    private CurrentUserUtil currentUserUtil;

    /** 获取购物车列表 */
    @GetMapping
    public Result<List<CartItemVO>> list()
    {
        return Result.success(cartService.listCart(currentUserUtil.currentUserId()));
    }

    /** 加入购物车 */
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto)
    {
        cartService.addToCart(currentUserUtil.currentUserId(), dto.getProductId(), dto.getQty());
        return Result.success();
    }

    /** 修改购买数量（覆盖式）；qty <= 0 等价于删除 */
    @PutMapping("/{productId}")
    public Result<Void> updateQty(@PathVariable("productId") Long productId,
                                  @RequestParam("qty") Integer qty)
    {
        cartService.updateQty(currentUserUtil.currentUserId(), productId, qty);
        return Result.success();
    }

    /** 设置选中状态：productId 可选，不传表示全选/全不选 */
    @PutMapping("/checked")
    public Result<Void> setChecked(@RequestParam(value = "productId", required = false) Long productId,
                                   @RequestParam("checked") Boolean checked)
    {
        cartService.setChecked(currentUserUtil.currentUserId(), productId, Boolean.TRUE.equals(checked));
        return Result.success();
    }

    /** 删除单条购物车项 */
    @DeleteMapping("/{productId}")
    public Result<Void> remove(@PathVariable("productId") Long productId)
    {
        cartService.removeItem(currentUserUtil.currentUserId(), productId);
        return Result.success();
    }

    /** 清空购物车 */
    @DeleteMapping
    public Result<Void> clear()
    {
        cartService.clearCart(currentUserUtil.currentUserId());
        return Result.success();
    }
}
