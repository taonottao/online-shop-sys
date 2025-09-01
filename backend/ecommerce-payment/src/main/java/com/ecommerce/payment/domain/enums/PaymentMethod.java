package com.ecommerce.payment.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付方式枚举
 * 定义系统支持的各种支付方式
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum PaymentMethod {

    /**
     * 支付宝
     */
    ALIPAY(1, "支付宝", "alipay", true),

    /**
     * 微信支付
     */
    WECHAT_PAY(2, "微信支付", "wechat", true),

    /**
     * 银联支付
     */
    UNION_PAY(3, "银联支付", "unionpay", true),

    /**
     * 信用卡支付
     */
    CREDIT_CARD(4, "信用卡", "credit_card", true),

    /**
     * 储蓄卡支付
     */
    DEBIT_CARD(5, "储蓄卡", "debit_card", true),

    /**
     * PayPal支付
     */
    PAYPAL(6, "PayPal", "paypal", false),

    /**
     * Apple Pay
     */
    APPLE_PAY(7, "Apple Pay", "apple_pay", true),

    /**
     * Google Pay
     */
    GOOGLE_PAY(8, "Google Pay", "google_pay", false),

    /**
     * 京东支付
     */
    JD_PAY(9, "京东支付", "jd_pay", true),

    /**
     * 余额支付
     */
    BALANCE(10, "余额支付", "balance", true),

    /**
     * 积分支付
     */
    POINTS(11, "积分支付", "points", true),

    /**
     * 货到付款
     */
    CASH_ON_DELIVERY(12, "货到付款", "cod", true),

    /**
     * 银行转账
     */
    BANK_TRANSFER(13, "银行转账", "bank_transfer", false),

    /**
     * 数字货币
     */
    CRYPTOCURRENCY(14, "数字货币", "crypto", false);

    /**
     * 支付方式码
     */
    private final Integer code;

    /**
     * 支付方式名称
     */
    private final String name;

    /**
     * 支付方式标识
     */
    private final String identifier;

    /**
     * 是否启用
     */
    private final Boolean enabled;

    /**
     * 根据支付方式码获取枚举
     * 
     * @param code 支付方式码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static PaymentMethod getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PaymentMethod method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        return null;
    }

    /**
     * 根据标识获取枚举
     * 
     * @param identifier 支付方式标识
     * @return 对应的枚举，如果不存在则返回null
     */
    public static PaymentMethod getByIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        for (PaymentMethod method : values()) {
            if (method.getIdentifier().equals(identifier.trim())) {
                return method;
            }
        }
        return null;
    }

    /**
     * 判断是否为支付宝
     * 
     * @return 是否为支付宝
     */
    public boolean isAlipay() {
        return this == ALIPAY;
    }

    /**
     * 判断是否为微信支付
     * 
     * @return 是否为微信支付
     */
    public boolean isWechatPay() {
        return this == WECHAT_PAY;
    }

    /**
     * 判断是否为银联支付
     * 
     * @return 是否为银联支付
     */
    public boolean isUnionPay() {
        return this == UNION_PAY;
    }

    /**
     * 判断是否为信用卡支付
     * 
     * @return 是否为信用卡支付
     */
    public boolean isCreditCard() {
        return this == CREDIT_CARD;
    }

    /**
     * 判断是否为储蓄卡支付
     * 
     * @return 是否为储蓄卡支付
     */
    public boolean isDebitCard() {
        return this == DEBIT_CARD;
    }

    /**
     * 判断是否为余额支付
     * 
     * @return 是否为余额支付
     */
    public boolean isBalance() {
        return this == BALANCE;
    }

    /**
     * 判断是否为积分支付
     * 
     * @return 是否为积分支付
     */
    public boolean isPoints() {
        return this == POINTS;
    }

    /**
     * 判断是否为货到付款
     * 
     * @return 是否为货到付款
     */
    public boolean isCashOnDelivery() {
        return this == CASH_ON_DELIVERY;
    }

    /**
     * 判断是否为第三方支付
     * 
     * @return 是否为第三方支付
     */
    public boolean isThirdPartyPayment() {
        return this == ALIPAY || this == WECHAT_PAY || this == PAYPAL || 
               this == APPLE_PAY || this == GOOGLE_PAY || this == JD_PAY;
    }

    /**
     * 判断是否为银行卡支付
     * 
     * @return 是否为银行卡支付
     */
    public boolean isBankCardPayment() {
        return this == CREDIT_CARD || this == DEBIT_CARD || this == UNION_PAY;
    }

    /**
     * 判断是否为线上支付
     * 
     * @return 是否为线上支付
     */
    public boolean isOnlinePayment() {
        return this != CASH_ON_DELIVERY && this != BANK_TRANSFER;
    }

    /**
     * 判断是否为线下支付
     * 
     * @return 是否为线下支付
     */
    public boolean isOfflinePayment() {
        return this == CASH_ON_DELIVERY || this == BANK_TRANSFER;
    }

    /**
     * 判断是否为即时支付
     * 即时支付指支付后立即到账的支付方式
     * 
     * @return 是否为即时支付
     */
    public boolean isInstantPayment() {
        return isThirdPartyPayment() || isBankCardPayment() || 
               this == BALANCE || this == POINTS;
    }

    /**
     * 判断是否需要实名认证
     * 
     * @return 是否需要实名认证
     */
    public boolean requiresRealNameAuth() {
        return isBankCardPayment() || this == BANK_TRANSFER;
    }

    /**
     * 判断是否支持退款
     * 
     * @return 是否支持退款
     */
    public boolean supportsRefund() {
        return this != CASH_ON_DELIVERY && this != POINTS;
    }

    /**
     * 判断是否支持部分退款
     * 
     * @return 是否支持部分退款
     */
    public boolean supportsPartialRefund() {
        return supportsRefund() && this != BANK_TRANSFER;
    }

    /**
     * 获取支付手续费率
     * 返回百分比，例如0.6表示0.6%
     * 
     * @return 手续费率
     */
    public double getFeeRate() {
        switch (this) {
            case ALIPAY:
                return 0.6;
            case WECHAT_PAY:
                return 0.6;
            case UNION_PAY:
                return 0.5;
            case CREDIT_CARD:
                return 0.8;
            case DEBIT_CARD:
                return 0.5;
            case PAYPAL:
                return 2.9;
            case APPLE_PAY:
                return 0.6;
            case GOOGLE_PAY:
                return 0.6;
            case JD_PAY:
                return 0.6;
            case BALANCE:
            case POINTS:
            case CASH_ON_DELIVERY:
                return 0.0;
            case BANK_TRANSFER:
                return 0.1;
            case CRYPTOCURRENCY:
                return 1.0;
            default:
                return 0.0;
        }
    }

    /**
     * 获取支付限额（单位：元）
     * 返回-1表示无限额
     * 
     * @return 支付限额
     */
    public long getPaymentLimit() {
        switch (this) {
            case ALIPAY:
            case WECHAT_PAY:
                return 200000; // 20万
            case UNION_PAY:
            case CREDIT_CARD:
            case DEBIT_CARD:
                return 500000; // 50万
            case PAYPAL:
                return 100000; // 10万
            case APPLE_PAY:
            case GOOGLE_PAY:
                return 50000; // 5万
            case JD_PAY:
                return 100000; // 10万
            case BALANCE:
                return 1000000; // 100万
            case POINTS:
                return 10000; // 1万
            case CASH_ON_DELIVERY:
                return 5000; // 5千
            case BANK_TRANSFER:
            case CRYPTOCURRENCY:
                return -1; // 无限额
            default:
                return 10000; // 默认1万
        }
    }

    /**
     * 获取支付优先级
     * 数值越大优先级越高
     * 
     * @return 支付优先级
     */
    public int getPriority() {
        switch (this) {
            case BALANCE:
                return 10;
            case ALIPAY:
                return 9;
            case WECHAT_PAY:
                return 8;
            case UNION_PAY:
                return 7;
            case CREDIT_CARD:
                return 6;
            case DEBIT_CARD:
                return 5;
            case APPLE_PAY:
                return 4;
            case JD_PAY:
                return 3;
            case POINTS:
                return 2;
            case CASH_ON_DELIVERY:
                return 1;
            default:
                return 0;
        }
    }

    /**
     * 获取支付方式图标URL
     * 
     * @return 图标URL
     */
    public String getIconUrl() {
        return "/images/payment/" + this.identifier + ".png";
    }

    /**
     * 获取支付方式描述
     * 
     * @param code 支付方式码
     * @return 支付方式名称，如果不存在则返回"未知支付方式"
     */
    public static String getName(Integer code) {
        PaymentMethod method = getByCode(code);
        return method != null ? method.getName() : "未知支付方式";
    }

    /**
     * 获取所有启用的支付方式
     * 
     * @return 启用的支付方式数组
     */
    public static PaymentMethod[] getEnabledMethods() {
        return java.util.Arrays.stream(values())
                .filter(PaymentMethod::getEnabled)
                .toArray(PaymentMethod[]::new);
    }

    /**
     * 获取所有线上支付方式
     * 
     * @return 线上支付方式数组
     */
    public static PaymentMethod[] getOnlinePaymentMethods() {
        return java.util.Arrays.stream(values())
                .filter(method -> method.getEnabled() && method.isOnlinePayment())
                .toArray(PaymentMethod[]::new);
    }

    /**
     * 获取所有第三方支付方式
     * 
     * @return 第三方支付方式数组
     */
    public static PaymentMethod[] getThirdPartyPaymentMethods() {
        return java.util.Arrays.stream(values())
                .filter(method -> method.getEnabled() && method.isThirdPartyPayment())
                .toArray(PaymentMethod[]::new);
    }
}