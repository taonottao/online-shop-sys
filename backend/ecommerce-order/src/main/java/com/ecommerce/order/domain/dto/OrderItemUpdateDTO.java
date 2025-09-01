package com.ecommerce.order.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单项更新DTO
 * 用于接收更新订单项的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderItemUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单项ID
     */
    @NotNull(message = "订单项ID不能为空")
    private Long orderItemId;

    /**
     * 商品名称
     */
    @Size(max = 200, message = "商品名称长度不能超过200个字符")
    private String productName;

    /**
     * 商品图片
     */
    @Size(max = 500, message = "商品图片URL长度不能超过500个字符")
    private String productImage;

    /**
     * 商品编码
     */
    @Size(max = 50, message = "商品编码长度不能超过50个字符")
    private String productCode;

    /**
     * SKU编码
     */
    @Size(max = 50, message = "SKU编码长度不能超过50个字符")
    private String skuCode;

    /**
     * 商品规格
     */
    @Size(max = 200, message = "商品规格长度不能超过200个字符")
    private String productSpec;

    /**
     * 商品单价
     */
    @DecimalMin(value = "0.01", message = "商品单价必须大于0")
    private BigDecimal unitPrice;

    /**
     * 购买数量
     */
    @Min(value = 1, message = "购买数量必须大于0")
    private Integer quantity;

    /**
     * 小计金额
     */
    @DecimalMin(value = "0.01", message = "小计金额必须大于0")
    private BigDecimal totalAmount;

    /**
     * 优惠金额
     */
    @DecimalMin(value = "0", message = "优惠金额不能小于0")
    private BigDecimal discountAmount;

    /**
     * 实付金额
     */
    @DecimalMin(value = "0.01", message = "实付金额必须大于0")
    private BigDecimal actualAmount;

    // Getter and Setter methods
    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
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

    public String getProductSpec() {
        return productSpec;
    }

    public void setProductSpec(String productSpec) {
        this.productSpec = productSpec;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }
}