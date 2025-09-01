package com.ecommerce.system.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知类型枚举
 * 定义系统中各种通知类型
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum NotificationType {

    /**
     * 系统通知
     */
    SYSTEM(1, "系统通知", "system"),

    /**
     * 订单通知
     */
    ORDER(2, "订单通知", "order"),

    /**
     * 支付通知
     */
    PAYMENT(3, "支付通知", "payment"),

    /**
     * 物流通知
     */
    LOGISTICS(4, "物流通知", "logistics"),

    /**
     * 促销通知
     */
    PROMOTION(5, "促销通知", "promotion"),

    /**
     * 优惠券通知
     */
    COUPON(6, "优惠券通知", "coupon"),

    /**
     * 商品通知
     */
    PRODUCT(7, "商品通知", "product"),

    /**
     * 评价通知
     */
    REVIEW(8, "评价通知", "review"),

    /**
     * 账户通知
     */
    ACCOUNT(9, "账户通知", "account"),

    /**
     * 安全通知
     */
    SECURITY(10, "安全通知", "security"),

    /**
     * 活动通知
     */
    ACTIVITY(11, "活动通知", "activity"),

    /**
     * 客服通知
     */
    CUSTOMER_SERVICE(12, "客服通知", "customer_service"),

    /**
     * 退款通知
     */
    REFUND(13, "退款通知", "refund"),

    /**
     * 售后通知
     */
    AFTER_SALE(14, "售后通知", "after_sale"),

    /**
     * 会员通知
     */
    MEMBERSHIP(15, "会员通知", "membership");

    /**
     * 类型码
     */
    private final Integer code;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 类型标识
     */
    private final String identifier;

    /**
     * 根据类型码获取枚举
     * 
     * @param code 类型码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static NotificationType getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (NotificationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据标识获取枚举
     * 
     * @param identifier 类型标识
     * @return 对应的枚举，如果不存在则返回null
     */
    public static NotificationType getByIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        for (NotificationType type : values()) {
            if (type.getIdentifier().equals(identifier.trim())) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为系统通知
     * 
     * @return 是否为系统通知
     */
    public boolean isSystemNotification() {
        return this == SYSTEM;
    }

    /**
     * 判断是否为订单相关通知
     * 
     * @return 是否为订单相关通知
     */
    public boolean isOrderRelated() {
        return this == ORDER || this == PAYMENT || this == LOGISTICS || this == REFUND || this == AFTER_SALE;
    }

    /**
     * 判断是否为商品相关通知
     * 
     * @return 是否为商品相关通知
     */
    public boolean isProductRelated() {
        return this == PRODUCT || this == REVIEW;
    }

    /**
     * 判断是否为营销相关通知
     * 
     * @return 是否为营销相关通知
     */
    public boolean isMarketingRelated() {
        return this == PROMOTION || this == COUPON || this == ACTIVITY;
    }

    /**
     * 判断是否为用户相关通知
     * 
     * @return 是否为用户相关通知
     */
    public boolean isUserRelated() {
        return this == ACCOUNT || this == SECURITY || this == MEMBERSHIP;
    }

    /**
     * 判断是否为服务相关通知
     * 
     * @return 是否为服务相关通知
     */
    public boolean isServiceRelated() {
        return this == CUSTOMER_SERVICE;
    }

    /**
     * 判断是否为重要通知
     * 系统、安全、支付、退款通知为重要通知
     * 
     * @return 是否为重要通知
     */
    public boolean isImportant() {
        return this == SYSTEM || this == SECURITY || this == PAYMENT || this == REFUND;
    }

    /**
     * 判断是否为实时通知
     * 订单、支付、物流、安全通知需要实时推送
     * 
     * @return 是否为实时通知
     */
    public boolean isRealTime() {
        return this == ORDER || this == PAYMENT || this == LOGISTICS || this == SECURITY;
    }

    /**
     * 判断是否可以批量发送
     * 促销、优惠券、活动通知可以批量发送
     * 
     * @return 是否可以批量发送
     */
    public boolean canBatchSend() {
        return this == PROMOTION || this == COUPON || this == ACTIVITY;
    }

    /**
     * 判断是否需要用户确认
     * 重要通知需要用户确认
     * 
     * @return 是否需要用户确认
     */
    public boolean needUserConfirm() {
        return isImportant();
    }

    /**
     * 获取通知优先级
     * 
     * @return 优先级（1-5，数字越大优先级越高）
     */
    public Integer getPriority() {
        switch (this) {
            case SYSTEM:
            case SECURITY:
                return 5; // 最高优先级
            case PAYMENT:
            case REFUND:
                return 4; // 高优先级
            case ORDER:
            case LOGISTICS:
            case AFTER_SALE:
                return 3; // 中等优先级
            case ACCOUNT:
            case CUSTOMER_SERVICE:
                return 2; // 低优先级
            case PROMOTION:
            case COUPON:
            case PRODUCT:
            case REVIEW:
            case ACTIVITY:
            case MEMBERSHIP:
            default:
                return 1; // 最低优先级
        }
    }

    /**
     * 获取通知图标
     * 用于前端显示
     * 
     * @return 通知图标
     */
    public String getIcon() {
        switch (this) {
            case SYSTEM:
                return "system";
            case ORDER:
                return "shopping-cart";
            case PAYMENT:
                return "credit-card";
            case LOGISTICS:
                return "truck";
            case PROMOTION:
                return "gift";
            case COUPON:
                return "ticket";
            case PRODUCT:
                return "package";
            case REVIEW:
                return "star";
            case ACCOUNT:
                return "user";
            case SECURITY:
                return "shield";
            case ACTIVITY:
                return "calendar";
            case CUSTOMER_SERVICE:
                return "headphones";
            case REFUND:
                return "dollar-sign";
            case AFTER_SALE:
                return "tool";
            case MEMBERSHIP:
                return "crown";
            default:
                return "bell";
        }
    }

    /**
     * 获取通知颜色
     * 用于前端显示
     * 
     * @return 通知颜色
     */
    public String getColor() {
        switch (this) {
            case SYSTEM:
                return "#722ed1"; // 紫色
            case ORDER:
                return "#1890ff"; // 蓝色
            case PAYMENT:
                return "#52c41a"; // 绿色
            case LOGISTICS:
                return "#13c2c2"; // 青色
            case PROMOTION:
            case COUPON:
            case ACTIVITY:
                return "#fa541c"; // 橙色
            case PRODUCT:
                return "#2f54eb"; // 靛蓝色
            case REVIEW:
                return "#faad14"; // 金色
            case ACCOUNT:
            case MEMBERSHIP:
                return "#eb2f96"; // 洋红色
            case SECURITY:
                return "#f5222d"; // 红色
            case CUSTOMER_SERVICE:
                return "#a0d911"; // 青绿色
            case REFUND:
            case AFTER_SALE:
                return "#fa8c16"; // 橙色
            default:
                return "#8c8c8c"; // 灰色
        }
    }

    /**
     * 获取类型名称
     * 
     * @param code 类型码
     * @return 类型名称，如果不存在则返回"未知类型"
     */
    public static String getName(Integer code) {
        NotificationType type = getByCode(code);
        return type != null ? type.getName() : "未知类型";
    }

    /**
     * 获取所有重要通知类型
     * 
     * @return 重要通知类型数组
     */
    public static NotificationType[] getImportantTypes() {
        return new NotificationType[]{SYSTEM, SECURITY, PAYMENT, REFUND};
    }

    /**
     * 获取所有实时通知类型
     * 
     * @return 实时通知类型数组
     */
    public static NotificationType[] getRealTimeTypes() {
        return new NotificationType[]{ORDER, PAYMENT, LOGISTICS, SECURITY};
    }

    /**
     * 获取所有营销通知类型
     * 
     * @return 营销通知类型数组
     */
    public static NotificationType[] getMarketingTypes() {
        return new NotificationType[]{PROMOTION, COUPON, ACTIVITY};
    }

    /**
     * 获取所有订单相关通知类型
     * 
     * @return 订单相关通知类型数组
     */
    public static NotificationType[] getOrderRelatedTypes() {
        return new NotificationType[]{ORDER, PAYMENT, LOGISTICS, REFUND, AFTER_SALE};
    }
}