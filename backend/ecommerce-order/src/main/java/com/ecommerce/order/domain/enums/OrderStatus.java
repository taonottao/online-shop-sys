package com.ecommerce.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态枚举
 * 定义订单的各种状态及其流转
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {

    /**
     * 待付款
     */
    PENDING_PAYMENT(1, "待付款"),

    /**
     * 已付款，待发货
     */
    PAID(2, "已付款"),

    /**
     * 已发货，待收货
     */
    SHIPPED(3, "已发货"),

    /**
     * 已收货，待评价
     */
    DELIVERED(4, "已收货"),

    /**
     * 已完成
     */
    COMPLETED(5, "已完成"),

    /**
     * 已取消
     */
    CANCELLED(6, "已取消"),

    /**
     * 退款中
     */
    REFUNDING(7, "退款中"),

    /**
     * 已退款
     */
    REFUNDED(8, "已退款"),

    /**
     * 退货中
     */
    RETURNING(9, "退货中"),

    /**
     * 已退货
     */
    RETURNED(10, "已退货"),

    /**
     * 换货中
     */
    EXCHANGING(11, "换货中"),

    /**
     * 已换货
     */
    EXCHANGED(12, "已换货"),

    /**
     * 部分发货
     */
    PARTIAL_SHIPPED(13, "部分发货"),

    /**
     * 部分退款
     */
    PARTIAL_REFUNDED(14, "部分退款");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String description;



    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static OrderStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为待付款状态
     * 
     * @return 是否为待付款状态
     */
    public boolean isPendingPayment() {
        return this == PENDING_PAYMENT;
    }

    /**
     * 判断是否为已付款状态
     * 
     * @return 是否为已付款状态
     */
    public boolean isPaid() {
        return this == PAID;
    }

    /**
     * 判断是否为已发货状态
     * 
     * @return 是否为已发货状态
     */
    public boolean isShipped() {
        return this == SHIPPED;
    }

    /**
     * 判断是否为已收货状态
     * 
     * @return 是否为已收货状态
     */
    public boolean isDelivered() {
        return this == DELIVERED;
    }

    /**
     * 判断是否为已完成状态
     * 
     * @return 是否为已完成状态
     */
    public boolean isCompleted() {
        return this == COMPLETED;
    }

    /**
     * 判断是否为已取消状态
     * 
     * @return 是否为已取消状态
     */
    public boolean isCancelled() {
        return this == CANCELLED;
    }

    /**
     * 判断是否为退款相关状态
     * 
     * @return 是否为退款相关状态
     */
    public boolean isRefundRelated() {
        return this == REFUNDING || this == REFUNDED || this == PARTIAL_REFUNDED;
    }

    /**
     * 判断是否为退货相关状态
     * 
     * @return 是否为退货相关状态
     */
    public boolean isReturnRelated() {
        return this == RETURNING || this == RETURNED;
    }

    /**
     * 判断是否为换货相关状态
     * 
     * @return 是否为换货相关状态
     */
    public boolean isExchangeRelated() {
        return this == EXCHANGING || this == EXCHANGED;
    }

    /**
     * 判断是否为售后相关状态
     * 
     * @return 是否为售后相关状态
     */
    public boolean isAfterSaleRelated() {
        return isRefundRelated() || isReturnRelated() || isExchangeRelated();
    }

    /**
     * 判断是否可以取消订单
     * 只有待付款和已付款状态可以取消
     * 
     * @return 是否可以取消
     */
    public boolean canCancel() {
        return this == PENDING_PAYMENT || this == PAID;
    }

    /**
     * 判断是否可以付款
     * 只有待付款状态可以付款
     * 
     * @return 是否可以付款
     */
    public boolean canPay() {
        return this == PENDING_PAYMENT;
    }

    /**
     * 判断是否可以发货
     * 只有已付款状态可以发货
     * 
     * @return 是否可以发货
     */
    public boolean canShip() {
        return this == PAID;
    }

    /**
     * 判断是否可以确认收货
     * 只有已发货和部分发货状态可以确认收货
     * 
     * @return 是否可以确认收货
     */
    public boolean canConfirmDelivery() {
        return this == SHIPPED || this == PARTIAL_SHIPPED;
    }

    /**
     * 判断是否可以评价
     * 已收货和已完成状态可以评价
     * 
     * @return 是否可以评价
     */
    public boolean canReview() {
        return this == DELIVERED || this == COMPLETED;
    }

    /**
     * 判断是否可以申请退款
     * 已付款、已发货、已收货状态可以申请退款
     * 
     * @return 是否可以申请退款
     */
    public boolean canApplyRefund() {
        return this == PAID || this == SHIPPED || this == DELIVERED;
    }

    /**
     * 判断是否可以申请退货
     * 已收货状态可以申请退货
     * 
     * @return 是否可以申请退货
     */
    public boolean canApplyReturn() {
        return this == DELIVERED;
    }

    /**
     * 判断是否可以申请换货
     * 已收货状态可以申请换货
     * 
     * @return 是否可以申请换货
     */
    public boolean canApplyExchange() {
        return this == DELIVERED;
    }

    /**
     * 判断订单是否已结束
     * 已完成、已取消、已退款、已退货、已换货状态为已结束
     * 
     * @return 是否已结束
     */
    public boolean isFinished() {
        return this == COMPLETED || this == CANCELLED || this == REFUNDED || 
               this == RETURNED || this == EXCHANGED || this == PARTIAL_REFUNDED;
    }

    /**
     * 判断订单是否正在进行中
     * 
     * @return 是否正在进行中
     */
    public boolean isInProgress() {
        return !isFinished();
    }

    /**
     * 判断是否为正常完成状态
     * 
     * @return 是否为正常完成
     */
    public boolean isNormalCompleted() {
        return this == COMPLETED;
    }

    /**
     * 判断是否为异常结束状态
     * 
     * @return 是否为异常结束
     */
    public boolean isAbnormalFinished() {
        return this == CANCELLED || this == REFUNDED || this == RETURNED;
    }

    /**
     * 获取下一个可能的状态列表
     * 
     * @return 下一个可能的状态数组
     */
    public OrderStatus[] getNextPossibleStatuses() {
        switch (this) {
            case PENDING_PAYMENT:
                return new OrderStatus[]{PAID, CANCELLED};
            case PAID:
                return new OrderStatus[]{SHIPPED, PARTIAL_SHIPPED, CANCELLED, REFUNDING};
            case SHIPPED:
            case PARTIAL_SHIPPED:
                return new OrderStatus[]{DELIVERED, REFUNDING, RETURNING};
            case DELIVERED:
                return new OrderStatus[]{COMPLETED, REFUNDING, RETURNING, EXCHANGING};
            case REFUNDING:
                return new OrderStatus[]{REFUNDED, PARTIAL_REFUNDED};
            case RETURNING:
                return new OrderStatus[]{RETURNED};
            case EXCHANGING:
                return new OrderStatus[]{EXCHANGED};
            default:
                return new OrderStatus[]{};
        }
    }

    /**
     * 判断是否可以流转到目标状态
     * 
     * @param targetStatus 目标状态
     * @return 是否可以流转
     */
    public boolean canTransitionTo(OrderStatus targetStatus) {
        if (targetStatus == null) {
            return false;
        }
        OrderStatus[] nextStatuses = getNextPossibleStatuses();
        for (OrderStatus status : nextStatuses) {
            if (status == targetStatus) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        OrderStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }

    /**
     * 获取状态码
     * 
     * @return 状态码
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 获取状态描述
     * 
     * @return 状态描述
     */
    public String getDescription() {
        return description;
    }
}