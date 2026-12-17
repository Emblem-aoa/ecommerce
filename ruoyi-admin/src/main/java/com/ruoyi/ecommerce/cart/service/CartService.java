package com.ruoyi.ecommerce.cart.service;

import com.ruoyi.ecommerce.cart.vo.CartItemVO;
import java.util.List;

/**
 * 购物车 Service
 * <p>
 * 存储结构：Redis Hash，key = cart:{userId}，field = productId，value = 数量。
 *
 * @author 胡灵玉
 */
public interface CartService
{
    /**
     * 加入购物车
     * 先读商品库存，若「购物车已有数量 + 本次加入数量 > 库存」则抛库存不足异常
     *
     * @param userId    用户 ID（从登录态取，禁止前端传入）
     * @param productId 商品 ID
     * @param qty       数量
     */
    void addToCart(Long userId, Long productId, int qty);

    /**
     * 获取购物车列表（商品信息通过商品表/缓存补全）
     *
     * @param userId 用户 ID
     * @return 购物车项列表
     */
    List<CartItemVO> listCart(Long userId);

    /**
     * 修改购买数量（覆盖式：直接设置为 qty）；qty <= 0 时等价于删除该条目
     *
     * @param userId    用户 ID
     * @param productId 商品 ID
     * @param qty       新数量
     */
    void updateQty(Long userId, Long productId, int qty);

    /**
     * 删除单条购物车项
     */
    void removeItem(Long userId, Long productId);

    /**
     * 清空购物车
     */
    void clearCart(Long userId);

    /**
     * 设置条目选中状态（checked=true 选中）
     *
     * @param userId    用户 ID
     * @param productId 商品 ID；为 null 表示全选/全不选
     * @param checked   是否选中
     */
    void setChecked(Long userId, Long productId, boolean checked);

    /**
     * 未登录购物车合并到登录用户购物车
     * 同一商品数量相加，超过库存取库存上限；合并后删除临时购物车
     *
     * @param sessionId 未登录用户会话标识
     * @param userId    登录用户 ID
     */
    void mergeGuestCart(String sessionId, Long userId);

    /**
     * 获取购物车中某个商品的当前数量
     *
     * @return 数量，不存在返回 0
     */
    int getCartQty(Long userId, Long productId);

    /**
     * 下单时：删除已下单的购物车条目
     *
     * @param userId     用户 ID
     * @param productIds 已下单商品 ID 集合
     */
    void removeOrderedItems(Long userId, java.util.List<Long> productIds);

    // ==================== 未登录临时购物车（Cookie 标识） ====================

    /** 加入未登录临时购物车 */
    void addToGuestCart(String sessionId, Long productId, int qty);

    /** 获取未登录临时购物车列表 */
    java.util.List<CartItemVO> listGuestCart(String sessionId);

    /** 修改未登录临时购物车数量 */
    void updateGuestQty(String sessionId, Long productId, int qty);

    /** 删除未登录临时购物车条目 */
    void removeGuestItem(String sessionId, Long productId);

    /** 清空未登录临时购物车 */
    void clearGuestCart(String sessionId);

    /** 设置未登录临时购物车选中状态 */
    void setGuestChecked(String sessionId, Long productId, boolean checked);
}
