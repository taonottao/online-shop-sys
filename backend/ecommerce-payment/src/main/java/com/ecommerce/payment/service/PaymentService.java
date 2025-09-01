package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.PaymentQueryDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;
import com.ecommerce.payment.domain.vo.PaymentVO;
import com.ecommerce.payment.domain.vo.RefundVO;
import com.ecommerce.payment.enums.PaymentMethod;
import com.ecommerce.payment.enums.PaymentStatus;

import java.util.List;
import java.util.Map;

/**
 * 支付服务接口
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public interface PaymentService {
    
    /**
     * 创建支付订单
     * 
     * @param paymentCreateDTO 支付创建DTO
     * @return 支付信息
     */
    PaymentVO createPayment(PaymentCreateDTO paymentCreateDTO);
    
    /**
     * 根据支付ID查询支付信息
     * 
     * @param paymentId 支付ID
     * @return 支付信息
     */
    PaymentVO getPaymentById(Long paymentId);
    
    /**
     * 根据订单号查询最新支付信息
     * 
     * @param orderNo 订单号
     * @return 支付信息
     */
    PaymentVO getPaymentByOrderNo(String orderNo);
    
    /**
     * 根据订单号查询支付状态
     * 
     * @param orderNo 订单号
     * @return 支付状态信息
     */
    PaymentVO getPaymentStatusByOrderNo(String orderNo);
    
    /**
     * 根据订单号查询支付记录列表
     * 
     * @param orderNo 订单号
     * @return 支付记录列表
     */
    List<PaymentVO> getPaymentsByOrderNo(String orderNo);
    
    /**
     * 根据第三方支付流水号查询支付信息
     * 
     * @param thirdPartyTradeNo 第三方支付流水号
     * @return 支付信息
     */
    PaymentVO getPaymentByThirdPartyTradeNo(String thirdPartyTradeNo);
    
    /**
     * 更新支付状态
     * 
     * @param paymentId 支付ID
     * @param status 支付状态
     * @param thirdPartyTradeNo 第三方支付流水号
     * @return 是否更新成功
     */
    boolean updatePaymentStatus(Long paymentId, PaymentStatus status, String thirdPartyTradeNo);
    
    /**
     * 处理支付回调
     * 
     * @param paymentMethod 支付方式
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handlePaymentCallback(String paymentMethod, Map<String, String> callbackData);
    
    /**
     * 查询用户支付记录
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 支付记录列表
     */
    List<PaymentVO> getUserPayments(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 查询用户支付记录
     * 
     * @param queryDTO 查询条件
     * @return 支付记录列表
     */
    List<PaymentVO> getUserPaymentRecords(PaymentQueryDTO queryDTO);
    
    /**
     * 创建退款申请
     * 
     * @param refundCreateDTO 退款创建DTO
     * @return 退款信息
     */
    RefundVO createRefund(RefundCreateDTO refundCreateDTO);
    
    /**
     * 处理退款
     * 
     * @param refundId 退款ID
     * @return 是否处理成功
     */
    boolean processRefund(Long refundId);
    
    /**
     * 查询退款信息
     * 
     * @param refundId 退款ID
     * @return 退款信息
     */
    RefundVO getRefundById(Long refundId);
    
    /**
     * 根据支付ID查询退款记录
     * 
     * @param paymentId 支付ID
     * @return 退款记录列表
     */
    List<RefundVO> getRefundsByPaymentId(Long paymentId);
    
    /**
     * 分页查询用户退款记录
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 退款记录列表
     */
    List<RefundVO> getUserRefunds(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 取消支付
     * 
     * @param paymentId 支付ID
     * @return 是否取消成功
     */
    boolean cancelPayment(Long paymentId);
    
    /**
     * 验证支付签名
     * 
     * @param paymentMethod 支付方式
     * @param params 参数
     * @param signature 签名
     * @return 是否验证通过
     */
    boolean verifySignature(PaymentMethod paymentMethod, String params, String signature);
    
    /**
     * 处理退款回调
     * 
     * @param paymentMethod 支付方式
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handleRefundCallback(String paymentMethod, Map<String, String> callbackData);
}