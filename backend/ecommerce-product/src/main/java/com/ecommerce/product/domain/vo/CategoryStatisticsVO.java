package com.ecommerce.product.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类统计信息VO
 * 用于返回分类的统计数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CategoryStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 子分类数量
     */
    private Integer childCount;

    /**
     * 商品数量
     */
    private Integer productCount;

    /**
     * 总销量
     */
    private Integer totalSales;

    /**
     * 总销售额
     */
    private java.math.BigDecimal totalAmount;
}