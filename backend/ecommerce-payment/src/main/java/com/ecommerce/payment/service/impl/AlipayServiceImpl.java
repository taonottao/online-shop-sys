package com.ecommerce.payment.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradeCloseModel;
import com.alipay.api.domain.AlipayTradeFastpayRefundQueryModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradeCloseRequest;
import com.alipay.api.request.AlipayTradeFastpayRefundQueryRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradeCloseResponse;
import com.alipay.api.response.AlipayTradeFastpayRefundQueryResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;
import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.domain.entity.Refund;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.payment.enums.PaymentStatus;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.mapper.RefundMapper;
import com.ecommerce.payment.service.AlipayService;
import com.ecommerce.payment.service.PaymentService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Map;

/**
 * 支付宝支付服务实现类
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
@Service
public class AlipayServiceImpl implements AlipayService {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private PaymentMapper paymentMapper;
    
    @Autowired
    private RefundMapper refundMapper;
    
    @Value("${payment.alipay.app-id}")
    private String appId;
    
    @Value("${payment.alipay.private-key}")
    private String privateKey;
    
    @Value("${payment.alipay.public-key}")
    private String publicKey;
    
    @Value("${payment.alipay.gateway-url}")
    private String gatewayUrl;
    
    @Value("${payment.alipay.notify-url}")
    private String notifyUrl;
    
    @Value("${payment.alipay.return-url}")
    private String returnUrl;
    
    private AlipayClient alipayClient;
    
    @PostConstruct
    public void init() {
        this.alipayClient = new DefaultAlipayClient(
            gatewayUrl,
            appId,
            privateKey,
            "json",
            "UTF-8",
            publicKey,
            "RSA2"
        );
        log.info("支付宝客户端初始化完成");
    }
    
    @Override
    public String createAlipayOrder(PaymentCreateDTO paymentCreateDTO) {
        log.info("创建支付宝支付订单，订单号：{}", paymentCreateDTO.getOrderNo());
        
        try {
            // 创建API对应的request
            AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
            
            // 设置异步通知地址
            request.setNotifyUrl(notifyUrl);
            
            // 设置同步跳转地址
            request.setReturnUrl(returnUrl);
            
            // 填充业务参数
            AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
            model.setOutTradeNo(paymentCreateDTO.getOrderNo());
            model.setTotalAmount(paymentCreateDTO.getAmount().toString());
            model.setSubject(paymentCreateDTO.getSubject());
            model.setBody(paymentCreateDTO.getDescription());
            model.setTimeoutExpress("30m"); // 30分钟超时
            
            request.setBizModel(model);
            
            // 调用SDK生成表单
            AlipayTradeAppPayResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                log.info("支付宝订单创建成功，订单号：{}，支付宝交易号：{}", 
                    paymentCreateDTO.getOrderNo(), response.getTradeNo());
                return response.getBody();
            } else {
                log.error("支付宝订单创建失败，订单号：{}，错误码：{}，错误信息：{}", 
                    paymentCreateDTO.getOrderNo(), response.getCode(), response.getMsg());
                throw new BusinessException("支付宝订单创建失败：" + response.getMsg());
            }
            
        } catch (AlipayApiException e) {
            log.error("调用支付宝API异常，订单号：{}", paymentCreateDTO.getOrderNo(), e);
            throw new BusinessException("支付宝API调用异常：" + e.getMessage());
        }
    }
    
    @Override
    public boolean verifyAlipayCallback(String params) {
        log.info("验证支付宝回调签名");
        
        try {
            // 解析回调参数
            Map<String, String> paramsMap = JSONUtil.toBean(params, Map.class);
            
            // 验证签名
            boolean signVerified = AlipaySignature.rsaCheckV1(
                paramsMap, 
                publicKey, 
                "UTF-8", 
                "RSA2"
            );
            
            if (signVerified) {
                log.info("支付宝回调签名验证成功");
                return true;
            } else {
                log.warn("支付宝回调签名验证失败");
                return false;
            }
            
        } catch (Exception e) {
            log.error("支付宝回调签名验证异常", e);
            return false;
        }
    }
    
    @Override
    public boolean handleAlipayCallback(String callbackData) {
        log.info("处理支付宝支付回调");
        
        try {
            // 验证签名
            if (!verifyAlipayCallback(callbackData)) {
                log.warn("支付宝回调签名验证失败");
                return false;
            }
            
            // 解析回调数据
            Map<String, String> params = JSONUtil.toBean(callbackData, Map.class);
            
            String tradeStatus = params.get("trade_status");
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String totalAmount = params.get("total_amount");
            
            log.info("支付宝回调参数 - 订单号：{}，支付宝交易号：{}，交易状态：{}，金额：{}", 
                outTradeNo, tradeNo, tradeStatus, totalAmount);
            
            // 根据交易状态处理业务逻辑
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 支付成功，更新支付状态
                Payment payment = paymentMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderNo, outTradeNo)
                );
                
                if (payment != null) {
                    boolean updated = paymentService.updatePaymentStatus(
                        payment.getId(), 
                        PaymentStatus.SUCCESS, 
                        tradeNo
                    );
                    
                    if (updated) {
                        log.info("支付宝支付成功，订单号：{}，支付状态已更新", outTradeNo);
                        return true;
                    } else {
                        log.error("支付宝支付成功，但更新支付状态失败，订单号：{}", outTradeNo);
                        return false;
                    }
                } else {
                    log.error("支付宝回调处理失败，找不到对应的支付记录，订单号：{}", outTradeNo);
                    return false;
                }
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                // 交易关闭，更新支付状态为失败
                Payment payment = paymentMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderNo, outTradeNo)
                );
                
                if (payment != null) {
                    paymentService.updatePaymentStatus(
                        payment.getId(), 
                        PaymentStatus.FAILED, 
                        tradeNo
                    );
                }
                
                log.info("支付宝交易关闭，订单号：{}", outTradeNo);
                return true;
            } else {
                log.warn("未处理的支付宝交易状态：{}，订单号：{}", tradeStatus, outTradeNo);
                return false;
            }
            
        } catch (Exception e) {
            log.error("处理支付宝回调异常", e);
            return false;
        }
    }
    
    @Override
    public String queryAlipayOrderStatus(String orderNo) {
        log.info("查询支付宝订单状态，订单号：{}", orderNo);
        
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();
            model.setOutTradeNo(orderNo);
            
            request.setBizModel(model);
            
            AlipayTradeQueryResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                log.info("支付宝订单状态查询成功，订单号：{}，交易状态：{}", 
                    orderNo, response.getTradeStatus());
                return response.getTradeStatus();
            } else {
                log.error("支付宝订单状态查询失败，订单号：{}，错误码：{}，错误信息：{}", 
                    orderNo, response.getCode(), response.getMsg());
                throw new BusinessException("支付宝订单状态查询失败：" + response.getMsg());
            }
            
        } catch (AlipayApiException e) {
            log.error("查询支付宝订单状态异常，订单号：{}", orderNo, e);
            throw new BusinessException("支付宝API调用异常：" + e.getMessage());
        }
    }
    
    @Override
    public boolean closeAlipayOrder(String orderNo) {
        log.info("关闭支付宝订单，订单号：{}", orderNo);
        
        try {
            AlipayTradeCloseRequest request = new AlipayTradeCloseRequest();
            
            AlipayTradeCloseModel model = new AlipayTradeCloseModel();
            model.setOutTradeNo(orderNo);
            
            request.setBizModel(model);
            
            AlipayTradeCloseResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                log.info("支付宝订单关闭成功，订单号：{}", orderNo);
                return true;
            } else {
                log.error("支付宝订单关闭失败，订单号：{}，错误码：{}，错误信息：{}", 
                    orderNo, response.getCode(), response.getMsg());
                return false;
            }
            
        } catch (AlipayApiException e) {
            log.error("关闭支付宝订单异常，订单号：{}", orderNo, e);
            return false;
        }
    }
    
    @Override
    public String createAlipayRefund(RefundCreateDTO refundCreateDTO) {
        log.info("创建支付宝退款，支付ID：{}，退款金额：{}", 
            refundCreateDTO.getPaymentId(), refundCreateDTO.getRefundAmount());
        
        try {
            // 根据paymentId获取原始订单信息
            Payment payment = paymentMapper.selectById(refundCreateDTO.getPaymentId());
            if (payment == null) {
                throw new BusinessException("支付记录不存在");
            }
            
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            
            AlipayTradeRefundModel model = new AlipayTradeRefundModel();
            // 设置原始订单号
            model.setOutTradeNo(payment.getOrderNo());
            model.setRefundAmount(refundCreateDTO.getRefundAmount().toString());
            model.setRefundReason(refundCreateDTO.getRefundReason());
            // 退款单号
            model.setOutRequestNo("REF" + System.currentTimeMillis());
            
            request.setBizModel(model);
            
            AlipayTradeRefundResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                log.info("支付宝退款创建成功，支付ID：{}，支付宝退款单号：{}", 
                    refundCreateDTO.getPaymentId(), response.getTradeNo());
                return response.getTradeNo();
            } else {
                log.error("支付宝退款创建失败，支付ID：{}，错误码：{}，错误信息：{}", 
                    refundCreateDTO.getPaymentId(), response.getCode(), response.getMsg());
                throw new BusinessException("支付宝退款创建失败：" + response.getMsg());
            }
            
        } catch (AlipayApiException e) {
            log.error("创建支付宝退款异常，支付ID：{}", refundCreateDTO.getPaymentId(), e);
            throw new BusinessException("支付宝API调用异常：" + e.getMessage());
        }
    }
    
    @Override
    public String queryAlipayRefundStatus(String outTradeNo, String outRequestNo) {
        log.info("查询支付宝退款状态，订单号：{}，退款单号：{}", outTradeNo, outRequestNo);
        
        try {
            AlipayTradeFastpayRefundQueryRequest request = new AlipayTradeFastpayRefundQueryRequest();
            
            AlipayTradeFastpayRefundQueryModel model = new AlipayTradeFastpayRefundQueryModel();
            model.setOutTradeNo(outTradeNo);
            model.setOutRequestNo(outRequestNo);
            
            request.setBizModel(model);
            
            AlipayTradeFastpayRefundQueryResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                log.info("支付宝退款状态查询成功，订单号：{}，退款单号：{}，退款状态：{}", 
                    outTradeNo, outRequestNo, response.getRefundStatus());
                return response.getRefundStatus();
            } else {
                log.error("支付宝退款状态查询失败，订单号：{}，退款单号：{}，错误码：{}，错误信息：{}", 
                    outTradeNo, outRequestNo, response.getCode(), response.getMsg());
                throw new BusinessException("支付宝退款状态查询失败：" + response.getMsg());
            }
            
        } catch (AlipayApiException e) {
            log.error("查询支付宝退款状态异常，订单号：{}，退款单号：{}", outTradeNo, outRequestNo, e);
            throw new BusinessException("支付宝API调用异常：" + e.getMessage());
        }
    }
    
    @Override
    public boolean queryPaymentStatus(String paymentNo) {
        log.info("查询支付宝支付状态，支付流水号：{}", paymentNo);
        
        try {
            String tradeStatus = queryAlipayOrderStatus(paymentNo);
            return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
        } catch (Exception e) {
            log.error("查询支付宝支付状态异常，支付流水号：{}", paymentNo, e);
            return false;
        }
    }
    
    @Override
    public boolean closePayment(String paymentNo) {
        log.info("关闭支付宝支付订单，支付流水号：{}", paymentNo);
        
        try {
            return closeAlipayOrder(paymentNo);
        } catch (Exception e) {
            log.error("关闭支付宝支付订单异常，支付流水号：{}", paymentNo, e);
            return false;
        }
    }
    
    @Override
    public String queryRefundStatus(String refundNo) {
        log.info("查询支付宝退款状态，退款单号：{}", refundNo);
        
        try {
            // 根据退款单号查询退款记录
            Refund refund = refundMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Refund>()
                    .eq(Refund::getRefundNo, refundNo)
            );
            
            if (refund == null) {
                throw new BusinessException("退款记录不存在");
            }
            
            // 获取原始订单号
            Payment payment = paymentMapper.selectById(refund.getPaymentId());
            if (payment == null) {
                throw new BusinessException("原始支付记录不存在");
            }
            
            // 调用支付宝退款查询接口
            return queryAlipayRefundStatus(payment.getOrderNo(), refund.getRefundNo());
            
        } catch (Exception e) {
            log.error("查询支付宝退款状态异常，退款单号：{}", refundNo, e);
            throw new BusinessException("查询退款状态失败：" + e.getMessage());
        }
    }
    
    @Override
    public boolean handleAlipayRefundCallback(String callbackData) {
        log.info("处理支付宝退款回调，回调数据：{}", callbackData);
        
        try {
            // 解析回调数据
            Map<String, String> params = JSONUtil.toBean(callbackData, Map.class);
            
            // 验证签名
            if (!verifyAlipayCallback(callbackData)) {
                log.error("支付宝退款回调签名验证失败");
                return false;
            }
            
            String outRequestNo = params.get("out_request_no"); // 退款单号
            String refundStatus = params.get("refund_status"); // 退款状态
            
            if (StrUtil.isBlank(outRequestNo)) {
                log.error("支付宝退款回调缺少退款单号");
                return false;
            }
            
            // 根据退款单号查询退款记录
            Refund refund = refundMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Refund>()
                    .eq(Refund::getRefundNo, outRequestNo)
            );
            
            if (refund == null) {
                log.error("支付宝退款回调处理失败，找不到对应的退款记录，退款单号：{}", outRequestNo);
                return false;
            }
            
            // 更新退款状态
            if ("REFUND_SUCCESS".equals(refundStatus)) {
                refund.setStatus(com.ecommerce.payment.enums.RefundStatus.SUCCESS.getCode());
                refund.setRefundTime(LocalDateTime.now());
                refund.setUpdatedTime(LocalDateTime.now());
                
                int updated = refundMapper.updateById(refund);
                if (updated > 0) {
                    log.info("支付宝退款成功，退款单号：{}", outRequestNo);
                    return true;
                } else {
                    log.error("支付宝退款成功，但更新退款状态失败，退款单号：{}", outRequestNo);
                    return false;
                }
            } else {
                log.warn("未处理的支付宝退款状态：{}，退款单号：{}", refundStatus, outRequestNo);
                return false;
            }
            
        } catch (Exception e) {
            log.error("处理支付宝退款回调异常", e);
            return false;
        }
    }
}