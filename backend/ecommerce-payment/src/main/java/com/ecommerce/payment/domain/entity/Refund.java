package com.ecommerce.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款记录实体类
 * 对应数据库表：refund
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("refund")
public class Refund extends BaseEntity {

    /**
     * 退款单号
     * 系统内部唯一的退款标识
     */
    @TableField("refund_no")
    private String refundNo;

    /**
     * 支付ID
     * 关联支付表
     */
    @TableField("payment_id")
    private Long paymentId;

    /**
     * 支付流水号
     * 冗余存储，便于查询
     */
    @TableField("payment_no")
    private String paymentNo;

    /**
     * 订单号
     * 冗余存储，便于查询
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 第三方退款单号
     * 如支付宝退款单号、微信退款单号等
     */
    @TableField("third_party_refund_no")
    private String thirdPartyRefundNo;

    /**
     * 用户ID
     * 关联用户表
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 退款金额
     */
    @TableField("refund_amount")
    private BigDecimal refundAmount;

    /**
     * 支付方式
     * ALIPAY-支付宝，WECHAT-微信支付，BANK_CARD-银行卡等
     */
    @TableField("payment_method")
    private String paymentMethod;

    /**
     * 退款状态
     * PENDING-待处理，PROCESSING-处理中，SUCCESS-成功，FAILED-失败，CANCELLED-已取消
     */
    @TableField("status")
    private String status;

    /**
     * 退款原因
     */
    @TableField("refund_reason")
    private String refundReason;

    /**
     * 退款描述
     */
    @TableField("description")
    private String description;

    /**
     * 失败原因
     */
    @TableField("failure_reason")
    private String failureReason;

    /**
     * 退款完成时间
     */
    @TableField("refund_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime refundTime;
}