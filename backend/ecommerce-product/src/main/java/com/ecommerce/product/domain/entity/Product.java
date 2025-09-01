package com.ecommerce.product.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;

import java.math.BigDecimal;

/**
 * 商品实体类
 * 对应数据库表：products
 * 
 * @author ecommerce-system
 * @since 2024
 */
@TableName("products")
public class Product extends BaseEntity {

    /**
     * 商品名称
     */
    @TableField("name")
    private String name;

    /**
     * 商品副标题
     * 商品的简短描述或卖点
     */
    @TableField("subtitle")
    private String subtitle;

    /**
     * 商品编码
     * 商品的唯一标识码
     */
    @TableField("product_code")
    private String productCode;

    /**
     * 分类ID
     * 关联商品分类表
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 品牌ID
     * 关联品牌表
     */
    @TableField("brand_id")
    private Long brandId;

    /**
     * 商品主图
     * 商品的主要展示图片URL
     */
    @TableField("main_image")
    private String mainImage;

    /**
     * 商品图片集合
     * 多张商品图片URL，用逗号分隔
     */
    @TableField("images")
    private String images;

    /**
     * 商品详情
     * 富文本格式的商品详细描述
     */
    @TableField("detail")
    private String detail;

    /**
     * 商品价格（分）
     * 使用分为单位避免精度问题
     */
    @TableField("price")
    private Long price;

    /**
     * 商品原价（分）
     * 用于显示折扣信息
     */
    @TableField("original_price")
    private Long originalPrice;

    /**
     * 商品成本价（分）
     * 用于利润计算
     */
    @TableField("cost_price")
    private Long costPrice;

    /**
     * 库存数量
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 锁定库存
     * 已下单但未支付的商品数量
     */
    @TableField("locked_stock")
    private Integer lockedStock;

    /**
     * 预警库存
     * 当库存低于此值时发出预警
     */
    @TableField("warning_stock")
    private Integer warningStock;

    /**
     * 商品重量（克）
     * 用于计算运费
     */
    @TableField("weight")
    private Integer weight;

    /**
     * 商品体积（立方厘米）
     * 用于计算运费和仓储
     */
    @TableField("volume")
    private Integer volume;

    /**
     * 商品状态
     * 0-下架，1-上架，2-预售
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否推荐
     * true-推荐商品，false-普通商品
     */
    @TableField("is_recommended")
    private Boolean isRecommended;

    /**
     * 是否新品
     * true-新品，false-非新品
     */
    @TableField("is_new")
    private Boolean isNew;

    /**
     * 是否热销
     * true-热销商品，false-普通商品
     */
    @TableField("is_hot")
    private Boolean isHot;

    /**
     * 销量
     * 商品的总销售数量
     */
    @TableField("sales_count")
    private Integer salesCount;

    /**
     * 浏览量
     * 商品的总浏览次数
     */
    @TableField("view_count")
    private Integer viewCount;

    /**
     * 收藏量
     * 商品的总收藏次数
     */
    @TableField("favorite_count")
    private Integer favoriteCount;

    /**
     * 评价数量
     * 商品的总评价次数
     */
    @TableField("review_count")
    private Integer reviewCount;

    /**
     * 平均评分
     * 商品的平均评分（1-5分）
     */
    @TableField("average_rating")
    private BigDecimal averageRating;

    /**
     * 排序号
     * 数值越小排序越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * SEO关键词
     * 用于搜索引擎优化
     */
    @TableField("seo_keywords")
    private String seoKeywords;

    /**
     * SEO描述
     * 用于搜索引擎优化
     */
    @TableField("seo_description")
    private String seoDescription;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    // Getter and Setter methods

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public String getMainImage() {
        return mainImage;
    }

    public void setMainImage(String mainImage) {
        this.mainImage = mainImage;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }

    public Long getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(Long originalPrice) {
        this.originalPrice = originalPrice;
    }

    public Long getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(Long costPrice) {
        this.costPrice = costPrice;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getLockedStock() {
        return lockedStock;
    }

    public void setLockedStock(Integer lockedStock) {
        this.lockedStock = lockedStock;
    }

    public Integer getWarningStock() {
        return warningStock;
    }

    public void setWarningStock(Integer warningStock) {
        this.warningStock = warningStock;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Integer getVolume() {
        return volume;
    }

    public void setVolume(Integer volume) {
        this.volume = volume;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Boolean getIsRecommended() {
        return isRecommended;
    }

    public void setIsRecommended(Boolean isRecommended) {
        this.isRecommended = isRecommended;
    }

    public Boolean getIsNew() {
        return isNew;
    }

    public void setIsNew(Boolean isNew) {
        this.isNew = isNew;
    }

    public Boolean getIsHot() {
        return isHot;
    }

    public void setIsHot(Boolean isHot) {
        this.isHot = isHot;
    }

    public Integer getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Integer salesCount) {
        this.salesCount = salesCount;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(Integer favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    public BigDecimal getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public void setSeoDescription(String seoDescription) {
        this.seoDescription = seoDescription;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}