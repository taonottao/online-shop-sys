package com.ecommerce.payment.config;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * 支付配置类
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "payment")
@Data
public class PaymentConfig {
    
    /**
     * 支付宝配置
     */
    private Alipay alipay = new Alipay();
    
    /**
     * 微信支付配置
     */
    private Wechat wechat = new Wechat();
    
    /**
     * 支付宝配置类
     */
    @Data
    public static class Alipay {
        /**
         * 应用ID
         */
        private String appId;
        
        /**
         * 应用私钥
         */
        private String privateKey;
        
        /**
         * 支付宝公钥
         */
        private String publicKey;
        
        /**
         * 支付宝网关地址
         */
        private String gatewayUrl = "https://openapi.alipay.com/gateway.do";
        
        /**
         * 字符编码
         */
        private String charset = "UTF-8";
        
        /**
         * 签名类型
         */
        private String signType = "RSA2";
        
        /**
         * 数据格式
         */
        private String format = "json";
        
        /**
         * 支付成功后的跳转地址
         */
        private String returnUrl;
        
        /**
         * 支付结果异步通知地址
         */
        private String notifyUrl;
        
        /**
         * 退款异步通知地址
         */
        private String refundNotifyUrl;
        
        /**
         * 连接超时时间（毫秒）
         */
        private Integer connectTimeout = 15000;
        
        /**
         * 读取超时时间（毫秒）
         */
        private Integer readTimeout = 15000;
    }
    
    /**
     * 微信支付配置类
     */
    @Data
    public static class Wechat {
        /**
         * 应用ID
         */
        private String appId;
        
        /**
         * 商户号
         */
        private String mchId;
        
        /**
         * 商户私钥路径
         */
        private String privateKeyPath;
        
        /**
         * 商户证书序列号
         */
        private String merchantSerialNumber;
        
        /**
         * APIv3密钥
         */
        private String apiV3Key;
        
        /**
         * 支付结果异步通知地址
         */
        private String notifyUrl;
        
        /**
         * 退款结果异步通知地址
         */
        private String refundNotifyUrl;
        
        /**
         * 微信支付API域名
         */
        private String domain = "https://api.mch.weixin.qq.com";
        
        /**
         * 连接超时时间（毫秒）
         */
        private Integer connectTimeout = 8000;
        
        /**
         * 读取超时时间（毫秒）
         */
        private Integer readTimeout = 10000;
    }
    
    /**
     * 创建支付宝客户端
     * 
     * @return AlipayClient
     */
    @Bean
    public AlipayClient alipayClient() {
        if (!StringUtils.hasText(alipay.getAppId()) || 
            !StringUtils.hasText(alipay.getPrivateKey()) || 
            !StringUtils.hasText(alipay.getPublicKey())) {
            log.warn("支付宝配置不完整，将创建空的AlipayClient");
            return null;
        }
        
        try {
            AlipayClient client = new DefaultAlipayClient(
                alipay.getGatewayUrl(),
                alipay.getAppId(),
                alipay.getPrivateKey(),
                alipay.getFormat(),
                alipay.getCharset(),
                alipay.getPublicKey(),
                alipay.getSignType()
            );
            
            log.info("支付宝客户端初始化成功，AppId: {}", alipay.getAppId());
            return client;
        } catch (Exception e) {
            log.error("支付宝客户端初始化失败", e);
            return null;
        }
    }
    
    /**
     * 验证支付宝配置
     * 
     * @return 是否配置完整
     */
    public boolean isAlipayConfigured() {
        return StringUtils.hasText(alipay.getAppId()) && 
               StringUtils.hasText(alipay.getPrivateKey()) && 
               StringUtils.hasText(alipay.getPublicKey()) &&
               StringUtils.hasText(alipay.getNotifyUrl());
    }
    
    /**
     * 验证微信支付配置
     * 
     * @return 是否配置完整
     */
    public boolean isWechatConfigured() {
        return StringUtils.hasText(wechat.getAppId()) && 
               StringUtils.hasText(wechat.getMchId()) && 
               StringUtils.hasText(wechat.getPrivateKeyPath()) &&
               StringUtils.hasText(wechat.getMerchantSerialNumber()) &&
               StringUtils.hasText(wechat.getApiV3Key()) &&
               StringUtils.hasText(wechat.getNotifyUrl());
    }
    
    /**
     * 获取支付方式是否可用
     * 
     * @param paymentMethod 支付方式
     * @return 是否可用
     */
    public boolean isPaymentMethodAvailable(String paymentMethod) {
        switch (paymentMethod.toUpperCase()) {
            case "ALIPAY":
                return isAlipayConfigured();
            case "WECHAT":
                return isWechatConfigured();
            default:
                return false;
        }
    }
    
    /**
     * 获取支付超时时间（分钟）
     * 
     * @return 超时时间
     */
    public int getPaymentTimeoutMinutes() {
        return 30; // 默认30分钟
    }
    
    /**
     * 获取退款超时时间（分钟）
     * 
     * @return 超时时间
     */
    public int getRefundTimeoutMinutes() {
        return 1440; // 默认24小时
    }
    
    /**
     * 获取支付重试次数
     * 
     * @return 重试次数
     */
    public int getPaymentRetryCount() {
        return 3; // 默认重试3次
    }
    
    /**
     * 获取退款重试次数
     * 
     * @return 重试次数
     */
    public int getRefundRetryCount() {
        return 5; // 默认重试5次
    }
}