package com.ecommerce.order.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 购物车添加数据传输对象
 * 用于接收添加商品到购物车时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CartAddDTO {

    /**
     * 用户ID
     * 必填，添加商品到购物车的用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 商品ID
     * 必填，要添加的商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * SKU ID
     * 可选，如果商品有多个规格则必填
     */
    private Long skuId;

    /**
     * 商品数量
     * 必填，添加的商品数量，默认为1
     */
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于0")
    private Integer quantity = 1;

    /**
     * 是否选中
     * 可选，添加到购物车时是否默认选中，默认为true
     */
    private Boolean selected = true;

    // Getter and Setter methods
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Boolean getSelected() {
        return selected;
    }

    public void setSelected(Boolean selected) {
        this.selected = selected;
    }
}