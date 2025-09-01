package com.ecommerce.product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品列表视图对象
 * 用于商品列表展示的精简信息
 */
@Data
@Schema(description = "商品列表视图对象")
public class ProductListVO {
    
    @Schema(description = "商品ID")
    private Long id;
    
    @Schema(description = "商品名称")
    private String name;
    
    @Schema(description = "商品副标题")
    private String subtitle;
    
    @Schema(description = "商品编码")
    private String code;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "分类名称")
    private String categoryName;
    
    @Schema(description = "品牌ID")
    private Long brandId;
    
    @Schema(description = "品牌名称")
    private String brandName;
    
    @Schema(description = "主图")
    private String mainImage;
    
    @Schema(description = "价格")
    private BigDecimal price;
    
    @Schema(description = "原价")
    private BigDecimal originalPrice;
    
    @Schema(description = "库存")
    private Integer stock;
    
    @Schema(description = "状态：0-下架，1-上架")
    private Integer status;
    
    @Schema(description = "是否推荐：0-否，1-是")
    private Integer isRecommend;
    
    @Schema(description = "是否新品：0-否，1-是")
    private Integer isNew;
    
    @Schema(description = "是否热销：0-否，1-是")
    private Integer isHot;
    
    @Schema(description = "销量")
    private Integer sales;
    
    @Schema(description = "浏览量")
    private Integer views;
    
    @Schema(description = "收藏量")
    private Integer favorites;
    
    @Schema(description = "评价数量")
    private Integer reviewCount;
    
    @Schema(description = "平均评分")
    private BigDecimal avgRating;
    
    @Schema(description = "排序号")
    private Integer sortOrder;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;
}