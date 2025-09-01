package com.ecommerce.order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 购物车视图对象
 * 用于返回购物车信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CartVO {

    /**
     * 购物车ID
     */
    private Long cartId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 商品图片
     */
    private String productImage;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 商品单价
     */
    private BigDecimal price;

    /**
     * 商品单价（格式化）
     */
    private String priceFormatted;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 原价（格式化）
     */
    private String originalPriceFormatted;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;

    /**
     * 小计金额（格式化）
     */
    private String subtotalFormatted;

    /**
     * 规格属性
     * 解析后的规格属性Map，如：{"颜色": "红色", "尺寸": "L"}
     */
    private Map<String, String> attributes;

    /**
     * 规格属性描述
     * 格式化后的规格描述，如：红色/L
     */
    private String attributesDesc;

    /**
     * 是否选中
     */
    private Boolean isSelected;

    /**
     * 商品状态
     * 0-下架，1-上架
     */
    private Integer productStatus;

    /**
     * 商品状态描述
     */
    private String productStatusDesc;

    /**
     * SKU状态
     * 0-禁用，1-启用
     */
    private Integer skuStatus;

    /**
     * SKU状态描述
     */
    private String skuStatusDesc;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 是否有库存
     */
    private Boolean hasStock;

    /**
     * 库存状态描述
     * 如：现货、库存不足、缺货等
     */
    private String stockStatusDesc;

    /**
     * 最大购买数量
     * 基于库存和限购规则计算的最大可购买数量
     */
    private Integer maxQuantity;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 品牌ID
     */
    private Long brandId;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 添加时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 是否可购买
     * 综合商品状态、SKU状态、库存等因素判断
     */
    private Boolean canBuy;

    /**
     * 不可购买原因
     * 当canBuy为false时的具体原因
     */
    private String cannotBuyReason;

    /**
     * 商品链接
     * 商品详情页链接
     */
    private String productUrl;

    /**
     * 是否包邮
     */
    private Boolean isFreeShipping;

    /**
     * 预计运费
     * 该商品的预计运费
     */
    private BigDecimal estimatedShippingFee;

    /**
     * 预计运费（格式化）
     */
    private String estimatedShippingFeeFormatted;

    /**
     * 商品重量（克）
     */
    private Integer weight;

    /**
     * 总重量（克）
     * 单个商品重量 * 数量
     */
    private Integer totalWeight;

    /**
     * 优惠信息
     * 该商品可享受的优惠信息
     */
    private String promotionInfo;

    /**
     * 是否为新品
     */
    private Boolean isNew;

    /**
     * 是否为热销商品
     */
    private Boolean isHot;

    /**
     * 商品标签
     * 如：新品、热销、限时特价等
     */
    private String tags;

    /**
     * 商品价格
     * 从商品服务获取的实时价格
     */
    private BigDecimal productPrice;

    /**
     * 商品库存
     * 从商品服务获取的实时库存
     */
    private Integer productStock;

    // Getter and Setter methods
    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getPriceFormatted() {
        return priceFormatted;
    }

    public void setPriceFormatted(String priceFormatted) {
        this.priceFormatted = priceFormatted;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getOriginalPriceFormatted() {
        return originalPriceFormatted;
    }

    public void setOriginalPriceFormatted(String originalPriceFormatted) {
        this.originalPriceFormatted = originalPriceFormatted;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getSubtotalFormatted() {
        return subtotalFormatted;
    }

    public void setSubtotalFormatted(String subtotalFormatted) {
        this.subtotalFormatted = subtotalFormatted;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    public String getAttributesDesc() {
        return attributesDesc;
    }

    public void setAttributesDesc(String attributesDesc) {
        this.attributesDesc = attributesDesc;
    }

    public Boolean getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(Boolean isSelected) {
        this.isSelected = isSelected;
    }

    public Integer getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(Integer productStatus) {
        this.productStatus = productStatus;
    }

    public String getProductStatusDesc() {
        return productStatusDesc;
    }

    public void setProductStatusDesc(String productStatusDesc) {
        this.productStatusDesc = productStatusDesc;
    }

    public Integer getSkuStatus() {
        return skuStatus;
    }

    public void setSkuStatus(Integer skuStatus) {
        this.skuStatus = skuStatus;
    }

    public String getSkuStatusDesc() {
        return skuStatusDesc;
    }

    public void setSkuStatusDesc(String skuStatusDesc) {
        this.skuStatusDesc = skuStatusDesc;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Boolean getHasStock() {
        return hasStock;
    }

    public void setHasStock(Boolean hasStock) {
        this.hasStock = hasStock;
    }

    public String getStockStatusDesc() {
        return stockStatusDesc;
    }

    public void setStockStatusDesc(String stockStatusDesc) {
        this.stockStatusDesc = stockStatusDesc;
    }

    public Integer getMaxQuantity() {
        return maxQuantity;
    }

    public void setMaxQuantity(Integer maxQuantity) {
        this.maxQuantity = maxQuantity;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Boolean getCanBuy() {
        return canBuy;
    }

    public void setCanBuy(Boolean canBuy) {
        this.canBuy = canBuy;
    }

    public String getCannotBuyReason() {
        return cannotBuyReason;
    }

    public void setCannotBuyReason(String cannotBuyReason) {
        this.cannotBuyReason = cannotBuyReason;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public Boolean getIsFreeShipping() {
        return isFreeShipping;
    }

    public void setIsFreeShipping(Boolean isFreeShipping) {
        this.isFreeShipping = isFreeShipping;
    }

    public BigDecimal getEstimatedShippingFee() {
        return estimatedShippingFee;
    }

    public void setEstimatedShippingFee(BigDecimal estimatedShippingFee) {
        this.estimatedShippingFee = estimatedShippingFee;
    }

    public String getEstimatedShippingFeeFormatted() {
        return estimatedShippingFeeFormatted;
    }

    public void setEstimatedShippingFeeFormatted(String estimatedShippingFeeFormatted) {
        this.estimatedShippingFeeFormatted = estimatedShippingFeeFormatted;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Integer getTotalWeight() {
        return totalWeight;
    }

    public void setTotalWeight(Integer totalWeight) {
        this.totalWeight = totalWeight;
    }

    public String getPromotionInfo() {
        return promotionInfo;
    }

    public void setPromotionInfo(String promotionInfo) {
        this.promotionInfo = promotionInfo;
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

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public Integer getProductStock() {
        return productStock;
    }

    public void setProductStock(Integer productStock) {
        this.productStock = productStock;
    }
}