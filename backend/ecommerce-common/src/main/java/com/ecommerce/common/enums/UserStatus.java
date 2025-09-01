package com.ecommerce.common.enums;

/**
 * 用户状态枚举
 * 定义用户账户的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
public enum UserStatus {
    
    /**
     * 正常状态
     */
    ACTIVE(0, "正常"),
    
    /**
     * 禁用状态
     */
    DISABLED(1, "禁用"),
    
    /**
     * 冻结状态
     */
    FROZEN(2, "冻结");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 状态描述
     */
    private final String description;
    
    UserStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据状态码获取枚举
     * @param code 状态码
     * @return 用户状态枚举
     */
    public static UserStatus fromCode(Integer code) {
        for (UserStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的用户状态码: " + code);
    }
}