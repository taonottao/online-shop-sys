package com.ecommerce.order.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单统计VO
 * 用于返回订单统计信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总订单数
     */
    private Integer totalOrderCount;

    /**
     * 待付款订单数
     */
    private Integer pendingPaymentCount;

    /**
     * 待发货订单数
     */
    private Integer pendingShippingCount;

    /**
     * 待收货订单数
     */
    private Integer pendingReceiveCount;

    /**
     * 已完成订单数
     */
    private Integer completedCount;

    /**
     * 已取消订单数
     */
    private Integer cancelledCount;

    /**
     * 总销售金额
     */
    private BigDecimal totalSalesAmount;

    /**
     * 今日销售金额
     */
    private BigDecimal todaySalesAmount;

    /**
     * 本月销售金额
     */
    private BigDecimal monthSalesAmount;

    /**
     * 今日订单数
     */
    private Integer todayOrderCount;

    /**
     * 本月订单数
     */
    private Integer monthOrderCount;

    /**
     * 平均订单金额
     */
    private BigDecimal avgOrderAmount;

    /**
     * 最高订单金额
     */
    private BigDecimal maxOrderAmount;

    /**
     * 总优惠金额
     */
    private BigDecimal totalDiscountAmount;

    /**
     * 总运费
     */
    private BigDecimal totalShippingFee;

    /**
     * 订单转化率
     */
    private BigDecimal conversionRate;

    /**
     * 复购率
     */
    private BigDecimal repurchaseRate;

    // Getter and Setter methods
    public Integer getTotalOrderCount() {
        return totalOrderCount;
    }

    public void setTotalOrderCount(Integer totalOrderCount) {
        this.totalOrderCount = totalOrderCount;
    }

    public Integer getPendingPaymentCount() {
        return pendingPaymentCount;
    }

    public void setPendingPaymentCount(Integer pendingPaymentCount) {
        this.pendingPaymentCount = pendingPaymentCount;
    }

    public Integer getPendingShippingCount() {
        return pendingShippingCount;
    }

    public void setPendingShippingCount(Integer pendingShippingCount) {
        this.pendingShippingCount = pendingShippingCount;
    }

    public Integer getPendingReceiveCount() {
        return pendingReceiveCount;
    }

    public void setPendingReceiveCount(Integer pendingReceiveCount) {
        this.pendingReceiveCount = pendingReceiveCount;
    }

    public Integer getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(Integer completedCount) {
        this.completedCount = completedCount;
    }

    public Integer getCancelledCount() {
        return cancelledCount;
    }

    public void setCancelledCount(Integer cancelledCount) {
        this.cancelledCount = cancelledCount;
    }

    public BigDecimal getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(BigDecimal totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public BigDecimal getTodaySalesAmount() {
        return todaySalesAmount;
    }

    public void setTodaySalesAmount(BigDecimal todaySalesAmount) {
        this.todaySalesAmount = todaySalesAmount;
    }

    public BigDecimal getMonthSalesAmount() {
        return monthSalesAmount;
    }

    public void setMonthSalesAmount(BigDecimal monthSalesAmount) {
        this.monthSalesAmount = monthSalesAmount;
    }

    public Integer getTodayOrderCount() {
        return todayOrderCount;
    }

    public void setTodayOrderCount(Integer todayOrderCount) {
        this.todayOrderCount = todayOrderCount;
    }

    public Integer getMonthOrderCount() {
        return monthOrderCount;
    }

    public void setMonthOrderCount(Integer monthOrderCount) {
        this.monthOrderCount = monthOrderCount;
    }

    public BigDecimal getAvgOrderAmount() {
        return avgOrderAmount;
    }

    public void setAvgOrderAmount(BigDecimal avgOrderAmount) {
        this.avgOrderAmount = avgOrderAmount;
    }

    public BigDecimal getMaxOrderAmount() {
        return maxOrderAmount;
    }

    public void setMaxOrderAmount(BigDecimal maxOrderAmount) {
        this.maxOrderAmount = maxOrderAmount;
    }

    public BigDecimal getTotalDiscountAmount() {
        return totalDiscountAmount;
    }

    public void setTotalDiscountAmount(BigDecimal totalDiscountAmount) {
        this.totalDiscountAmount = totalDiscountAmount;
    }

    public BigDecimal getTotalShippingFee() {
        return totalShippingFee;
    }

    public void setTotalShippingFee(BigDecimal totalShippingFee) {
        this.totalShippingFee = totalShippingFee;
    }

    public BigDecimal getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(BigDecimal conversionRate) {
        this.conversionRate = conversionRate;
    }

    public BigDecimal getRepurchaseRate() {
        return repurchaseRate;
    }

    public void setRepurchaseRate(BigDecimal repurchaseRate) {
        this.repurchaseRate = repurchaseRate;
    }
}