package com.ecommerce.user.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态枚举
 * 定义用户账户的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum UserStatus {

    /**
     * 正常状态
     */
    NORMAL(1, "正常"),

    /**
     * 活跃状态（兼容旧版本）
     */
    ACTIVE(0, "正常"),

    /**
     * 禁用状态
     */
    DISABLED(2, "禁用"),

    /**
     * 冻结状态
     */
    FROZEN(3, "冻结"),

    /**
     * 锁定状态
     */
    LOCKED(4, "锁定"),

    /**
     * 待激活状态
     */
    PENDING_ACTIVATION(5, "待激活"),

    /**
     * 已注销状态
     */
    DELETED(6, "已注销");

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
    public static UserStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (UserStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为正常状态
     * 
     * @return 是否正常
     */
    public boolean isNormal() {
        return this == NORMAL;
    }

    /**
     * 判断是否为禁用状态
     * 
     * @return 是否禁用
     */
    public boolean isDisabled() {
        return this == DISABLED;
    }

    /**
     * 判断是否为锁定状态
     * 
     * @return 是否锁定
     */
    public boolean isLocked() {
        return this == LOCKED;
    }

    /**
     * 判断是否为待激活状态
     * 
     * @return 是否待激活
     */
    public boolean isPendingActivation() {
        return this == PENDING_ACTIVATION;
    }

    /**
     * 判断是否为已注销状态
     * 
     * @return 是否已注销
     */
    public boolean isDeleted() {
        return this == DELETED;
    }

    /**
     * 判断是否可以登录
     * 只有正常状态的用户才能登录
     * 
     * @return 是否可以登录
     */
    public boolean canLogin() {
        return this == NORMAL;
    }

    /**
     * 判断是否可以操作
     * 正常状态和待激活状态的用户可以进行基本操作
     * 
     * @return 是否可以操作
     */
    public boolean canOperate() {
        return this == NORMAL || this == PENDING_ACTIVATION;
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        UserStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }
}