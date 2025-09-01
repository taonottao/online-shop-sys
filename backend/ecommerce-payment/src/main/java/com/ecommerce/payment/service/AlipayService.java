package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;

/**
 * 支付宝支付服务接口
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public interface AlipayService {
    
    /**
     * 创建支付宝支付订单
     * 
     * @param paymentCreateDTO 支付创建DTO
     * @return 支付表单或二维码
     */
    String createAlipayOrder(PaymentCreateDTO paymentCreateDTO);
    
    /**
     * 验证支付宝回调签名
     * 
     * @param params 回调参数
     * @return 是否验证通过
     */
    boolean verifyAlipayCallback(String params);
    
    /**
     * 处理支付宝支付回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handleAlipayCallback(String callbackData);
    
    /**
     * 查询支付宝订单状态
     * 
     * @param outTradeNo 商户订单号
     * @return 订单状态
     */
    String queryAlipayOrderStatus(String outTradeNo);
    
    /**
     * 关闭支付宝订单
     * 
     * @param outTradeNo 商户订单号
     * @return 是否关闭成功
     */
    boolean closeAlipayOrder(String outTradeNo);
    
    /**
     * 创建支付宝退款
     * 
     * @param refundCreateDTO 退款创建DTO
     * @return 退款结果
     */
    String createAlipayRefund(RefundCreateDTO refundCreateDTO);
    
    /**
     * 查询支付宝退款状态
     * 
     * @param outTradeNo 商户订单号
     * @param outRequestNo 退款请求号
     * @return 退款状态
     */
    String queryAlipayRefundStatus(String outTradeNo, String outRequestNo);
    
    /**
     * 查询支付状态
     * 
     * @param paymentNo 支付流水号
     * @return 是否已支付
     */
    boolean queryPaymentStatus(String paymentNo);
    
    /**
     * 关闭支付订单
     * 
     * @param paymentNo 支付流水号
     * @return 是否关闭成功
     */
    boolean closePayment(String paymentNo);
    
    /**
     * 处理支付宝退款回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handleAlipayRefundCallback(String callbackData);
    
    /**
     * 查询退款状态
     * 
     * @param refundNo 退款流水号
     * @return 退款状态
     */
    String queryRefundStatus(String refundNo);
}