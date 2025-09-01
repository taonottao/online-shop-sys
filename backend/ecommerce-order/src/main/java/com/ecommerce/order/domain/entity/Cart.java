package com.ecommerce.order.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 购物车实体类
 * 对应数据库表：carts
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("carts")
public class Cart extends BaseEntity {

    /**
     * 用户ID
     * 关联用户表
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 商品ID
     * 关联商品表
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKU ID
     * 关联商品SKU表，具体到某个规格
     */
    @TableField("sku_id")
    private Long skuId;

    /**
     * 商品数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 是否选中
     * true-选中（参与结算），false-未选中
     */
    @TableField("selected")
    private Boolean selected;

    /**
     * 加入购物车时的价格（分）
     * 记录用户加入购物车时的商品价格，用于价格变动提醒
     */
    @TableField("price")
    private Long price;

    /**
     * 设置创建时间
     * 兼容性方法，实际设置createdTime
     */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.setCreatedTime(createTime);
    }

    /**
     * 设置更新时间
     * 兼容性方法，实际设置updatedTime
     */
    public void setUpdateTime(java.time.LocalDateTime updateTime) {
        this.setUpdatedTime(updateTime);
    }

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

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }
}