package com.ecommerce.payment.enums;

/**
 * 支付方式枚举
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public enum PaymentMethod {
    
    /**
     * 支付宝
     */
    ALIPAY("ALIPAY", "支付宝"),
    
    /**
     * 微信支付
     */
    WECHAT_PAY("WECHAT_PAY", "微信支付"),
    
    /**
     * 银联支付
     */
    UNION_PAY("UNION_PAY", "银联支付"),
    
    /**
     * 余额支付
     */
    BALANCE("BALANCE", "余额支付"),
    
    /**
     * 积分支付
     */
    POINTS("POINTS", "积分支付");
    
    private final String code;
    private final String description;
    
    PaymentMethod(String code, String description) {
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
     * @param code 支付方式代码
     * @return 支付方式枚举
     */
    public static PaymentMethod fromCode(String code) {
        for (PaymentMethod method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        throw new IllegalArgumentException("未知的支付方式代码: " + code);
    }
}