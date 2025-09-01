package com.ecommerce.coupon.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券类型枚举
 * 定义优惠券的各种类型
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum CouponType {

    /**
     * 满减券
     */
    FULL_REDUCTION(1, "满减券", "满足条件减免固定金额"),

    /**
     * 折扣券
     */
    DISCOUNT(2, "折扣券", "按比例折扣"),

    /**
     * 立减券
     */
    IMMEDIATE_REDUCTION(3, "立减券", "立即减免固定金额"),

    /**
     * 免邮券
     */
    FREE_SHIPPING(4, "免邮券", "免除运费"),

    /**
     * 新人券
     */
    NEWCOMER(5, "新人券", "新用户专享优惠券"),

    /**
     * 生日券
     */
    BIRTHDAY(6, "生日券", "生日专享优惠券"),

    /**
     * 会员券
     */
    MEMBER(7, "会员券", "会员专享优惠券"),

    /**
     * 活动券
     */
    ACTIVITY(8, "活动券", "活动期间发放的优惠券"),

    /**
     * 积分兑换券
     */
    POINTS_EXCHANGE(9, "积分兑换券", "使用积分兑换的优惠券"),

    /**
     * 分享券
     */
    SHARE(10, "分享券", "分享获得的优惠券");

    /**
     * 类型码
     */
    private final Integer code;

    /**
     * 类型名称
     */
    private final String name;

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
    public static CouponType getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CouponType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为满减券
     * 
     * @return 是否为满减券
     */
    public boolean isFullReduction() {
        return this == FULL_REDUCTION;
    }

    /**
     * 判断是否为折扣券
     * 
     * @return 是否为折扣券
     */
    public boolean isDiscount() {
        return this == DISCOUNT;
    }

    /**
     * 判断是否为立减券
     * 
     * @return 是否为立减券
     */
    public boolean isImmediateReduction() {
        return this == IMMEDIATE_REDUCTION;
    }

    /**
     * 判断是否为免邮券
     * 
     * @return 是否为免邮券
     */
    public boolean isFreeShipping() {
        return this == FREE_SHIPPING;
    }

    /**
     * 判断是否为新人券
     * 
     * @return 是否为新人券
     */
    public boolean isNewcomer() {
        return this == NEWCOMER;
    }

    /**
     * 判断是否为生日券
     * 
     * @return 是否为生日券
     */
    public boolean isBirthday() {
        return this == BIRTHDAY;
    }

    /**
     * 判断是否为会员券
     * 
     * @return 是否为会员券
     */
    public boolean isMember() {
        return this == MEMBER;
    }

    /**
     * 判断是否为活动券
     * 
     * @return 是否为活动券
     */
    public boolean isActivity() {
        return this == ACTIVITY;
    }

    /**
     * 判断是否为积分兑换券
     * 
     * @return 是否为积分兑换券
     */
    public boolean isPointsExchange() {
        return this == POINTS_EXCHANGE;
    }

    /**
     * 判断是否为分享券
     * 
     * @return 是否为分享券
     */
    public boolean isShare() {
        return this == SHARE;
    }

    /**
     * 判断是否需要满足条件
     * 满减券需要满足最低消费条件
     * 
     * @return 是否需要满足条件
     */
    public boolean needsCondition() {
        return this == FULL_REDUCTION;
    }

    /**
     * 判断是否为金额类型优惠券
     * 满减券和立减券属于金额类型
     * 
     * @return 是否为金额类型
     */
    public boolean isAmountType() {
        return this == FULL_REDUCTION || this == IMMEDIATE_REDUCTION;
    }

    /**
     * 判断是否为比例类型优惠券
     * 折扣券属于比例类型
     * 
     * @return 是否为比例类型
     */
    public boolean isPercentageType() {
        return this == DISCOUNT;
    }

    /**
     * 判断是否为特殊类型优惠券
     * 免邮券属于特殊类型
     * 
     * @return 是否为特殊类型
     */
    public boolean isSpecialType() {
        return this == FREE_SHIPPING;
    }

    /**
     * 判断是否为用户专享类型
     * 新人券、生日券、会员券属于用户专享类型
     * 
     * @return 是否为用户专享类型
     */
    public boolean isUserExclusiveType() {
        return this == NEWCOMER || this == BIRTHDAY || this == MEMBER;
    }

    /**
     * 获取优惠券类型分组
     * 
     * @return 类型分组
     */
    public String getTypeGroup() {
        if (isAmountType()) {
            return "金额类型";
        } else if (isPercentageType()) {
            return "比例类型";
        } else if (isSpecialType()) {
            return "特殊类型";
        } else if (isUserExclusiveType()) {
            return "用户专享";
        } else {
            return "其他类型";
        }
    }

    /**
     * 获取类型描述信息
     * 
     * @param code 类型码
     * @return 类型描述，如果不存在则返回"未知类型"
     */
    public static String getDescription(Integer code) {
        CouponType type = getByCode(code);
        return type != null ? type.getDescription() : "未知类型";
    }

    /**
     * 获取所有金额类型的优惠券
     * 
     * @return 金额类型优惠券数组
     */
    public static CouponType[] getAmountTypes() {
        return new CouponType[]{FULL_REDUCTION, IMMEDIATE_REDUCTION};
    }

    /**
     * 获取所有比例类型的优惠券
     * 
     * @return 比例类型优惠券数组
     */
    public static CouponType[] getPercentageTypes() {
        return new CouponType[]{DISCOUNT};
    }

    /**
     * 获取所有用户专享类型的优惠券
     * 
     * @return 用户专享类型优惠券数组
     */
    public static CouponType[] getUserExclusiveTypes() {
        return new CouponType[]{NEWCOMER, BIRTHDAY, MEMBER};
    }
}