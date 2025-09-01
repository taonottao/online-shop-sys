package com.ecommerce.payment.exception;

import com.ecommerce.common.exception.BusinessException;

/**
 * 支付异常类
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class PaymentException extends BusinessException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 支付异常错误码
     */
    public static final String PAYMENT_NOT_FOUND = "PAYMENT_NOT_FOUND";
    public static final String PAYMENT_STATUS_ERROR = "PAYMENT_STATUS_ERROR";
    public static final String PAYMENT_AMOUNT_ERROR = "PAYMENT_AMOUNT_ERROR";
    public static final String PAYMENT_METHOD_NOT_SUPPORTED = "PAYMENT_METHOD_NOT_SUPPORTED";
    public static final String PAYMENT_CONFIG_ERROR = "PAYMENT_CONFIG_ERROR";
    public static final String PAYMENT_SIGNATURE_ERROR = "PAYMENT_SIGNATURE_ERROR";
    public static final String PAYMENT_TIMEOUT = "PAYMENT_TIMEOUT";
    public static final String PAYMENT_DUPLICATE = "PAYMENT_DUPLICATE";
    public static final String PAYMENT_CANCELLED = "PAYMENT_CANCELLED";
    public static final String PAYMENT_FAILED = "PAYMENT_FAILED";
    
    /**
     * 退款异常错误码
     */
    public static final String REFUND_NOT_FOUND = "REFUND_NOT_FOUND";
    public static final String REFUND_STATUS_ERROR = "REFUND_STATUS_ERROR";
    public static final String REFUND_AMOUNT_ERROR = "REFUND_AMOUNT_ERROR";
    public static final String REFUND_EXCEED_LIMIT = "REFUND_EXCEED_LIMIT";
    public static final String REFUND_TIMEOUT = "REFUND_TIMEOUT";
    public static final String REFUND_FAILED = "REFUND_FAILED";
    
    /**
     * 第三方支付异常错误码
     */
    public static final String ALIPAY_ERROR = "ALIPAY_ERROR";
    public static final String WECHAT_ERROR = "WECHAT_ERROR";
    public static final String THIRD_PARTY_ERROR = "THIRD_PARTY_ERROR";
    
    public PaymentException(String message) {
        super(message);
    }
    
    public PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public PaymentException(Integer code, String message) {
        super(code, message);
    }
    
    public PaymentException(Integer code, String message, Throwable cause) {
        super(code, message, cause);
    }
    
    /**
     * 支付记录不存在
     */
    public static PaymentException paymentNotFound(Long paymentId) {
        return new PaymentException("支付记录不存在，ID: " + paymentId);
    }
    
    /**
     * 支付记录不存在（根据订单号）
     */
    public static PaymentException paymentNotFoundByOrderNo(String orderNo) {
        return new PaymentException("支付记录不存在，订单号: " + orderNo);
    }
    
    /**
     * 支付状态错误
     */
    public static PaymentException paymentStatusError(String currentStatus, String expectedStatus) {
        return new PaymentException(String.format("支付状态错误，当前状态: %s，期望状态: %s", currentStatus, expectedStatus));
    }
    
    /**
     * 支付金额错误
     */
    public static PaymentException paymentAmountError(String message) {
        return new PaymentException("支付金额错误: " + message);
    }
    
    /**
     * 不支持的支付方式
     */
    public static PaymentException paymentMethodNotSupported(String paymentMethod) {
        return new PaymentException("不支持的支付方式: " + paymentMethod);
    }
    
    /**
     * 支付配置错误
     */
    public static PaymentException paymentConfigError(String message) {
        return new PaymentException("支付配置错误: " + message);
    }
    
    /**
     * 支付签名验证失败
     */
    public static PaymentException paymentSignatureError() {
        return new PaymentException("支付签名验证失败");
    }
    
    /**
     * 支付超时
     */
    public static PaymentException paymentTimeout(Long paymentId) {
        return new PaymentException("支付超时，支付ID: " + paymentId);
    }
    
    /**
     * 重复支付
     */
    public static PaymentException paymentDuplicate(String orderNo) {
        return new PaymentException("重复支付，订单号: " + orderNo);
    }
    
    /**
     * 支付已取消
     */
    public static PaymentException paymentCancelled(Long paymentId) {
        return new PaymentException("支付已取消，支付ID: " + paymentId);
    }
    
    /**
     * 支付失败
     */
    public static PaymentException paymentFailed(String reason) {
        return new PaymentException("支付失败: " + reason);
    }
    
    /**
     * 退款记录不存在
     */
    public static PaymentException refundNotFound(Long refundId) {
        return new PaymentException("退款记录不存在，ID: " + refundId);
    }
    
    /**
     * 退款状态错误
     */
    public static PaymentException refundStatusError(String currentStatus, String expectedStatus) {
        return new PaymentException(String.format("退款状态错误，当前状态: %s，期望状态: %s", currentStatus, expectedStatus));
    }
    
    /**
     * 退款金额错误
     */
    public static PaymentException refundAmountError(String message) {
        return new PaymentException("退款金额错误: " + message);
    }
    
    /**
     * 退款金额超出限制
     */
    public static PaymentException refundExceedLimit(String message) {
        return new PaymentException("退款金额超出限制: " + message);
    }
    
    /**
     * 退款超时
     */
    public static PaymentException refundTimeout(Long refundId) {
        return new PaymentException("退款超时，退款ID: " + refundId);
    }
    
    /**
     * 退款失败
     */
    public static PaymentException refundFailed(String reason) {
        return new PaymentException("退款失败: " + reason);
    }
    
    /**
     * 支付宝接口错误
     */
    public static PaymentException alipayError(String message) {
        return new PaymentException("支付宝接口错误: " + message);
    }
    
    /**
     * 支付宝接口错误（带异常）
     */
    public static PaymentException alipayError(String message, Throwable cause) {
        return new PaymentException("支付宝接口错误: " + message, cause);
    }
    
    /**
     * 微信支付接口错误
     */
    public static PaymentException wechatError(String message) {
        return new PaymentException("微信支付接口错误: " + message);
    }
    
    /**
     * 微信支付接口错误（带异常）
     */
    public static PaymentException wechatError(String message, Throwable cause) {
        return new PaymentException("微信支付接口错误: " + message, cause);
    }
    
    /**
     * 第三方支付接口错误
     */
    public static PaymentException thirdPartyError(String paymentMethod, String message) {
        return new PaymentException(
            String.format("%s接口错误: %s", paymentMethod, message));
    }
    
    /**
     * 第三方支付接口错误（带异常）
     */
    public static PaymentException thirdPartyError(String paymentMethod, String message, Throwable cause) {
        return new PaymentException(
            String.format("%s接口错误: %s", paymentMethod, message), cause);
    }
}