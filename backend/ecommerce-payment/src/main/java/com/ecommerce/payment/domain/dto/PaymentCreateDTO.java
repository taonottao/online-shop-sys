package com.ecommerce.payment.domain.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 支付创建请求DTO
 * 用于创建支付订单的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class PaymentCreateDTO {

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 支付金额
     */
    @NotNull(message = "支付金额不能为空")
    @DecimalMin(value = "0.01", message = "支付金额必须大于0.01")
    private BigDecimal amount;

    /**
     * 支付方式
     * ALIPAY-支付宝，WECHAT-微信支付，BANK_CARD-银行卡等
     */
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    /**
     * 支付渠道
     * 如：APP、H5、PC、小程序等
     */
    private String channel;

    /**
     * 支付客户端IP
     */
    private String clientIp;

    /**
     * 支付主题
     * 支付时显示的商品信息
     */
    @NotBlank(message = "支付主题不能为空")
    private String subject;

    /**
     * 支付描述
     */
    private String description;

    /**
     * 回调通知地址
     */
    private String notifyUrl;

    /**
     * 同步返回地址
     */
    private String returnUrl;

    /**
     * 备注
     */
    private String remark;
}