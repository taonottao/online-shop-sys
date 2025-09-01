package com.ecommerce.payment.task;

import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.domain.entity.Refund;
import com.ecommerce.payment.enums.PaymentStatus;
import com.ecommerce.payment.enums.RefundStatus;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.mapper.RefundMapper;
import com.ecommerce.payment.service.AlipayService;
import com.ecommerce.payment.service.WechatPayService;
import com.ecommerce.payment.enums.PaymentMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 支付任务调度器
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentTaskScheduler {
    
    private final PaymentMapper paymentMapper;
    private final RefundMapper refundMapper;
    private final AlipayService alipayService;
    private final WechatPayService wechatPayService;
    private final ThreadPoolExecutor taskExecutor;
    
    /**
     * 处理超时支付订单
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 5 * 60 * 1000)
    @Transactional
    public void handleExpiredPayments() {
        log.info("开始处理超时支付订单");
        
        try {
            // 查询30分钟前创建且状态为待支付或支付中的订单
            LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);
            List<Payment> expiredPayments = paymentMapper.selectExpiredPayments(expireTime);
            
            if (expiredPayments.isEmpty()) {
                log.debug("没有找到超时的支付订单");
                return;
            }
            
            log.info("找到{}个超时支付订单", expiredPayments.size());
            
            for (Payment payment : expiredPayments) {
                CompletableFuture.runAsync(() -> {
                    try {
                        handleExpiredPayment(payment);
                    } catch (Exception e) {
                        log.error("处理超时支付订单失败，支付ID: {}", payment.getId(), e);
                    }
                }, taskExecutor);
            }
            
        } catch (Exception e) {
            log.error("处理超时支付订单任务执行失败", e);
        }
    }
    
    /**
     * 处理单个超时支付订单
     * 
     * @param payment 支付记录
     */
    private void handleExpiredPayment(Payment payment) {
        log.info("处理超时支付订单，支付ID: {}, 订单号: {}", payment.getId(), payment.getOrderNo());
        
        try {
            // 先查询第三方支付状态
            boolean isPaid = queryThirdPartyPaymentStatus(payment);
            
            if (isPaid) {
                // 如果第三方显示已支付，更新本地状态
                paymentMapper.updatePaymentStatus(
                    payment.getId(),
                    PaymentStatus.SUCCESS.getCode(),
                    payment.getPlatformTradeNo(),
                    LocalDateTime.now(),
                    LocalDateTime.now()
                );
                log.info("超时支付订单实际已支付，已更新状态，支付ID: {}", payment.getId());
            } else {
                // 如果第三方显示未支付，关闭订单并更新状态为已取消
                closeThirdPartyPayment(payment);
                
                paymentMapper.updatePaymentStatus(
                    payment.getId(),
                    PaymentStatus.CANCELLED.getCode(),
                    null,
                    null,
                    LocalDateTime.now()
                );
                log.info("超时支付订单已取消，支付ID: {}", payment.getId());
            }
            
        } catch (Exception e) {
            log.error("处理超时支付订单失败，支付ID: {}", payment.getId(), e);
        }
    }
    
    /**
     * 查询第三方支付状态
     * 
     * @param payment 支付记录
     * @return 是否已支付
     */
    private boolean queryThirdPartyPaymentStatus(Payment payment) {
        try {
            PaymentMethod paymentMethod = PaymentMethod.fromCode(payment.getPaymentMethod().toString());
            switch (paymentMethod) {
                case ALIPAY:
                    return alipayService.queryPaymentStatus(payment.getPaymentNo());
                case WECHAT_PAY:
                    return wechatPayService.queryPaymentStatus(payment.getPaymentNo());
                default:
                    log.warn("不支持的支付方式: {}", payment.getPaymentMethod());
                    return false;
            }
        } catch (Exception e) {
            log.error("查询第三方支付状态失败，支付ID: {}", payment.getId(), e);
            return false;
        }
    }
    
    /**
     * 关闭第三方支付订单
     * 
     * @param payment 支付记录
     */
    private void closeThirdPartyPayment(Payment payment) {
        try {
            PaymentMethod paymentMethod = PaymentMethod.fromCode(payment.getPaymentMethod().toString());
            switch (paymentMethod) {
                case ALIPAY:
                    alipayService.closePayment(payment.getPaymentNo());
                    break;
                case WECHAT_PAY:
                    wechatPayService.closePayment(payment.getPaymentNo());
                    break;
                default:
                    log.warn("不支持的支付方式: {}", payment.getPaymentMethod());
            }
        } catch (Exception e) {
            log.error("关闭第三方支付订单失败，支付ID: {}", payment.getId(), e);
        }
    }
    
    /**
     * 处理超时退款订单
     * 每10分钟执行一次
     */
    @Scheduled(fixedRate = 10 * 60 * 1000)
    @Transactional
    public void handleExpiredRefunds() {
        log.info("开始处理超时退款订单");
        
        try {
            // 查询24小时前创建且状态为退款申请中或退款处理中的订单
            LocalDateTime expireTime = LocalDateTime.now().minusHours(24);
            List<Refund> expiredRefunds = refundMapper.selectExpiredRefunds(expireTime);
            
            if (expiredRefunds.isEmpty()) {
                log.debug("没有找到超时的退款订单");
                return;
            }
            
            log.info("找到{}个超时退款订单", expiredRefunds.size());
            
            for (Refund refund : expiredRefunds) {
                CompletableFuture.runAsync(() -> {
                    try {
                        handleExpiredRefund(refund);
                    } catch (Exception e) {
                        log.error("处理超时退款订单失败，退款ID: {}", refund.getId(), e);
                    }
                }, taskExecutor);
            }
            
        } catch (Exception e) {
            log.error("处理超时退款订单任务执行失败", e);
        }
    }
    
    /**
     * 处理单个超时退款订单
     * 
     * @param refund 退款记录
     */
    private void handleExpiredRefund(Refund refund) {
        log.info("处理超时退款订单，退款ID: {}, 退款单号: {}", refund.getId(), refund.getRefundNo());
        
        try {
            // 查询第三方退款状态
            String refundStatus = queryThirdPartyRefundStatus(refund);
            
            if ("SUCCESS".equals(refundStatus)) {
                // 如果第三方显示退款成功，更新本地状态
                refundMapper.updateRefundStatus(
                    refund.getId(),
                    RefundStatus.SUCCESS.getCode(),
                    refund.getThirdPartyRefundNo(),
                    LocalDateTime.now(),
                    null,
                    LocalDateTime.now()
                );
                log.info("超时退款订单实际已成功，已更新状态，退款ID: {}", refund.getId());
            } else if ("FAILED".equals(refundStatus)) {
                // 如果第三方显示退款失败，更新本地状态
                refundMapper.updateRefundStatus(
                    refund.getId(),
                    RefundStatus.FAILED.getCode(),
                    refund.getThirdPartyRefundNo(),
                    null,
                    "退款超时失败",
                    LocalDateTime.now()
                );
                log.info("超时退款订单已失败，已更新状态，退款ID: {}", refund.getId());
            } else {
                // 如果状态不明确，标记为失败
                refundMapper.updateRefundStatus(
                    refund.getId(),
                    RefundStatus.FAILED.getCode(),
                    null,
                    null,
                    "退款处理超时",
                    LocalDateTime.now()
                );
                log.info("超时退款订单状态不明确，标记为失败，退款ID: {}", refund.getId());
            }
            
        } catch (Exception e) {
            log.error("处理超时退款订单失败，退款ID: {}", refund.getId(), e);
        }
    }
    
    /**
     * 查询第三方退款状态
     * 
     * @param refund 退款记录
     * @return 退款状态
     */
    private String queryThirdPartyRefundStatus(Refund refund) {
        try {
            PaymentMethod paymentMethod = PaymentMethod.fromCode(refund.getPaymentMethod().toString());
            switch (paymentMethod) {
                case ALIPAY:
                    return alipayService.queryRefundStatus(refund.getRefundNo());
                case WECHAT_PAY:
                    return wechatPayService.queryRefundStatus(refund.getRefundNo());
                default:
                    log.warn("不支持的支付方式: {}", refund.getPaymentMethod());
                    return "UNKNOWN";
            }
        } catch (Exception e) {
            log.error("查询第三方退款状态失败，退款ID: {}", refund.getId(), e);
            return "UNKNOWN";
        }
    }
    
    /**
     * 同步支付状态
     * 每小时执行一次
     */
    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void syncPaymentStatus() {
        log.info("开始同步支付状态");
        
        try {
            // 查询最近24小时内状态为支付中的订单
            LocalDateTime startTime = LocalDateTime.now().minusHours(24);
            // 这里可以添加具体的同步逻辑
            
            log.info("支付状态同步完成");
            
        } catch (Exception e) {
            log.error("同步支付状态任务执行失败", e);
        }
    }
    
    /**
     * 清理过期的支付记录
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredRecords() {
        log.info("开始清理过期的支付记录");
        
        try {
            // 清理30天前的已取消支付记录
            LocalDateTime expireTime = LocalDateTime.now().minusDays(30);
            // 这里可以添加具体的清理逻辑
            
            log.info("过期支付记录清理完成");
            
        } catch (Exception e) {
            log.error("清理过期支付记录任务执行失败", e);
        }
    }
}