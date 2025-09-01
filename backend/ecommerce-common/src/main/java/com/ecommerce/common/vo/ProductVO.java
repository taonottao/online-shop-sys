package com.ecommerce.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品视图对象
 * 用于返回商品信息给前端
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
@Data
@Schema(description = "商品视图对象")
public class ProductVO {
    
    @Schema(description = "商品ID")
    private Long id;
    
    @Schema(description = "商品名称")
    private String name;
    
    @Schema(description = "商品编码")
    private String code;
    
    @Schema(description = "商品描述")
    private String description;
    
    @Schema(description = "商品详情")
    private String detail;
    
    @Schema(description = "商品价格")
    private BigDecimal price;
    
    @Schema(description = "商品原价")
    private BigDecimal originalPrice;
    
    @Schema(description = "商品成本价")
    private BigDecimal costPrice;
    
    @Schema(description = "商品库存")
    private Integer stock;
    
    @Schema(description = "锁定库存")
    private Integer lockedStock;
    
    @Schema(description = "可用库存")
    private Integer availableStock;
    
    @Schema(description = "商品重量（克）")
    private Integer weight;
    
    @Schema(description = "商品体积（立方厘米）")
    private Integer volume;
    
    @Schema(description = "商品主图")
    private String mainImage;
    
    @Schema(description = "商品图片列表")
    private List<String> images;
    
    @Schema(description = "商品视频")
    private String video;
    
    @Schema(description = "商品状态：0-草稿，1-上架，2-下架")
    private Integer status;
    
    @Schema(description = "商品状态名称")
    private String statusName;
    
    @Schema(description = "品牌ID")
    private Long brandId;
    
    @Schema(description = "品牌名称")
    private String brandName;
    
    @Schema(description = "分类ID")
    private Long categoryId;
    
    @Schema(description = "分类名称")
    private String categoryName;
    
    @Schema(description = "分类路径")
    private String categoryPath;
    
    @Schema(description = "商品标签")
    private List<String> tags;
    
    @Schema(description = "商品属性")
    private String attributes;
    
    @Schema(description = "商品规格")
    private String specifications;
    
    @Schema(description = "SEO标题")
    private String seoTitle;
    
    @Schema(description = "SEO关键词")
    private String seoKeywords;
    
    @Schema(description = "SEO描述")
    private String seoDescription;
    
    @Schema(description = "排序值")
    private Integer sort;
    
    @Schema(description = "销量")
    private Integer sales;
    
    @Schema(description = "浏览量")
    private Integer views;
    
    @Schema(description = "收藏量")
    private Integer favorites;
    
    @Schema(description = "评分")
    private BigDecimal rating;
    
    @Schema(description = "评价数量")
    private Integer reviewCount;
    
    @Schema(description = "是否推荐")
    private Boolean recommended;
    
    @Schema(description = "是否热销")
    private Boolean hot;
    
    @Schema(description = "是否新品")
    private Boolean newProduct;
    
    @Schema(description = "上架时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishTime;
    
    @Schema(description = "下架时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime unpublishTime;
    
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
    
    @Schema(description = "创建人")
    private String createBy;
    
    @Schema(description = "更新人")
    private String updateBy;
    
    /**
     * 计算可用库存
     */
    public Integer getAvailableStock() {
        if (stock == null || lockedStock == null) {
            return 0;
        }
        return stock - lockedStock;
    }
    
    /**
     * 获取状态名称
     */
    public String getStatusName() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "草稿";
            case 1:
                return "上架";
            case 2:
                return "下架";
            default:
                return "未知";
        }
    }
    
    /**
     * 判断是否有库存
     */
    public Boolean hasStock() {
        return getAvailableStock() > 0;
    }
    
    /**
     * 判断是否上架
     */
    public Boolean isPublished() {
        return status != null && status == 1;
    }
    
    /**
     * 判断是否可购买
     */
    public Boolean canPurchase() {
        return isPublished() && hasStock();
    }
}