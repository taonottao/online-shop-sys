package com.ecommerce.order.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单商品实体类
 * 对应数据库表：order_items
 * 存储订单中的具体商品信息
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_items")
public class OrderItem extends BaseEntity {

    /**
     * 订单ID
     * 关联订单表
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 商品ID
     * 关联商品表
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKU ID
     * 关联商品SKU表
     */
    @TableField("sku_id")
    private Long skuId;

    /**
     * 商品名称
     * 冗余存储，防止商品信息变更影响历史订单
     */
    @TableField("product_name")
    private String productName;

    /**
     * SKU名称
     * 包含规格信息的名称
     */
    @TableField("sku_name")
    private String skuName;

    /**
     * 商品图片
     * 冗余存储商品主图
     */
    @TableField("product_image")
    private String productImage;

    /**
     * 商品单价（分）
     * 下单时的商品价格
     */
    @TableField("price")
    private Long price;

    /**
     * 购买数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 小计金额（分）
     * 单价 × 数量
     */
    @TableField("total_amount")
    private Long totalAmount;

    /**
     * 规格属性
     * JSON格式存储，如：{"颜色":"黑色","内存":"256GB"}
     */
    @TableField("attributes")
    private String attributes;

    /**
     * 商品重量（克）
     * 单个商品的重量
     */
    @TableField("weight")
    private Integer weight;

    /**
     * 是否已评价
     * true-已评价，false-未评价
     */
    @TableField("is_reviewed")
    private Boolean isReviewed;

    /**
     * 退款状态
     * 0-无退款，1-退款中，2-已退款，3-退款失败
     */
    @TableField("refund_status")
    private Integer refundStatus;

    /**
     * 退款金额（分）
     */
    @TableField("refund_amount")
    private Long refundAmount;

    // 手动添加getter/setter方法以解决编译问题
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

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getAttributes() {
        return attributes;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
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

    public Long getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(Long refundAmount) {
        this.refundAmount = refundAmount;
    }
}