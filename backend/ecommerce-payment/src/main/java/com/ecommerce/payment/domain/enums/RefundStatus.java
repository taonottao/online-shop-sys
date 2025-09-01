package com.ecommerce.payment.domain.enums;

/**
 * 退款状态枚举
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public enum RefundStatus {
    
    /**
     * 待处理
     */
    PENDING("PENDING", "待处理"),
    
    /**
     * 处理中
     */
    PROCESSING("PROCESSING", "处理中"),
    
    /**
     * 退款成功
     */
    SUCCESS("SUCCESS", "退款成功"),
    
    /**
     * 退款失败
     */
    FAILED("FAILED", "退款失败"),
    
    /**
     * 已取消
     */
    CANCELLED("CANCELLED", "已取消");
    
    /**
     * 状态码
     */
    private final String code;
    
    /**
     * 状态描述
     */
    private final String description;
    
    RefundStatus(String code, String description) {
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
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 退款状态枚举
     */
    public static RefundStatus fromCode(String code) {
        for (RefundStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的退款状态码: " + code);
    }
}