package com.ecommerce.payment.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付信息视图对象
 * 用于返回支付信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class PaymentVO {

    /**
     * 支付ID
     */
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 支付流水号
     */
    private String paymentNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 支付方式
     * ALIPAY-支付宝，WECHAT-微信支付，BANK_CARD-银行卡等
     */
    private String paymentMethod;

    /**
     * 支付方式名称
     */
    private String paymentMethodName;

    /**
     * 支付方式描述
     */
    private String paymentMethodDesc;

    /**
     * 支付渠道
     * 如：APP、H5、PC、小程序等
     */
    private String channel;

    /**
     * 支付状态
     * PENDING-待支付，SUCCESS-支付成功，FAILED-支付失败，CANCELLED-已取消
     */
    private String status;

    /**
     * 支付状态名称
     */
    private String statusName;

    /**
     * 支付状态描述
     */
    private String statusDesc;

    /**
     * 第三方支付流水号
     */
    private String thirdPartyNo;

    /**
     * 支付主题
     */
    private String subject;

    /**
     * 支付描述
     */
    private String description;

    /**
     * 支付客户端IP
     */
    private String clientIp;

    /**
     * 支付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 获取支付方式名称
     * 
     * @return 支付方式名称
     */
    public String getPaymentMethodName() {
        if (paymentMethodName != null) {
            return paymentMethodName;
        }
        
        if (paymentMethod == null) {
            return "未知";
        }
        
        switch (paymentMethod) {
            case "ALIPAY":
                return "支付宝";
            case "WECHAT":
                return "微信支付";
            case "BANK_CARD":
                return "银行卡";
            case "BALANCE":
                return "余额支付";
            default:
                return "其他";
        }
    }

    /**
     * 获取支付状态名称
     * 
     * @return 支付状态名称
     */
    public String getStatusName() {
        if (statusName != null) {
            return statusName;
        }
        
        if (status == null) {
            return "未知";
        }
        
        switch (status) {
            case "PENDING":
                return "待支付";
            case "SUCCESS":
                return "支付成功";
            case "FAILED":
                return "支付失败";
            case "CANCELLED":
                return "已取消";
            case "REFUNDED":
                return "已退款";
            case "PARTIAL_REFUNDED":
                return "部分退款";
            default:
                return "未知";
        }
    }
}