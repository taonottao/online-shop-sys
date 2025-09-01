package com.ecommerce.order.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车统计VO
 * 用于返回购物车统计信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CartStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 购物车商品总数量
     */
    private Integer totalQuantity;

    /**
     * 购物车商品种类数
     */
    private Integer totalItems;

    /**
     * 购物车商品总金额
     */
    private BigDecimal totalAmount;

    /**
     * 选中商品数量
     */
    private Integer selectedQuantity;

    /**
     * 选中商品种类数
     */
    private Integer selectedItems;

    /**
     * 选中商品总金额
     */
    private BigDecimal selectedAmount;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 运费
     */
    private BigDecimal shippingFee;

    /**
     * 实付金额
     */
    private BigDecimal actualAmount;

    /**
     * 是否全选
     */
    private Boolean allSelected;

    /**
     * 可用优惠券数量
     */
    private Integer availableCouponCount;

    /**
     * 积分可抵扣金额
     */
    private BigDecimal pointsDeductibleAmount;

    /**
     * 今日加入购物车商品数量
     */
    private Long todayCount;

    // Getter and Setter methods
    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getSelectedQuantity() {
        return selectedQuantity;
    }

    public void setSelectedQuantity(Integer selectedQuantity) {
        this.selectedQuantity = selectedQuantity;
    }

    public Integer getSelectedItems() {
        return selectedItems;
    }

    public void setSelectedItems(Integer selectedItems) {
        this.selectedItems = selectedItems;
    }

    public BigDecimal getSelectedAmount() {
        return selectedAmount;
    }

    public void setSelectedAmount(BigDecimal selectedAmount) {
        this.selectedAmount = selectedAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(BigDecimal shippingFee) {
        this.shippingFee = shippingFee;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    public Boolean getAllSelected() {
        return allSelected;
    }

    public void setAllSelected(Boolean allSelected) {
        this.allSelected = allSelected;
    }

    public Integer getAvailableCouponCount() {
        return availableCouponCount;
    }

    public void setAvailableCouponCount(Integer availableCouponCount) {
        this.availableCouponCount = availableCouponCount;
    }

    public BigDecimal getPointsDeductibleAmount() {
        return pointsDeductibleAmount;
    }

    public void setPointsDeductibleAmount(BigDecimal pointsDeductibleAmount) {
        this.pointsDeductibleAmount = pointsDeductibleAmount;
    }

    public Long getTodayCount() {
        return todayCount;
    }

    public void setTodayCount(Long todayCount) {
        this.todayCount = todayCount;
    }
}