package com.ecommerce.coupon.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 优惠券实体类
 * 对应数据库表：coupons
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupons")
public class Coupon extends BaseEntity {

    /**
     * 优惠券名称
     */
    @TableField("name")
    private String name;

    /**
     * 优惠券编码
     * 唯一标识码
     */
    @TableField("code")
    private String code;

    /**
     * 优惠券类型
     * 1-满减券，2-折扣券，3-免邮券
     */
    @TableField("type")
    private Integer type;

    /**
     * 优惠券描述
     */
    @TableField("description")
    private String description;

    /**
     * 优惠金额（分）
     * 满减券的减免金额
     */
    @TableField("discount_amount")
    private Long discountAmount;

    /**
     * 折扣率
     * 折扣券的折扣比例，如0.8表示8折
     */
    @TableField("discount_rate")
    private Double discountRate;

    /**
     * 使用门槛金额（分）
     * 满多少金额才能使用
     */
    @TableField("min_amount")
    private Long minAmount;

    /**
     * 最大优惠金额（分）
     * 折扣券的最大优惠限额
     */
    @TableField("max_discount_amount")
    private Long maxDiscountAmount;

    /**
     * 发行总量
     * -1表示无限制
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 已领取数量
     */
    @TableField("received_count")
    private Integer receivedCount;

    /**
     * 已使用数量
     */
    @TableField("used_count")
    private Integer usedCount;

    /**
     * 每人限领数量
     * -1表示无限制
     */
    @TableField("per_limit")
    private Integer perLimit;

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
     * 领取后有效天数
     * 0表示使用固定有效期
     */
    @TableField("valid_days")
    private Integer validDays;

    /**
     * 适用范围
     * 1-全场通用，2-指定分类，3-指定商品
     */
    @TableField("scope_type")
    private Integer scopeType;

    /**
     * 适用范围值
     * JSON格式存储分类ID或商品ID列表
     */
    @TableField("scope_value")
    private String scopeValue;

    /**
     * 优惠券状态
     * 0-未发布，1-已发布，2-已暂停，3-已结束
     */
    @TableField("status")
    private Integer status;

    /**
     * 发放方式
     * 1-手动领取，2-自动发放，3-活动赠送
     */
    @TableField("issue_type")
    private Integer issueType;

    /**
     * 排序号
     * 数值越小排序越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}