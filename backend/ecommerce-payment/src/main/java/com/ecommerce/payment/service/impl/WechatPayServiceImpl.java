package com.ecommerce.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ecommerce.payment.domain.dto.PaymentCreateDTO;
import com.ecommerce.payment.domain.dto.RefundCreateDTO;
import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.domain.entity.Refund;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.payment.enums.PaymentStatus;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.mapper.RefundMapper;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.payment.service.WechatPayService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信支付服务实现类
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
@Service
public class WechatPayServiceImpl implements WechatPayService {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private PaymentMapper paymentMapper;
    
    @Autowired
    private RefundMapper refundMapper;
    
    @Value("${payment.wechat.app-id}")
    private String appId;
    
    @Value("${payment.wechat.mch-id}")
    private String mchId;
    
    @Value("${payment.wechat.private-key-path}")
    private String privateKeyPath;
    
    @Value("${payment.wechat.mch-serial-no}")
    private String mchSerialNo;
    
    @Value("${payment.wechat.api-v3-key}")
    private String apiV3Key;
    
    @Value("${payment.wechat.notify-url}")
    private String notifyUrl;
    
    private static final String WECHAT_PAY_BASE_URL = "https://api.mch.weixin.qq.com";
    private static final String UNIFIED_ORDER_URL = "/v3/pay/transactions/app";
    private static final String QUERY_ORDER_URL = "/v3/pay/transactions/out-trade-no/";
    private static final String CLOSE_ORDER_URL = "/v3/pay/transactions/out-trade-no/";
    private static final String REFUND_URL = "/v3/refund/domestic/refunds";
    private static final String QUERY_REFUND_URL = "/v3/refund/domestic/refunds/";
    
    private RestTemplate restTemplate;
    private PrivateKey privateKey;
    
    @PostConstruct
    public void init() {
        this.restTemplate = new RestTemplate();
        // 这里应该加载私钥文件，简化处理
        log.info("微信支付客户端初始化完成");
    }
    
