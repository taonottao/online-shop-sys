package com.ecommerce.order.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 购物车更新数据传输对象
 * 用于接收更新购物车商品时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CartUpdateDTO {

    /**
     * 购物车ID
     * 必填，要更新的购物车记录ID
     */
    @NotNull(message = "购物车ID不能为空")
    private Long cartId;

    /**
     * 用户ID
     * 必填，购物车所属用户ID（用于权限校验）
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 商品数量
     * 可选，更新的商品数量
     */
    @Min(value = 1, message = "商品数量必须大于0")
    private Integer quantity;

    /**
     * 是否选中
     * 可选，是否选中该商品
     */
    private Boolean selected;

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