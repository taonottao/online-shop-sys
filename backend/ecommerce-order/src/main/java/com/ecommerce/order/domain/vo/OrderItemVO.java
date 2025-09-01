package com.ecommerce.order.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 订单商品视图对象
 * 用于返回订单中的商品信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderItemVO {

    /**
     * 订单商品ID
     */
    private Long orderItemId;

    /**
     * 订单ID
     */
    private Long orderId;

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
    private BigDecimal unitPrice;

    /**
     * 商品单价（格式化）
     */
    private String unitPriceFormatted;

    /**
     * 购买数量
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
     * 商品重量（克）
     */
    private Integer weight;

    /**
     * 总重量（克）
     * 单个商品重量 * 数量
     */
    private Integer totalWeight;

    /**
     * 是否已评价
     */
    private Boolean isReviewed;

    /**
     * 退款状态
     * 0-无退款，1-退款中，2-已退款，3-退款失败
     */
    private Integer refundStatus;

    /**
     * 退款状态描述
     */
    private String refundStatusDesc;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款金额（格式化）
     */
    private String refundAmountFormatted;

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
     * 是否可以评价
     */
    private Boolean canReview;

    /**
     * 是否可以申请退款
     */
    private Boolean canRefund;

    /**
     * 是否可以再次购买
     */
    private Boolean canBuyAgain;

    /**
     * 商品当前价格
     * 用于显示"再次购买"时的当前价格对比
     */
    private BigDecimal currentPrice;

    /**
     * 商品当前价格（格式化）
     */
    private String currentPriceFormatted;

    /**
     * 价格变化
     * 相对于购买时的价格变化，正数表示涨价，负数表示降价
     */
    private BigDecimal priceChange;

    /**
     * 价格变化（格式化）
     */
    private String priceChangeFormatted;

    /**
     * 价格变化描述
     * 如："价格上涨￥10.00"、"价格下降￥5.00"、"价格无变化"
     */
    private String priceChangeDesc;

    /**
     * 商品链接
     * 商品详情页链接
     */
    private String productUrl;

    /**
     * 售后服务
     * 该商品支持的售后服务
     */
    private String afterSaleService;

    /**
     * 商品描述
     * 商品的详细描述信息
     */
    private String productDescription;

    // Getter and Setter methods
    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getUnitPriceFormatted() {
        return unitPriceFormatted;
    }

    public void setUnitPriceFormatted(String unitPriceFormatted) {
        this.unitPriceFormatted = unitPriceFormatted;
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

    public Boolean getIsReviewed() {
        return isReviewed;
    }

    public void setIsReviewed(Boolean isReviewed) {
        this.isReviewed = isReviewed;
    }

    public Integer getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getRefundStatusDesc() {
        return refundStatusDesc;
    }

    public void setRefundStatusDesc(String refundStatusDesc) {
        this.refundStatusDesc = refundStatusDesc;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRefundAmountFormatted() {
        return refundAmountFormatted;
    }

    public void setRefundAmountFormatted(String refundAmountFormatted) {
        this.refundAmountFormatted = refundAmountFormatted;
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

    public Boolean getCanReview() {
        return canReview;
    }

    public void setCanReview(Boolean canReview) {
        this.canReview = canReview;
    }

    public Boolean getCanRefund() {
        return canRefund;
    }

    public void setCanRefund(Boolean canRefund) {
        this.canRefund = canRefund;
    }

    public Boolean getCanBuyAgain() {
        return canBuyAgain;
    }

    public void setCanBuyAgain(Boolean canBuyAgain) {
        this.canBuyAgain = canBuyAgain;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public String getCurrentPriceFormatted() {
        return currentPriceFormatted;
    }

    public void setCurrentPriceFormatted(String currentPriceFormatted) {
        this.currentPriceFormatted = currentPriceFormatted;
    }

    public BigDecimal getPriceChange() {
        return priceChange;
    }

    public void setPriceChange(BigDecimal priceChange) {
        this.priceChange = priceChange;
    }

    public String getPriceChangeFormatted() {
        return priceChangeFormatted;
    }

    public void setPriceChangeFormatted(String priceChangeFormatted) {
        this.priceChangeFormatted = priceChangeFormatted;
    }

    public String getPriceChangeDesc() {
        return priceChangeDesc;
    }

    public void setPriceChangeDesc(String priceChangeDesc) {
        this.priceChangeDesc = priceChangeDesc;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public String getAfterSaleService() {
        return afterSaleService;
    }

    public void setAfterSaleService(String afterSaleService) {
        this.afterSaleService = afterSaleService;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }
}