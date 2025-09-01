package com.ecommerce.payment.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 支付记录实体类
 * 对应数据库表：payments
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payments")
public class Payment extends BaseEntity {

    /**
     * 支付流水号
     * 系统内部唯一的支付标识
     */
    @TableField("payment_no")
    private String paymentNo;

    /**
     * 订单ID
     * 关联订单表
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 订单号
     * 冗余存储，便于查询
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户ID
     * 关联用户表
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 支付方式
     * 1-支付宝，2-微信支付，3-银行卡，4-余额支付，5-积分支付
     */
    @TableField("payment_method")
    private Integer paymentMethod;

    /**
     * 支付类型
     * 1-订单支付，2-充值，3-退款
     */
    @TableField("payment_type")
    private Integer paymentType;

    /**
     * 支付金额（分）
     */
    @TableField("amount")
    private Long amount;

    /**
     * 支付状态
     * 0-待支付，1-支付中，2-支付成功，3-支付失败，4-已取消，5-已退款
     */
    @TableField("status")
    private Integer status;

    /**
     * 第三方支付平台交易号
     * 如支付宝交易号、微信交易号等
     */
    @TableField("platform_trade_no")
    private String platformTradeNo;

    /**
     * 第三方支付平台订单号
     * 如支付宝订单号、微信订单号等
     */
    @TableField("platform_order_no")
    private String platformOrderNo;

    /**
     * 支付完成时间
     */
    @TableField("payment_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime paymentTime;

    /**
     * 支付过期时间
     */
    @TableField("expire_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime expireTime;

    /**
     * 支付渠道
     * 如：APP、H5、PC、小程序等
     */
    @TableField("channel")
    private String channel;

    /**
     * 支付客户端IP
     */
    @TableField("client_ip")
    private String clientIp;

    /**
     * 支付主题
     * 支付时显示的商品信息
     */
    @TableField("subject")
    private String subject;

    /**
     * 支付描述
     */
    @TableField("description")
    private String description;

    /**
     * 回调通知状态
     * 0-未通知，1-通知成功，2-通知失败
     */
    @TableField("notify_status")
    private Integer notifyStatus;

    /**
     * 回调通知次数
     */
    @TableField("notify_count")
    private Integer notifyCount;

    /**
     * 最后通知时间
     */
    @TableField("last_notify_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastNotifyTime;

    /**
     * 失败原因
     */
    @TableField("failure_reason")
    private String failureReason;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}