    @Override
    public String createWechatPayOrder(PaymentCreateDTO paymentCreateDTO) {
        log.info("创建微信支付订单，订单号：{}", paymentCreateDTO.getOrderNo());
        
        try {
            // 构建请求参数
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("appid", appId);
            requestBody.put("mchid", mchId);
            requestBody.put("description", paymentCreateDTO.getSubject());
            requestBody.put("out_trade_no", paymentCreateDTO.getOrderNo());
            requestBody.put("notify_url", notifyUrl);
            
            // 金额信息
            Map<String, Object> amount = new HashMap<>();
            amount.put("total", paymentCreateDTO.getAmount().multiply(new java.math.BigDecimal("100")).intValue()); // 转换为分
            amount.put("currency", "CNY");
            requestBody.put("amount", amount);
            
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", buildAuthorizationHeader("POST", UNIFIED_ORDER_URL, JSONUtil.toJsonStr(requestBody)));
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "ecommerce-payment");
            
            HttpEntity<String> entity = new HttpEntity<>(JSONUtil.toJsonStr(requestBody), headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                WECHAT_PAY_BASE_URL + UNIFIED_ORDER_URL,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject responseBody = JSONUtil.parseObj(response.getBody());
                String prepayId = responseBody.getStr("prepay_id");
                
                if (StrUtil.isNotBlank(prepayId)) {
                    log.info("微信支付订单创建成功，订单号：{}，预支付ID：{}", 
                        paymentCreateDTO.getOrderNo(), prepayId);
                    
                    // 构建APP调起支付的参数
                    return buildAppPayParams(prepayId);
                } else {
                    log.error("微信支付订单创建失败，订单号：{}，响应：{}", 
                        paymentCreateDTO.getOrderNo(), response.getBody());
                    throw new BusinessException("微信支付订单创建失败");
                }
            } else {
                log.error("微信支付API调用失败，订单号：{}，状态码：{}，响应：{}", 
                    paymentCreateDTO.getOrderNo(), response.getStatusCode(), response.getBody());
                throw new BusinessException("微信支付API调用失败");
            }
            
        } catch (Exception e) {
            log.error("创建微信支付订单异常，订单号：{}", paymentCreateDTO.getOrderNo(), e);
            throw new BusinessException("微信支付订单创建异常：" + e.getMessage());
        }
    }
    
    @Override
    public boolean verifyWechatPayCallback(String timestamp, String nonce, String body, String signature) {
        log.info("验证微信支付回调签名");
        
        try {
            // 构建验签字符串
            String signStr = timestamp + "\n" + nonce + "\n" + body + "\n";
            
            // 验证签名（这里简化处理，实际应该使用微信支付平台证书验签）
            boolean verified = verifySignature(signStr, signature);
            
            if (verified) {
                log.info("微信支付回调签名验证成功");
                return true;
            } else {
                log.warn("微信支付回调签名验证失败");
                return false;
            }
            
        } catch (Exception e) {
            log.error("微信支付回调签名验证异常", e);
            return false;
        }
    }
    
    @Override
    public boolean handleWechatPayCallback(String callbackData) {
        log.info("处理微信支付回调");
        
        try {
            // 解析回调数据
            JSONObject callbackJson = JSONUtil.parseObj(callbackData);
            
            // 获取签名相关信息
            String timestamp = callbackJson.getStr("timestamp");
            String nonce = callbackJson.getStr("nonce");
            String signature = callbackJson.getStr("signature");
            String body = callbackJson.getStr("body");
            
            // 验证签名
            if (!verifyWechatPayCallback(timestamp, nonce, body, signature)) {
                log.warn("微信支付回调签名验证失败");
                return false;
            }
            JSONObject resource = callbackJson.getJSONObject("resource");
            
            // 解密回调数据（这里简化处理）
            String ciphertext = resource.getStr("ciphertext");
            String associatedData = resource.getStr("associated_data");
            String resourceNonce = resource.getStr("nonce");
            
            // 解密得到支付结果
            String decryptedData = decryptCallbackData(ciphertext, associatedData, resourceNonce);
            JSONObject paymentResult = JSONUtil.parseObj(decryptedData);
            
            String tradeState = paymentResult.getStr("trade_state");
            String outTradeNo = paymentResult.getStr("out_trade_no");
            String transactionId = paymentResult.getStr("transaction_id");
            
            log.info("微信支付回调参数 - 订单号：{}，微信交易号：{}，交易状态：{}", 
                outTradeNo, transactionId, tradeState);
            
            // 根据交易状态处理业务逻辑
            if ("SUCCESS".equals(tradeState)) {
                // 支付成功，更新支付状态
                Payment payment = paymentMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderNo, outTradeNo)
                );
                
                if (payment != null) {
                    boolean updated = paymentService.updatePaymentStatus(
                        payment.getId(), 
                        PaymentStatus.SUCCESS, 
                        transactionId
                    );
                    
                    if (updated) {
                        log.info("微信支付成功，订单号：{}，支付状态已更新", outTradeNo);
                        return true;
                    } else {
                        log.error("微信支付成功，但更新支付状态失败，订单号：{}", outTradeNo);
                        return false;
                    }
                } else {
                    log.error("微信支付回调处理失败，找不到对应的支付记录，订单号：{}", outTradeNo);
                    return false;
                }
            } else if ("CLOSED".equals(tradeState)) {
                // 交易关闭，更新支付状态为失败
                Payment payment = paymentMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderNo, outTradeNo)
                );
                
                if (payment != null) {
                    paymentService.updatePaymentStatus(
                        payment.getId(), 
                        PaymentStatus.FAILED, 
                        transactionId
                    );
                }
                
                log.info("微信支付交易关闭，订单号：{}", outTradeNo);
                return true;
            } else {
                log.warn("未处理的微信支付交易状态：{}，订单号：{}", tradeState, outTradeNo);
                return false;
            }
            
        } catch (Exception e) {
            log.error("处理微信支付回调异常", e);
            return false;
        }
    }
    
    @Override
    public String queryWechatPayOrderStatus(String orderNo) {
        log.info("查询微信支付订单状态，订单号：{}", orderNo);
        
        try {
            String url = WECHAT_PAY_BASE_URL + QUERY_ORDER_URL + orderNo + "?mchid=" + mchId;
            
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", buildAuthorizationHeader("GET", QUERY_ORDER_URL + orderNo + "?mchid=" + mchId, ""));
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "ecommerce-payment");
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject responseBody = JSONUtil.parseObj(response.getBody());
                String tradeState = responseBody.getStr("trade_state");
                
                log.info("微信支付订单状态查询成功，订单号：{}，交易状态：{}", orderNo, tradeState);
                return tradeState;
            } else {
                log.error("微信支付订单状态查询失败，订单号：{}，状态码：{}，响应：{}", 
                    orderNo, response.getStatusCode(), response.getBody());
                throw new BusinessException("微信支付订单状态查询失败");
            }
            
        } catch (Exception e) {
            log.error("查询微信支付订单状态异常，订单号：{}", orderNo, e);
            throw new BusinessException("微信支付API调用异常：" + e.getMessage());
        }
    }
    
    @Override
    public boolean closeWechatPayOrder(String orderNo) {
        log.info("关闭微信支付订单，订单号：{}", orderNo);
        
        try {
            String url = WECHAT_PAY_BASE_URL + CLOSE_ORDER_URL + orderNo + "/close";
            
            // 构建请求参数
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("mchid", mchId);
            
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", buildAuthorizationHeader("POST", CLOSE_ORDER_URL + orderNo + "/close", JSONUtil.toJsonStr(requestBody)));
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "ecommerce-payment");
            
            HttpEntity<String> entity = new HttpEntity<>(JSONUtil.toJsonStr(requestBody), headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("微信支付订单关闭成功，订单号：{}", orderNo);
                return true;
            } else {
                log.error("微信支付订单关闭失败，订单号：{}，状态码：{}，响应：{}", 
                    orderNo, response.getStatusCode(), response.getBody());
                return false;
            }
            
        } catch (Exception e) {
            log.error("关闭微信支付订单异常，订单号：{}", orderNo, e);
            return false;
        }
    }
    
    @Override
    public String createWechatPayRefund(RefundCreateDTO refundCreateDTO) {
        log.info("创建微信支付退款，支付ID：{}，退款金额：{}", 
            refundCreateDTO.getPaymentId(), refundCreateDTO.getRefundAmount());
        
        try {
            // 根据paymentId获取原始订单信息
            Payment payment = paymentMapper.selectById(refundCreateDTO.getPaymentId());
            if (payment == null) {
                throw new BusinessException("支付记录不存在");
            }
            
            // 构建请求参数
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("out_trade_no", payment.getOrderNo()); // 原始订单号
            requestBody.put("out_refund_no", "REF" + IdUtil.getSnowflakeNextIdStr());
            requestBody.put("reason", refundCreateDTO.getRefundReason());
            
            // 金额信息
            Map<String, Object> amount = new HashMap<>();
            amount.put("refund", refundCreateDTO.getRefundAmount().multiply(new java.math.BigDecimal("100")).intValue()); // 转换为分
            amount.put("total", payment.getAmount()); // 原订单金额（已经是分为单位）
            amount.put("currency", "CNY");
            requestBody.put("amount", amount);
            
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", buildAuthorizationHeader("POST", REFUND_URL, JSONUtil.toJsonStr(requestBody)));
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "ecommerce-payment");
            
            HttpEntity<String> entity = new HttpEntity<>(JSONUtil.toJsonStr(requestBody), headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                WECHAT_PAY_BASE_URL + REFUND_URL,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject responseBody = JSONUtil.parseObj(response.getBody());
                String refundId = responseBody.getStr("refund_id");
                
                log.info("微信支付退款创建成功，支付ID：{}，微信退款单号：{}", 
                    refundCreateDTO.getPaymentId(), refundId);
                return refundId;
            } else {
                log.error("微信支付退款创建失败，支付ID：{}，状态码：{}，响应：{}", 
                    refundCreateDTO.getPaymentId(), response.getStatusCode(), response.getBody());
                throw new BusinessException("微信支付退款创建失败");
            }
            
        } catch (Exception e) {
            log.error("创建微信支付退款异常，支付ID：{}", refundCreateDTO.getPaymentId(), e);
            throw new BusinessException("微信支付API调用异常：" + e.getMessage());
        }
    }
    
    @Override
    public String queryWechatPayRefundStatus(String refundNo) {
        log.info("查询微信支付退款状态，退款单号：{}", refundNo);
        
        try {
            String url = WECHAT_PAY_BASE_URL + QUERY_REFUND_URL + refundNo;
            
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", buildAuthorizationHeader("GET", QUERY_REFUND_URL + refundNo, ""));
            headers.set("Accept", "application/json");
            headers.set("User-Agent", "ecommerce-payment");
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                JSONObject responseBody = JSONUtil.parseObj(response.getBody());
                String status = responseBody.getStr("status");
                
                log.info("微信支付退款状态查询成功，退款单号：{}，退款状态：{}", refundNo, status);
                return status;
            } else {
                log.error("微信支付退款状态查询失败，退款单号：{}，状态码：{}，响应：{}", 
                    refundNo, response.getStatusCode(), response.getBody());
                throw new BusinessException("微信支付退款状态查询失败");
            }
            
        } catch (Exception e) {
            log.error("查询微信支付退款状态异常，退款单号：{}", refundNo, e);
            throw new BusinessException("微信支付API调用异常：" + e.getMessage());
        }
    }
    
    /**
     * 构建授权头
     */
    private String buildAuthorizationHeader(String method, String url, String body) {
        try {
            long timestamp = Instant.now().getEpochSecond();
            String nonce = IdUtil.randomUUID();
            
            // 构建签名字符串
            String signStr = method + "\n" + url + "\n" + timestamp + "\n" + nonce + "\n" + body + "\n";
            
            // 生成签名（这里简化处理，实际应该使用私钥签名）
            String signature = generateSignature(signStr);
            
            return String.format("WECHATPAY2-SHA256-RSA2048 mchid=\"%s\",nonce_str=\"%s\",timestamp=\"%d\",serial_no=\"%s\",signature=\"%s\"",
                mchId, nonce, timestamp, mchSerialNo, signature);
                
        } catch (Exception e) {
            log.error("构建授权头异常", e);
            throw new BusinessException("构建授权头失败");
        }
    }
    
    /**
     * 构建APP调起支付的参数
     */
    private String buildAppPayParams(String prepayId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("appid", appId);
            params.put("partnerid", mchId);
            params.put("prepayid", prepayId);
            params.put("package", "Sign=WXPay");
            params.put("noncestr", IdUtil.randomUUID());
            params.put("timestamp", String.valueOf(Instant.now().getEpochSecond()));
            
            // 生成签名
            String signStr = buildSignString(params);
            String sign = generateSignature(signStr);
            params.put("sign", sign);
            
            return JSONUtil.toJsonStr(params);
            
        } catch (Exception e) {
            log.error("构建APP支付参数异常", e);
            throw new BusinessException("构建APP支付参数失败");
        }
    }
    
    /**
     * 构建签名字符串
     */
    private String buildSignString(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        params.entrySet().stream()
            .filter(entry -> !"sign".equals(entry.getKey()) && entry.getValue() != null)
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                if (sb.length() > 0) {
                    sb.append("&");
                }
                sb.append(entry.getKey()).append("=").append(entry.getValue());
            });
        return sb.toString();
    }
    
    /**
     * 生成签名（简化处理）
     */
    private String generateSignature(String data) {
        try {
            // 这里应该使用私钥进行RSA签名，简化处理
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            log.error("生成签名异常", e);
            throw new BusinessException("生成签名失败");
        }
    }
    
    @Override
    public boolean queryPaymentStatus(String paymentNo) {
        log.info("查询微信支付状态，支付流水号：{}", paymentNo);
        
        try {
            String tradeState = queryWechatPayOrderStatus(paymentNo);
            return "SUCCESS".equals(tradeState);
        } catch (Exception e) {
            log.error("查询微信支付状态异常，支付流水号：{}", paymentNo, e);
            return false;
        }
    }
    
    @Override
    public boolean closePayment(String paymentNo) {
        log.info("关闭微信支付订单，支付流水号：{}", paymentNo);
        
        try {
            return closeWechatPayOrder(paymentNo);
        } catch (Exception e) {
            log.error("关闭微信支付订单异常，支付流水号：{}", paymentNo, e);
            return false;
        }
    }
    
    /**
     * 验证签名（简化处理）
     */
    private boolean verifySignature(String data, String signature) {
        try {
            String expectedSignature = generateSignature(data);
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            log.error("验证签名异常", e);
            return false;
        }
    }
    
    /**
     * 解密回调数据（简化处理）
     */
    private String decryptCallbackData(String ciphertext, String associatedData, String nonce) {
        // 这里应该使用AES-256-GCM解密，简化处理
        return ciphertext;
    }
    
    @Override
    public String queryRefundStatus(String refundNo) {
        log.info("查询微信支付退款状态，退款单号：{}", refundNo);
        
        try {
            // 根据退款单号查询退款记录
            Refund refund = refundMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Refund>()
                    .eq(Refund::getRefundNo, refundNo)
            );
            
            if (refund == null) {
                throw new BusinessException("退款记录不存在");
            }
            
            // 调用微信支付退款查询接口
            return queryWechatPayRefundStatus(refund.getRefundNo());
            
        } catch (Exception e) {
            log.error("查询微信支付退款状态异常，退款单号：{}", refundNo, e);
            throw new BusinessException("查询退款状态失败：" + e.getMessage());
        }
    }
    
    @Override
    public boolean handleWechatPayRefundCallback(String callbackData) {
        log.info("处理微信支付退款回调，回调数据：{}", callbackData);
        
        try {
            // 解析回调数据
            JSONObject callbackJson = JSONUtil.parseObj(callbackData);
            
            // 获取签名相关信息
            String timestamp = callbackJson.getStr("timestamp");
            String nonce = callbackJson.getStr("nonce");
            String signature = callbackJson.getStr("signature");
            String body = callbackJson.getStr("body");
            
            // 验证签名
            if (!verifyWechatPayCallback(timestamp, nonce, body, signature)) {
                log.error("微信支付退款回调签名验证失败");
                return false;
            }
            
            // 解密数据
            JSONObject resource = callbackJson.getJSONObject("resource");
            String ciphertext = resource.getStr("ciphertext");
            String associatedData = resource.getStr("associated_data");
            String resourceNonce = resource.getStr("nonce");
            
            String decryptedData = decryptCallbackData(ciphertext, associatedData, resourceNonce);
            JSONObject refundData = JSONUtil.parseObj(decryptedData);
            
            String outRefundNo = refundData.getStr("out_refund_no"); // 退款单号
            String refundStatus = refundData.getStr("refund_status"); // 退款状态
            
            if (StrUtil.isBlank(outRefundNo)) {
                log.error("微信支付退款回调缺少退款单号");
                return false;
            }
            
            // 根据退款单号查询退款记录
            Refund refund = refundMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Refund>()
                    .eq(Refund::getRefundNo, outRefundNo)
            );
            
            if (refund == null) {
                log.error("微信支付退款回调处理失败，找不到对应的退款记录，退款单号：{}", outRefundNo);
                return false;
            }
            
            // 更新退款状态
            if ("SUCCESS".equals(refundStatus)) {
                refund.setStatus(com.ecommerce.payment.enums.RefundStatus.SUCCESS.getCode());
                refund.setRefundTime(LocalDateTime.now());
                refund.setUpdatedTime(LocalDateTime.now());
                
                int updated = refundMapper.updateById(refund);
                if (updated > 0) {
                    log.info("微信支付退款成功，退款单号：{}", outRefundNo);
                    return true;
                } else {
                    log.error("微信支付退款成功，但更新退款状态失败，退款单号：{}", outRefundNo);
                    return false;
                }
            } else {
                log.warn("未处理的微信支付退款状态：{}，退款单号：{}", refundStatus, outRefundNo);
                return false;
            }
            
        } catch (Exception e) {
            log.error("处理微信支付退款回调异常", e);
            return false;
        }
    }
}