package com.ruoyi.ecommerce.cart.service.impl;

import com.ruoyi.ecommerce.cart.RedisKeys;
import com.ruoyi.ecommerce.cart.service.CartService;
import com.ruoyi.ecommerce.cart.vo.CartItemVO;
import com.ruoyi.ecommerce.exception.BizException;

import com.ruoyi.qcl.product.domain.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 购物车 Service 实现（Redis Hash）
 * <p>
 * key = cart:{userId}，field = productId，value = 数量；
 * 选中状态单独用 Set 保存：cart:checked:{userId}，成员为 productId。
 *
 * @author 胡灵玉
 */
@Service
public class CartServiceImpl implements CartService
{
    /** 购物车过期时间：7 天 */
    private static final long CART_TTL_SECONDS = 7L * 24 * 3600;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ProductCacheService productCacheService;

    /** 购物车 key */
    private String cartKey(Long userId)
    {
        return RedisKeys.CART + userId;
    }

    /** 选中集合 key */
    private String checkedKey(Long userId)
    {
        return RedisKeys.CART_CHECKED + userId;
    }

    /**
     * 加入购物车：先读库存，超过库存抛异常；否则 HINCRBY 累加并续期
     */
    @Override
    public void addToCart(Long userId, Long productId, int qty)
    {
        if (qty <= 0)
        {
            throw new BizException(400, "购买数量必须大于 0");
        }
        Product product = productCacheService.getProduct(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1)
        {
            throw new BizException(404, "商品不存在或已下架");
        }
        long stock = product.getStock() == null ? 0 : product.getStock();
        long current = getCartQty(userId, productId);
        if (current + qty > stock)
        {
            throw new BizException(409, "库存不足，当前库存 " + stock);
        }

        String key = cartKey(userId);
        stringRedisTemplate.opsForHash().increment(key, String.valueOf(productId), qty);
        // 每次操作续期
        stringRedisTemplate.expire(key, CART_TTL_SECONDS, TimeUnit.SECONDS);
        stringRedisTemplate.expire(checkedKey(userId), CART_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 获取购物车列表
     */
    @Override
    public List<CartItemVO> listCart(Long userId)
    {
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(cartKey(userId));
        Set<String> checked = stringRedisTemplate.opsForSet().members(checkedKey(userId));

        List<CartItemVO> list = new ArrayList<CartItemVO>();
        for (Map.Entry<Object, Object> e : entries.entrySet())
        {
            Long productId = Long.valueOf(String.valueOf(e.getKey()));
            int qty = Integer.parseInt(String.valueOf(e.getValue()));

            Product product = productCacheService.getProduct(productId);
            CartItemVO vo = new CartItemVO();
            vo.setProductId(productId);
            vo.setQuantity(qty);
            vo.setChecked(checked != null && checked.contains(String.valueOf(productId)));
            if (product != null)
            {
                vo.setProductName(product.getName());
                vo.setImageUrl(product.getImageUrl());
                BigDecimal price = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
                vo.setPrice(price);
                vo.setSubtotal(price.multiply(new BigDecimal(qty)));
            }
            else
            {
                vo.setSubtotal(BigDecimal.ZERO);
            }
            list.add(vo);
        }
        return list;
    }

    /**
     * 修改数量（覆盖式）；qty <= 0 等价于删除
     */
    @Override
    public void updateQty(Long userId, Long productId, int qty)
    {
        if (qty <= 0)
        {
            removeItem(userId, productId);
            return;
        }
        String key = cartKey(userId);
        if (!stringRedisTemplate.opsForHash().hasKey(key, String.valueOf(productId)))
        {
            throw new BizException(404, "购物车中不存在该商品");
        }
        Product product = productCacheService.getProduct(productId);
        long stock = (product == null || product.getStock() == null) ? 0 : product.getStock();
        if (qty > stock)
        {
            throw new BizException(409, "库存不足，当前库存 " + stock);
        }
        stringRedisTemplate.opsForHash().put(key, String.valueOf(productId), String.valueOf(qty));
        stringRedisTemplate.expire(key, CART_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 删除单条
     */
    @Override
    public void removeItem(Long userId, Long productId)
    {
        stringRedisTemplate.opsForHash().delete(cartKey(userId), String.valueOf(productId));
        stringRedisTemplate.opsForSet().remove(checkedKey(userId), String.valueOf(productId));
    }

    /**
     * 清空购物车
     */
    @Override
    public void clearCart(Long userId)
    {
        stringRedisTemplate.delete(cartKey(userId));
        stringRedisTemplate.delete(checkedKey(userId));
    }

    /**
     * 设置选中状态：productId 为 null 时全选/全不选
     */
    @Override
    public void setChecked(Long userId, Long productId, boolean checked)
    {
        String ck = checkedKey(userId);
        if (productId == null)
        {
            if (checked)
            {
                // 全选：把购物车中所有商品加入选中集合
                Set<Object> fields = stringRedisTemplate.opsForHash().keys(cartKey(userId));
                for (Object f : fields)
                {
                    stringRedisTemplate.opsForSet().add(ck, String.valueOf(f));
                }
            }
            else
            {
                stringRedisTemplate.delete(ck);
            }
        }
        else
        {
            if (checked)
            {
                stringRedisTemplate.opsForSet().add(ck, String.valueOf(productId));
            }
            else
            {
                stringRedisTemplate.opsForSet().remove(ck, String.valueOf(productId));
            }
        }
        stringRedisTemplate.expire(ck, CART_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 未登录购物车合并：数量相加，超过库存取库存上限；最后删除临时购物车
     */
    @Override
    public void mergeGuestCart(String sessionId, Long userId)
    {
        if (sessionId == null || sessionId.trim().isEmpty())
        {
            return;
        }
        String guestKey = RedisKeys.CART_GUEST + sessionId;
        String guestCheckedKey = RedisKeys.CART_CHECKED_GUEST + sessionId;
        Map<Object, Object> guest = stringRedisTemplate.opsForHash().entries(guestKey);
        if (guest.isEmpty())
        {
            return;
        }
        for (Map.Entry<Object, Object> e : guest.entrySet())
        {
            String pid = String.valueOf(e.getKey());
            int qty = Integer.parseInt(String.valueOf(e.getValue()));

            Product product = productCacheService.getProduct(Long.valueOf(pid));
            long stock = (product == null || product.getStock() == null) ? 0 : product.getStock();
            long current = getCartQty(userId, Long.valueOf(pid));
            long merged = Math.min(current + qty, stock);
            if (merged > 0)
            {
                stringRedisTemplate.opsForHash().put(cartKey(userId), pid, String.valueOf(merged));
            }
        }
        // 合并后删除临时购物车
        stringRedisTemplate.delete(guestKey);
        stringRedisTemplate.delete(guestCheckedKey);
        stringRedisTemplate.expire(cartKey(userId), CART_TTL_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public int getCartQty(Long userId, Long productId)
    {
        Object v = stringRedisTemplate.opsForHash().get(cartKey(userId), String.valueOf(productId));
        return v == null ? 0 : Integer.parseInt(String.valueOf(v));
    }

    @Override
    public void removeOrderedItems(Long userId, List<Long> productIds)
    {
        if (productIds == null || productIds.isEmpty())
        {
            return;
        }
        for (Long pid : productIds)
        {
            removeItem(userId, pid);
        }
    }

    // ==================== 未登录临时购物车 ====================

    @Override
    public void addToGuestCart(String sessionId, Long productId, int qty)
    {
        if (qty <= 0)
        {
            throw new BizException(400, "购买数量必须大于 0");
        }
        Product product = productCacheService.getProduct(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != 1)
        {
            throw new BizException(404, "商品不存在或已下架");
        }
        long stock = product.getStock() == null ? 0 : product.getStock();
        Map<Object, Object> entries = stringRedisTemplate.opsForHash()
                .entries(RedisKeys.CART_GUEST + sessionId);
        Object cur = entries.get(String.valueOf(productId));
        long current = cur == null ? 0 : Long.parseLong(String.valueOf(cur));
        if (current + qty > stock)
        {
            throw new BizException(409, "库存不足，当前库存 " + stock);
        }
        stringRedisTemplate.opsForHash().increment(
                RedisKeys.CART_GUEST + sessionId, String.valueOf(productId), qty);
        stringRedisTemplate.expire(RedisKeys.CART_GUEST + sessionId, CART_TTL_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public List<CartItemVO> listGuestCart(String sessionId)
    {
        Map<Object, Object> entries = stringRedisTemplate.opsForHash()
                .entries(RedisKeys.CART_GUEST + sessionId);
        Set<String> checked = stringRedisTemplate.opsForSet()
                .members(RedisKeys.CART_CHECKED_GUEST + sessionId);
        List<CartItemVO> list = new ArrayList<CartItemVO>();
        for (Map.Entry<Object, Object> e : entries.entrySet())
        {
            Long productId = Long.valueOf(String.valueOf(e.getKey()));
            int qty = Integer.parseInt(String.valueOf(e.getValue()));
            Product product = productCacheService.getProduct(productId);
            CartItemVO vo = new CartItemVO();
            vo.setProductId(productId);
            vo.setQuantity(qty);
            vo.setChecked(checked != null && checked.contains(String.valueOf(productId)));
            if (product != null)
            {
                vo.setProductName(product.getName());
                vo.setImageUrl(product.getImageUrl());
                BigDecimal price = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
                vo.setPrice(price);
                vo.setSubtotal(price.multiply(new BigDecimal(qty)));
            }
            else
            {
                vo.setSubtotal(BigDecimal.ZERO);
            }
            list.add(vo);
        }
        return list;
    }

    @Override
    public void updateGuestQty(String sessionId, Long productId, int qty)
    {
        if (qty <= 0)
        {
            removeGuestItem(sessionId, productId);
            return;
        }
        String key = RedisKeys.CART_GUEST + sessionId;
        if (!stringRedisTemplate.opsForHash().hasKey(key, String.valueOf(productId)))
        {
            throw new BizException(404, "购物车中不存在该商品");
        }
        Product product = productCacheService.getProduct(productId);
        long stock = (product == null || product.getStock() == null) ? 0 : product.getStock();
        if (qty > stock)
        {
            throw new BizException(409, "库存不足，当前库存 " + stock);
        }
        stringRedisTemplate.opsForHash().put(key, String.valueOf(productId), String.valueOf(qty));
        stringRedisTemplate.expire(key, CART_TTL_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public void removeGuestItem(String sessionId, Long productId)
    {
        stringRedisTemplate.opsForHash().delete(
                RedisKeys.CART_GUEST + sessionId, String.valueOf(productId));
        stringRedisTemplate.opsForSet().remove(
                RedisKeys.CART_CHECKED_GUEST + sessionId, String.valueOf(productId));
    }

    @Override
    public void clearGuestCart(String sessionId)
    {
        stringRedisTemplate.delete(RedisKeys.CART_GUEST + sessionId);
        stringRedisTemplate.delete(RedisKeys.CART_CHECKED_GUEST + sessionId);
    }

    @Override
    public void setGuestChecked(String sessionId, Long productId, boolean checked)
    {
        String ck = RedisKeys.CART_CHECKED_GUEST + sessionId;
        if (productId == null)
        {
            if (checked)
            {
                Set<Object> fields = stringRedisTemplate.opsForHash()
                        .keys(RedisKeys.CART_GUEST + sessionId);
                for (Object f : fields)
                {
                    stringRedisTemplate.opsForSet().add(ck, String.valueOf(f));
                }
            }
            else
            {
                stringRedisTemplate.delete(ck);
            }
        }
        else if (checked)
        {
            stringRedisTemplate.opsForSet().add(ck, String.valueOf(productId));
        }
        else
        {
            stringRedisTemplate.opsForSet().remove(ck, String.valueOf(productId));
        }
        stringRedisTemplate.expire(ck, CART_TTL_SECONDS, TimeUnit.SECONDS);
    }
}
