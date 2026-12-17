package com.ruoyi.ecommerce.order.mapper;

import com.ruoyi.qcl.product.domain.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 实验三：商品查询与库存扣减 Mapper
 * <p>
 * 复用实验一的 t_product 表；库存扣减使用 SQL CAS 原子更新防止超卖。
 *
 * @author 胡灵玉
 */
@Mapper
public interface ProductStockMapper
{
    /** 按商品 ID 查询商品 */
    Product selectProductById(@Param("id") Long id);

    /**
     * 库存 CAS 扣减：
     * UPDATE t_product SET stock = stock - qty WHERE id = ? AND stock >= qty
     * 返回影响行数，0 表示库存不足
     */
    int decreaseStockCas(@Param("id") Long id, @Param("qty") int qty);

    /** 回滚库存（取消订单时归还） */
    int increaseStock(@Param("id") Long id, @Param("qty") int qty);
}
