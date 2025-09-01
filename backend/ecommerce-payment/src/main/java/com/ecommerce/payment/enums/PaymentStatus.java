package com.ecommerce.payment.enums;

/**
 * 支付状态枚举
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public enum PaymentStatus {
    
    /**
     * 待支付
     */
    PENDING("PENDING", "待支付"),
    
    /**
     * 支付中
     */
    PROCESSING("PROCESSING", "支付中"),
    
    /**
     * 支付成功
     */
    SUCCESS("SUCCESS", "支付成功"),
    
    /**
     * 支付失败
     */
    FAILED("FAILED", "支付失败"),
    
    /**
     * 已取消
     */
    CANCELLED("CANCELLED", "已取消"),
    
    /**
     * 已退款
     */
    REFUNDED("REFUNDED", "已退款"),
    
    /**
     * 部分退款
     */
    PARTIAL_REFUNDED("PARTIAL_REFUNDED", "部分退款");
    
    private final String code;
    private final String description;
    
    PaymentStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据代码获取枚举
     * 
     * @param code 状态代码
     * @return 支付状态枚举
     */
    public static PaymentStatus fromCode(String code) {
        for (PaymentStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的支付状态代码: " + code);
    }
}