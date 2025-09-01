package com.ecommerce.product.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品详情VO
 * 用于返回商品详细信息
 */
@Data
@Schema(description = "商品详情VO")
public class ProductDetailVO {
    
    /**
     * 商品ID
     */
    @Schema(description = "商品ID", example = "1")
    private Long id;
    
    /**
     * 商品名称
     */
    @Schema(description = "商品名称", example = "iPhone 14 Pro")
    private String name;
    
    /**
     * 商品描述
     */
    @Schema(description = "商品描述")
    private String description;
    
    /**
     * 商品详情
     */
    @Schema(description = "商品详情")
    private String detail;
    
    /**
     * 商品价格
     */
    @Schema(description = "商品价格", example = "8999.00")
    private BigDecimal price;
    
    /**
     * 原价
     */
    @Schema(description = "原价", example = "9999.00")
    private BigDecimal originalPrice;
    
    /**
     * 库存数量
     */
    @Schema(description = "库存数量", example = "100")
    private Integer stock;
    
    /**
     * 销量
     */
    @Schema(description = "销量", example = "50")
    private Integer sales;
    
    /**
     * 商品状态：0-下架，1-上架
     */
    @Schema(description = "商品状态", example = "1")
    private Integer status;
    
    /**
     * 商品状态描述
     */
    @Schema(description = "商品状态描述", example = "上架")
    private String statusDesc;
    
    /**
     * 商品主图
     */
    @Schema(description = "商品主图")
    private String mainImage;
    
    /**
     * 商品图片列表
     */
    @Schema(description = "商品图片列表")
    private List<String> images;
    
    /**
     * 分类ID
     */
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;
    
    /**
     * 分类名称
     */
    @Schema(description = "分类名称", example = "手机数码")
    private String categoryName;
    
    /**
     * 品牌ID
     */
    @Schema(description = "品牌ID", example = "1")
    private Long brandId;
    
    /**
     * 品牌名称
     */
    @Schema(description = "品牌名称", example = "Apple")
    private String brandName;
    
    /**
     * 商品属性列表
     */
    @Schema(description = "商品属性列表")
    private List<ProductAttributeVO> attributes;
    
    /**
     * 商品参数列表
     */
    @Schema(description = "商品参数列表")
    private List<ProductParameterVO> parameters;
    
    /**
     * 商品SKU列表
     */
    @Schema(description = "商品SKU列表")
    private List<ProductSkuVO> skus;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;
}