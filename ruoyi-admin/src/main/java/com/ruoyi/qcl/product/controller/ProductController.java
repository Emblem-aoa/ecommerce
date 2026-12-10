package com.ruoyi.qcl.product.controller;

import java.math.BigDecimal;
import java.util.List;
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
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.qcl.product.domain.Product;
import com.ruoyi.qcl.product.mapper.ProductMapper;

/**
 * 商品Controller
 */
@RestController
@RequestMapping("/qcl/product")
public class ProductController extends BaseController
{
    @Autowired
    private ProductMapper productMapper;

    /** 新增商品 */
    @PostMapping
    public AjaxResult add(@RequestBody Product product)
    {
        return toAjax(productMapper.insert(product));
    }

    /** 根据ID查询商品 */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(productMapper.selectById(id));
    }

    /** 查询全部上架商品 */
    @GetMapping("/all")
    public AjaxResult listAll()
    {
        return success(productMapper.selectAll());
    }

    /** 修改商品 */
    @PutMapping
    public AjaxResult edit(@RequestBody Product product)
    {
        return toAjax(productMapper.update(product));
    }

    /** 根据ID删除商品 */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable("id") Long id)
    {
        return toAjax(productMapper.deleteById(id));
    }

    /** 多条件组合查询上架商品 */
    @GetMapping("/search")
    public AjaxResult search(@RequestParam(value = "keyword", required = false) String keyword,
                             @RequestParam(value = "categoryId", required = false) Long categoryId,
                             @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
                             @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice)
    {
        return success(productMapper.search(keyword, categoryId, minPrice, maxPrice));
    }

    /** 批量新增商品 */
    @PostMapping("/batch")
    public AjaxResult addBatch(@RequestBody List<Product> products)
    {
        return toAjax(productMapper.insertBatch(products));
    }

    /** 根据ID集合批量删除商品 */
    @DeleteMapping("/batch")
    public AjaxResult removeBatch(@RequestBody List<Long> ids)
    {
        return toAjax(productMapper.deleteBatchIds(ids));
    }

    /** 按价格或创建时间排序查询上架商品 */
    @GetMapping("/order")
    public AjaxResult listByOrder(@RequestParam(value = "sortType", required = false) String sortType)
    {
        return success(productMapper.selectByOrder(sortType));
    }
}