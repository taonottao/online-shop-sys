package com.ecommerce.product.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品信息视图对象
 * 用于返回商品信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductVO {

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 分类路径
     * 如：数码产品 > 手机 > 智能手机
     */
    private String categoryPath;

    /**
     * 品牌ID
     */
    private Long brandId;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 品牌LOGO
     */
    private String brandLogo;

    /**
     * 商品主图
     */
    private String mainImage;

    /**
     * 商品图片集合
     */
    private List<String> images;

    /**
     * 商品详情
     */
    private String detail;

    /**
     * 商品价格
     */
    private BigDecimal price;

    /**
     * 商品价格（格式化）
     * 如：￥199.00
     */
    private String priceFormatted;

    /**
     * 原价
     * 用于显示划线价格
     */
    private BigDecimal originalPrice;

    /**
     * 原价（格式化）
     */
    private String originalPriceFormatted;

    /**
     * 折扣
     * 如：8.5折
     */
    private String discount;

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 商品状态
     * 0-下架，1-上架
     */
    private Integer status;

    /**
     * 商品状态描述
     */
    private String statusDesc;

    /**
     * 销量
     */
    private Integer sales;

    /**
     * 浏览量
     */
    private Integer views;

    /**
     * 收藏量
     */
    private Integer favorites;

    /**
     * 评价数量
     */
    private Integer reviewCount;

    /**
     * 平均评分
     */
    private BigDecimal avgRating;

    /**
     * 平均评分（格式化）
     * 如：4.5分
     */
    private String avgRatingFormatted;

    /**
     * 好评率
     * 如：95%
     */
    private String goodRateFormatted;

    /**
     * 商品重量（克）
     */
    private Integer weight;

    /**
     * 商品体积（立方厘米）
     */
    private Integer volume;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 商品标签
     */
    private List<String> tags;

    /**
     * 是否新品
     */
    private Boolean isNew;

    /**
     * 是否热销
     */
    private Boolean isHot;

    /**
     * 是否推荐
     */
    private Boolean isRecommend;

    /**
     * 是否包邮
     */
    private Boolean isFreeShipping;

    /**
     * 是否有库存
     */
    private Boolean hasStock;

    /**
     * 是否已收藏
     * 当前用户是否已收藏该商品
     */
    private Boolean isFavorited;

    /**
     * 商品SKU列表
     */
    private List<ProductSkuVO> skuList;

    /**
     * 商品规格属性
     * 用于前端展示规格选择器
     */
    private List<ProductAttributeVO> attributes;

    /**
     * 最低价格
     * 当商品有多个SKU时，显示最低价格
     */
    private BigDecimal minPrice;

    /**
     * 最高价格
     * 当商品有多个SKU时，显示最高价格
     */
    private BigDecimal maxPrice;

    /**
     * 价格区间（格式化）
     * 如：￥199.00-￥299.00
     */
    private String priceRange;

    /**
     * 商品详情图片列表
     */
    private List<String> detailImages;

    /**
     * 商品参数
     * 商品的详细参数信息
     */
    private List<ProductParameterVO> parameters;

    /**
     * 商品服务
     * 如：7天无理由退货、正品保证等
     */
    private List<String> services;

    /**
     * 获取商品名称
     * 兼容性方法，返回productName
     */
    public String getName() {
        return this.productName;
    }

    /**
     * 获取商品描述
     * 兼容性方法，返回detail
     */
    public String getDescription() {
        return this.detail;
    }
}