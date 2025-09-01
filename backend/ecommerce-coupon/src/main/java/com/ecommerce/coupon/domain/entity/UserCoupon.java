package com.ecommerce.coupon.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户优惠券实体类
 * 对应数据库表：user_coupons
 * 记录用户领取和使用优惠券的情况
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_coupons")
public class UserCoupon extends BaseEntity {

    /**
     * 用户ID
     * 关联用户表
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 优惠券ID
     * 关联优惠券表
     */
    @TableField("coupon_id")
    private Long couponId;

    /**
     * 优惠券编码
     * 冗余存储，便于查询
     */
    @TableField("coupon_code")
    private String couponCode;

    /**
     * 优惠券名称
     * 冗余存储，防止优惠券信息变更影响历史记录
     */
    @TableField("coupon_name")
    private String couponName;

    /**
     * 优惠券类型
     * 1-满减券，2-折扣券，3-免邮券
     */
    @TableField("coupon_type")
    private Integer couponType;

    /**
     * 优惠金额（分）
     * 冗余存储优惠券的优惠金额
     */
    @TableField("discount_amount")
    private Long discountAmount;

    /**
     * 折扣率
     * 冗余存储优惠券的折扣比例
     */
    @TableField("discount_rate")
    private Double discountRate;

    /**
     * 使用门槛金额（分）
     * 冗余存储优惠券的使用门槛
     */
    @TableField("min_amount")
    private Long minAmount;

    /**
     * 领取时间
     */
    @TableField("receive_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime receiveTime;

    /**
     * 有效期开始时间
     */
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    /**
     * 有效期结束时间
     */
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    /**
     * 使用状态
     * 0-未使用，1-已使用，2-已过期，3-已作废
     */
    @TableField("status")
    private Integer status;

    /**
     * 使用时间
     */
    @TableField("use_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime useTime;

    /**
     * 使用订单ID
     * 关联订单表
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 使用订单号
     * 冗余存储，便于查询
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 获取方式
     * 1-主动领取，2-系统发放，3-活动赠送，4-注册赠送
     */
    @TableField("source")
    private Integer source;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}