package com.ecommerce.payment.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付状态枚举
 * 定义支付的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum PaymentStatus {

    /**
     * 待支付
     */
    PENDING(1, "待支付"),

    /**
     * 支付中
     */
    PROCESSING(2, "支付中"),

    /**
     * 支付成功
     */
    SUCCESS(3, "支付成功"),

    /**
     * 支付失败
     */
    FAILED(4, "支付失败"),

    /**
     * 支付超时
     */
    TIMEOUT(5, "支付超时"),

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
     * 部分退款
     */
    PARTIAL_REFUNDED(9, "部分退款"),

    /**
     * 退款失败
     */
    REFUND_FAILED(10, "退款失败");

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
    public static PaymentStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PaymentStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为待支付状态
     * 
     * @return 是否为待支付状态
     */
    public boolean isPending() {
        return this == PENDING;
    }

    /**
     * 判断是否为支付中状态
     * 
     * @return 是否为支付中状态
     */
    public boolean isProcessing() {
        return this == PROCESSING;
    }

    /**
     * 判断是否为支付成功状态
     * 
     * @return 是否为支付成功状态
     */
    public boolean isSuccess() {
        return this == SUCCESS;
    }

    /**
     * 判断是否为支付失败状态
     * 
     * @return 是否为支付失败状态
     */
    public boolean isFailed() {
        return this == FAILED;
    }

    /**
     * 判断是否为支付超时状态
     * 
     * @return 是否为支付超时状态
     */
    public boolean isTimeout() {
        return this == TIMEOUT;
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
     * 判断是否为退款中状态
     * 
     * @return 是否为退款中状态
     */
    public boolean isRefunding() {
        return this == REFUNDING;
    }

    /**
     * 判断是否为已退款状态
     * 
     * @return 是否为已退款状态
     */
    public boolean isRefunded() {
        return this == REFUNDED;
    }

    /**
     * 判断是否为部分退款状态
     * 
     * @return 是否为部分退款状态
     */
    public boolean isPartialRefunded() {
        return this == PARTIAL_REFUNDED;
    }

    /**
     * 判断是否为退款失败状态
     * 
     * @return 是否为退款失败状态
     */
    public boolean isRefundFailed() {
        return this == REFUND_FAILED;
    }

    /**
     * 判断是否为进行中状态（待支付或支付中）
     * 
     * @return 是否为进行中状态
     */
    public boolean isInProgress() {
        return this == PENDING || this == PROCESSING;
    }

    /**
     * 判断是否为最终状态（不会再变化的状态）
     * 
     * @return 是否为最终状态
     */
    public boolean isFinalStatus() {
        return this == SUCCESS || this == FAILED || this == TIMEOUT || 
               this == CANCELLED || this == REFUNDED || this == PARTIAL_REFUNDED;
    }

    /**
     * 判断是否为失败相关状态
     * 
     * @return 是否为失败相关状态
     */
    public boolean isFailureRelated() {
        return this == FAILED || this == TIMEOUT || this == CANCELLED || this == REFUND_FAILED;
    }

    /**
     * 判断是否为成功相关状态
     * 
     * @return 是否为成功相关状态
     */
    public boolean isSuccessRelated() {
        return this == SUCCESS;
    }

    /**
     * 判断是否为退款相关状态
     * 
     * @return 是否为退款相关状态
     */
    public boolean isRefundRelated() {
        return this == REFUNDING || this == REFUNDED || this == PARTIAL_REFUNDED || this == REFUND_FAILED;
    }

    /**
     * 判断是否可以取消支付
     * 待支付状态可以取消
     * 
     * @return 是否可以取消支付
     */
    public boolean canCancel() {
        return this == PENDING;
    }

    /**
     * 判断是否可以发起支付
     * 待支付状态可以发起支付
     * 
     * @return 是否可以发起支付
     */
    public boolean canPay() {
        return this == PENDING;
    }

    /**
     * 判断是否可以申请退款
     * 支付成功状态可以申请退款
     * 
     * @return 是否可以申请退款
     */
    public boolean canRefund() {
        return this == SUCCESS || this == PARTIAL_REFUNDED;
    }

    /**
     * 判断是否可以重新支付
     * 支付失败、支付超时、已取消状态可以重新支付
     * 
     * @return 是否可以重新支付
     */
    public boolean canRetryPayment() {
        return this == FAILED || this == TIMEOUT || this == CANCELLED;
    }

    /**
     * 判断支付是否已完成（成功或失败）
     * 
     * @return 支付是否已完成
     */
    public boolean isCompleted() {
        return this == SUCCESS || isFailureRelated();
    }

    /**
     * 获取下一个可能的状态列表
     * 
     * @return 下一个可能的状态数组
     */
    public PaymentStatus[] getNextPossibleStatuses() {
        switch (this) {
            case PENDING:
                return new PaymentStatus[]{PROCESSING, CANCELLED, TIMEOUT};
            case PROCESSING:
                return new PaymentStatus[]{SUCCESS, FAILED, TIMEOUT};
            case SUCCESS:
                return new PaymentStatus[]{REFUNDING};
            case REFUNDING:
                return new PaymentStatus[]{REFUNDED, PARTIAL_REFUNDED, REFUND_FAILED};
            case PARTIAL_REFUNDED:
                return new PaymentStatus[]{REFUNDING};
            case REFUND_FAILED:
                return new PaymentStatus[]{REFUNDING};
            default:
                return new PaymentStatus[]{};
        }
    }

    /**
     * 判断是否可以流转到目标状态
     * 
     * @param targetStatus 目标状态
     * @return 是否可以流转
     */
    public boolean canTransitionTo(PaymentStatus targetStatus) {
        if (targetStatus == null) {
            return false;
        }
        PaymentStatus[] nextStatuses = getNextPossibleStatuses();
        for (PaymentStatus status : nextStatuses) {
            if (status == targetStatus) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取状态的优先级
     * 数值越大优先级越高，用于状态排序
     * 
     * @return 状态优先级
     */
    public int getPriority() {
        switch (this) {
            case PROCESSING:
                return 10;
            case PENDING:
                return 9;
            case REFUNDING:
                return 8;
            case SUCCESS:
                return 7;
            case PARTIAL_REFUNDED:
                return 6;
            case REFUNDED:
                return 5;
            case FAILED:
                return 4;
            case TIMEOUT:
                return 3;
            case CANCELLED:
                return 2;
            case REFUND_FAILED:
                return 1;
            default:
                return 0;
        }
    }

    /**
     * 比较状态优先级
     * 
     * @param other 其他支付状态
     * @return 当前状态优先级是否高于其他状态
     */
    public boolean isHigherPriorityThan(PaymentStatus other) {
        return other != null && this.getPriority() > other.getPriority();
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        PaymentStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }
}