package com.ecommerce.common.enums;

/**
 * 商品状态枚举
 * 定义商品的各种状态
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
public enum ProductStatus {
    
    /** 草稿 */
    DRAFT(0, "草稿"),
    
    /** 上架 */
    PUBLISHED(1, "上架"),
    
    /** 下架 */
    UNPUBLISHED(2, "下架"),
    
    /** 已删除 */
    DELETED(3, "已删除");
    
    /** 状态码 */
    private final Integer code;
    
    /** 状态描述 */
    private final String description;
    
    /**
     * 构造方法
     * 
     * @param code 状态码
     * @param description 状态描述
     */
    ProductStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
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
    
    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static ProductStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        
        for (ProductStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        
        return null;
    }
    
    /**
     * 根据状态码获取描述
     * 
     * @param code 状态码
     * @return 状态描述
     */
    public static String getDescriptionByCode(Integer code) {
        ProductStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }
    
    /**
     * 判断是否为有效状态
     * 
     * @param code 状态码
     * @return 是否有效
     */
    public static boolean isValid(Integer code) {
        return getByCode(code) != null;
    }
    
    /**
     * 判断是否为上架状态
     * 
     * @param code 状态码
     * @return 是否上架
     */
    public static boolean isPublished(Integer code) {
        return PUBLISHED.getCode().equals(code);
    }
    
    /**
     * 判断是否为下架状态
     * 
     * @param code 状态码
     * @return 是否下架
     */
    public static boolean isUnpublished(Integer code) {
        return UNPUBLISHED.getCode().equals(code);
    }
    
    /**
     * 判断是否为草稿状态
     * 
     * @param code 状态码
     * @return 是否草稿
     */
    public static boolean isDraft(Integer code) {
        return DRAFT.getCode().equals(code);
    }
    
    /**
     * 判断是否为删除状态
     * 
     * @param code 状态码
     * @return 是否删除
     */
    public static boolean isDeleted(Integer code) {
        return DELETED.getCode().equals(code);
    }
}