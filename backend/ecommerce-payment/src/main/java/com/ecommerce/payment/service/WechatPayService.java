package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;

/**
 * 微信支付服务接口
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public interface WechatPayService {
    
    /**
     * 创建微信支付订单
     * 
     * @param paymentCreateDTO 支付创建DTO
     * @return 支付参数
     */
    String createWechatPayOrder(PaymentCreateDTO paymentCreateDTO);
    
    /**
     * 验证微信支付回调签名
     * 
     * @param timestamp 时间戳
     * @param nonce 随机字符串
     * @param body 请求体
     * @param signature 签名
     * @return 是否验证通过
     */
    boolean verifyWechatPayCallback(String timestamp, String nonce, String body, String signature);
    
    /**
     * 处理微信支付回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handleWechatPayCallback(String callbackData);
    
    /**
     * 查询微信支付订单状态
     * 
     * @param outTradeNo 商户订单号
     * @return 订单状态
     */
    String queryWechatPayOrderStatus(String outTradeNo);
    
    /**
     * 关闭微信支付订单
     * 
     * @param outTradeNo 商户订单号
     * @return 是否关闭成功
     */
    boolean closeWechatPayOrder(String outTradeNo);
    
    /**
     * 创建微信支付退款
     * 
     * @param refundCreateDTO 退款创建DTO
     * @return 退款结果
     */
    String createWechatPayRefund(RefundCreateDTO refundCreateDTO);
    
    /**
     * 查询微信支付退款状态
     * 
     * @param outRefundNo 商户退款单号
     * @return 退款状态
     */
    String queryWechatPayRefundStatus(String outRefundNo);
    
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
     * 处理微信支付退款回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handleWechatPayRefundCallback(String callbackData);
    
    /**
     * 查询退款状态
     * 
     * @param refundNo 退款流水号
     * @return 退款状态
     */
    String queryRefundStatus(String refundNo);
}