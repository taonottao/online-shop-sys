package com.ecommerce.user.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型枚举
 * 定义系统中不同类型的用户
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum UserType {

    /**
     * 普通用户
     */
    NORMAL(1, "普通用户"),

    /**
     * VIP用户
     */
    VIP(2, "VIP用户"),

    /**
     * 企业用户
     */
    ENTERPRISE(3, "企业用户"),

    /**
     * 分销商
     */
    DISTRIBUTOR(4, "分销商"),

    /**
     * 管理员
     */
    ADMIN(5, "管理员"),

    /**
     * 超级管理员
     */
    SUPER_ADMIN(6, "超级管理员");

    /**
     * 类型码
     */
    private final Integer code;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 根据类型码获取枚举
     * 
     * @param code 类型码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static UserType getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (UserType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为普通用户
     * 
     * @return 是否为普通用户
     */
    public boolean isNormal() {
        return this == NORMAL;
    }

    /**
     * 判断是否为VIP用户
     * 
     * @return 是否为VIP用户
     */
    public boolean isVip() {
        return this == VIP;
    }

    /**
     * 判断是否为企业用户
     * 
     * @return 是否为企业用户
     */
    public boolean isEnterprise() {
        return this == ENTERPRISE;
    }

    /**
     * 判断是否为分销商
     * 
     * @return 是否为分销商
     */
    public boolean isDistributor() {
        return this == DISTRIBUTOR;
    }

    /**
     * 判断是否为管理员
     * 
     * @return 是否为管理员
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }

    /**
     * 判断是否为超级管理员
     * 
     * @return 是否为超级管理员
     */
    public boolean isSuperAdmin() {
        return this == SUPER_ADMIN;
    }

    /**
     * 判断是否为管理员类型（包括普通管理员和超级管理员）
     * 
     * @return 是否为管理员类型
     */
    public boolean isAdminType() {
        return this == ADMIN || this == SUPER_ADMIN;
    }

    /**
     * 判断是否为商户类型（包括企业用户和分销商）
     * 
     * @return 是否为商户类型
     */
    public boolean isMerchantType() {
        return this == ENTERPRISE || this == DISTRIBUTOR;
    }

    /**
     * 判断是否为消费者类型（包括普通用户和VIP用户）
     * 
     * @return 是否为消费者类型
     */
    public boolean isConsumerType() {
        return this == NORMAL || this == VIP;
    }

    /**
     * 判断是否有管理权限
     * 
     * @return 是否有管理权限
     */
    public boolean hasAdminPermission() {
        return isAdminType();
    }

    /**
     * 判断是否有商户权限
     * 
     * @return 是否有商户权限
     */
    public boolean hasMerchantPermission() {
        return isMerchantType() || isAdminType();
    }

    /**
     * 获取用户等级
     * 数值越大等级越高
     * 
     * @return 用户等级
     */
    public int getLevel() {
        switch (this) {
            case NORMAL:
                return 1;
            case VIP:
                return 2;
            case ENTERPRISE:
                return 3;
            case DISTRIBUTOR:
                return 4;
            case ADMIN:
                return 5;
            case SUPER_ADMIN:
                return 6;
            default:
                return 0;
        }
    }

    /**
     * 比较用户类型等级
     * 
     * @param other 其他用户类型
     * @return 当前类型等级是否高于其他类型
     */
    public boolean isHigherThan(UserType other) {
        return other != null && this.getLevel() > other.getLevel();
    }

    /**
     * 比较用户类型等级
     * 
     * @param other 其他用户类型
     * @return 当前类型等级是否低于其他类型
     */
    public boolean isLowerThan(UserType other) {
        return other != null && this.getLevel() < other.getLevel();
    }

    /**
     * 获取类型描述信息
     * 
     * @param code 类型码
     * @return 类型描述，如果不存在则返回"未知类型"
     */
    public static String getDescription(Integer code) {
        UserType type = getByCode(code);
        return type != null ? type.getDescription() : "未知类型";
    }
}