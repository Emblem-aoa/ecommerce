package com.ruoyi.qcl.product.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.qcl.product.domain.Product;

/**
 * 商品Mapper接口
 */
public interface ProductMapper
{
    /** 新增商品 */
    int insert(Product product);

    /** 根据ID查询商品 */
    Product selectById(@Param("id") Long id);

    /** 查询全部上架商品 */
    List<Product> selectAll();

    /** 修改商品 */
    int update(Product product);

    /** 根据ID删除商品 */
    int deleteById(@Param("id") Long id);

    /** 按名称、分类和价格区间组合查询上架商品 */
    List<Product> search(@Param("keyword") String keyword,
                         @Param("categoryId") Long categoryId,
                         @Param("minPrice") BigDecimal minPrice,
                         @Param("maxPrice") BigDecimal maxPrice);

    /** 批量新增商品 */
    int insertBatch(List<Product> products);

    /** 根据ID集合批量删除商品 */
    int deleteBatchIds(@Param("ids") List<Long> ids);

    /** 按指定方式排序查询商品 */
    List<Product> selectByOrder(@Param("sortType") String sortType);
}