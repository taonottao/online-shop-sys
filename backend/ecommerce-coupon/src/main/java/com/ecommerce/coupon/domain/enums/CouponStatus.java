package com.ecommerce.coupon.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券状态枚举
 * 定义优惠券的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum CouponStatus {

    /**
     * 未领取
     */
    NOT_RECEIVED(1, "未领取"),

    /**
     * 已领取，未使用
     */
    RECEIVED(2, "已领取"),

    /**
     * 已使用
     */
    USED(3, "已使用"),

    /**
     * 已过期
     */
    EXPIRED(4, "已过期"),

    /**
     * 已失效
     */
    INVALID(5, "已失效"),

    /**
     * 已冻结
     */
    FROZEN(6, "已冻结"),

    /**
     * 已退回
     */
    RETURNED(7, "已退回");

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
    public static CouponStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CouponStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为未领取状态
     * 
     * @return 是否为未领取状态
     */
    public boolean isNotReceived() {
        return this == NOT_RECEIVED;
    }

    /**
     * 判断是否为已领取状态
     * 
     * @return 是否为已领取状态
     */
    public boolean isReceived() {
        return this == RECEIVED;
    }

    /**
     * 判断是否为已使用状态
     * 
     * @return 是否为已使用状态
     */
    public boolean isUsed() {
        return this == USED;
    }

    /**
     * 判断是否为已过期状态
     * 
     * @return 是否为已过期状态
     */
    public boolean isExpired() {
        return this == EXPIRED;
    }

    /**
     * 判断是否为已失效状态
     * 
     * @return 是否为已失效状态
     */
    public boolean isInvalid() {
        return this == INVALID;
    }

    /**
     * 判断是否为已冻结状态
     * 
     * @return 是否为已冻结状态
     */
    public boolean isFrozen() {
        return this == FROZEN;
    }

    /**
     * 判断是否为已退回状态
     * 
     * @return 是否为已退回状态
     */
    public boolean isReturned() {
        return this == RETURNED;
    }

    /**
     * 判断是否可以领取
     * 只有未领取状态的优惠券可以领取
     * 
     * @return 是否可以领取
     */
    public boolean canReceive() {
        return this == NOT_RECEIVED;
    }

    /**
     * 判断是否可以使用
     * 只有已领取状态的优惠券可以使用
     * 
     * @return 是否可以使用
     */
    public boolean canUse() {
        return this == RECEIVED;
    }

    /**
     * 判断是否可以退回
     * 已领取和已冻结状态的优惠券可以退回
     * 
     * @return 是否可以退回
     */
    public boolean canReturn() {
        return this == RECEIVED || this == FROZEN;
    }

    /**
     * 判断是否可以冻结
     * 已领取状态的优惠券可以冻结
     * 
     * @return 是否可以冻结
     */
    public boolean canFreeze() {
        return this == RECEIVED;
    }

    /**
     * 判断是否可以解冻
     * 已冻结状态的优惠券可以解冻
     * 
     * @return 是否可以解冻
     */
    public boolean canUnfreeze() {
        return this == FROZEN;
    }

    /**
     * 判断是否为有效状态
     * 未领取和已领取状态为有效状态
     * 
     * @return 是否为有效状态
     */
    public boolean isValid() {
        return this == NOT_RECEIVED || this == RECEIVED;
    }

    /**
     * 判断是否为最终状态
     * 已使用、已过期、已失效、已退回为最终状态
     * 
     * @return 是否为最终状态
     */
    public boolean isFinalStatus() {
        return this == USED || this == EXPIRED || this == INVALID || this == RETURNED;
    }

    /**
     * 判断是否为可操作状态
     * 未领取、已领取、已冻结状态可以进行操作
     * 
     * @return 是否为可操作状态
     */
    public boolean isOperableStatus() {
        return this == NOT_RECEIVED || this == RECEIVED || this == FROZEN;
    }

    /**
     * 获取下一个可能的状态
     * 
     * @return 下一个可能的状态数组
     */
    public CouponStatus[] getNextPossibleStatuses() {
        switch (this) {
            case NOT_RECEIVED:
                return new CouponStatus[]{RECEIVED, EXPIRED, INVALID};
            case RECEIVED:
                return new CouponStatus[]{USED, EXPIRED, INVALID, FROZEN, RETURNED};
            case FROZEN:
                return new CouponStatus[]{RECEIVED, EXPIRED, INVALID, RETURNED};
            case USED:
            case EXPIRED:
            case INVALID:
            case RETURNED:
            default:
                return new CouponStatus[]{};
        }
    }

    /**
     * 获取状态颜色
     * 用于前端显示
     * 
     * @return 状态颜色
     */
    public String getStatusColor() {
        switch (this) {
            case NOT_RECEIVED:
                return "#1890ff"; // 蓝色
            case RECEIVED:
                return "#52c41a"; // 绿色
            case USED:
                return "#722ed1"; // 紫色
            case EXPIRED:
                return "#fa8c16"; // 橙色
            case INVALID:
            case FROZEN:
                return "#f5222d"; // 红色
            case RETURNED:
                return "#8c8c8c"; // 灰色
            default:
                return "#d9d9d9"; // 默认灰色
        }
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        CouponStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }

    /**
     * 获取所有有效状态
     * 
     * @return 有效状态数组
     */
    public static CouponStatus[] getValidStatuses() {
        return new CouponStatus[]{NOT_RECEIVED, RECEIVED};
    }

    /**
     * 获取所有最终状态
     * 
     * @return 最终状态数组
     */
    public static CouponStatus[] getFinalStatuses() {
        return new CouponStatus[]{USED, EXPIRED, INVALID, RETURNED};
    }

    /**
     * 获取所有可操作状态
     * 
     * @return 可操作状态数组
     */
    public static CouponStatus[] getOperableStatuses() {
        return new CouponStatus[]{NOT_RECEIVED, RECEIVED, FROZEN};
    }
}