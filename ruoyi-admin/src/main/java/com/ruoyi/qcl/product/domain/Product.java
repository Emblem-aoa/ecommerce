package com.ruoyi.qcl.product.domain;

import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 商品对象 t_product
 */
@Data
public class Product
{
    /** 商品ID */
    private Long id;

    /** 商品名称 */
    private String name;

    /** 商品价格 */
    private BigDecimal price;

    /** 库存数量 */
    private Integer stock;

    /** 分类ID */
    private Long categoryId;

    /** 商品图片地址 */
    private String imageUrl;

    /** 商品描述 */
    private String description;

    /** 状态：1上架，0下架 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;
}