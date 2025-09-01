package com.ecommerce.coupon.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券视图对象
 * 用于返回优惠券信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CouponVO {

    /**
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券编码
     */
    private String couponCode;

    /**
     * 优惠券类型
     * 1-满减券，2-折扣券，3-免邮券
     */
    private Integer couponType;

    /**
     * 优惠券类型描述
     */
    private String couponTypeDesc;

    /**
     * 优惠券描述
     */
    private String description;

    /**
     * 优惠金额
     * 满减券的减免金额
     */
    private BigDecimal discountAmount;

    /**
     * 优惠金额（格式化）
     */
    private String discountAmountFormatted;

    /**
     * 折扣率
     * 折扣券的折扣比例，如：0.8表示8折
     */
    private BigDecimal discountRate;

    /**
     * 折扣率（格式化）
     * 如：8折
     */
    private String discountRateFormatted;

    /**
     * 使用门槛金额
     */
    private BigDecimal thresholdAmount;

    /**
     * 使用门槛金额（格式化）
     */
    private String thresholdAmountFormatted;

    /**
     * 最大优惠金额
     * 折扣券的最大优惠金额限制
     */
    private BigDecimal maxDiscountAmount;

    /**
     * 最大优惠金额（格式化）
     */
    private String maxDiscountAmountFormatted;

    /**
     * 发行总量
     */
    private Integer totalQuantity;

    /**
     * 已领取数量
     */
    private Integer receivedQuantity;

    /**
     * 已使用数量
     */
    private Integer usedQuantity;

    /**
     * 剩余数量
     */
    private Integer remainingQuantity;

    /**
     * 每人限领数量
     */
    private Integer limitPerUser;

    /**
     * 有效期开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTime;

    /**
     * 有效期结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTime;

    /**
     * 有效期描述
     * 如：2024-01-01 至 2024-01-31
     */
    private String validPeriodDesc;

    /**
     * 适用范围
     * 1-全场通用，2-指定分类，3-指定商品
     */
    private Integer applicableScope;

    /**
     * 适用范围描述
     */
    private String applicableScopeDesc;

    /**
     * 优惠券状态
     * 1-未开始，2-进行中，3-已结束，4-已停用
     */
    private Integer status;

    /**
     * 优惠券状态描述
     */
    private String statusDesc;

    /**
     * 发放方式
     * 1-手动发放，2-自动发放，3-兑换码发放
     */
    private Integer issueType;

    /**
     * 发放方式描述
     */
    private String issueTypeDesc;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 是否可领取
     * 当前用户是否可以领取该优惠券
     */
    private Boolean canReceive;

    /**
     * 不可领取原因
     * 当canReceive为false时的具体原因
     */
    private String cannotReceiveReason;

    /**
     * 已领取数量（当前用户）
     * 当前用户已领取该优惠券的数量
     */
    private Integer userReceivedCount;

    /**
     * 是否即将过期
     * 优惠券是否在3天内过期
     */
    private Boolean isExpiringSoon;

    /**
     * 剩余有效天数
     */
    private Integer remainingDays;

    /**
     * 剩余有效时间描述
     * 如：还有3天过期、今天过期、已过期等
     */
    private String remainingTimeDesc;

    /**
     * 优惠券使用说明
     */
    private String usageInstructions;

    /**
     * 优惠券标签
     * 如：新人专享、限时特惠、满减优惠等
     */
    private String tags;

    /**
     * 优惠券背景色
     * 用于前端展示的背景色
     */
    private String backgroundColor;

    /**
     * 优惠券文字颜色
     * 用于前端展示的文字颜色
     */
    private String textColor;

    /**
     * 领取进度百分比
     * 已领取数量占总量的百分比
     */
    private Integer receiveProgress;

    /**
     * 是否热门
     * 该优惠券是否为热门优惠券
     */
    private Boolean isPopular;

    /**
     * 预计节省金额
     * 基于用户购物车或历史购买预估的节省金额
     */
    private BigDecimal estimatedSavings;

    /**
     * 预计节省金额（格式化）
     */
    private String estimatedSavingsFormatted;
}