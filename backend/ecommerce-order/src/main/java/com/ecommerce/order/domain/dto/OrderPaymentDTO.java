package com.ecommerce.order.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单支付DTO
 * 用于接收订单支付的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderPaymentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 支付方式（1-支付宝，2-微信，3-银行卡，4-余额）
     */
    @NotNull(message = "支付方式不能为空")
    @Min(value = 1, message = "支付方式值无效")
    @Max(value = 4, message = "支付方式值无效")
    private Integer paymentMethod;

    /**
     * 支付金额
     */
    @NotNull(message = "支付金额不能为空")
    @DecimalMin(value = "0.01", message = "支付金额必须大于0")
    private BigDecimal paymentAmount;

    /**
     * 支付密码（余额支付时需要）
     */
    private String paymentPassword;

    /**
     * 银行卡号（银行卡支付时需要）
     */
    private String bankCardNo;

    /**
     * 支付备注
     */
    @Size(max = 500, message = "支付备注长度不能超过500个字符")
    private String paymentRemark;

    /**
     * 客户端IP
     */
    private String clientIp;

    /**
     * 回调地址
     */
    @Size(max = 500, message = "回调地址长度不能超过500个字符")
    private String notifyUrl;

    /**
     * 返回地址
     */
    @Size(max = 500, message = "返回地址长度不能超过500个字符")
    private String returnUrl;

    /**
     * 交易流水号
     * 第三方支付平台返回的交易流水号
     */
    private String transactionId;

    // Getter and Setter methods
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(Integer paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public String getPaymentPassword() {
        return paymentPassword;
    }

    public void setPaymentPassword(String paymentPassword) {
        this.paymentPassword = paymentPassword;
    }

    public String getBankCardNo() {
        return bankCardNo;
    }

    public void setBankCardNo(String bankCardNo) {
        this.bankCardNo = bankCardNo;
    }

    public String getPaymentRemark() {
        return paymentRemark;
    }

    public void setPaymentRemark(String paymentRemark) {
        this.paymentRemark = paymentRemark;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
}