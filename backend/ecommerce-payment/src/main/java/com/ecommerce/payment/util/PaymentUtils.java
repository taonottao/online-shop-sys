package com.ecommerce.payment.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 支付工具类
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Slf4j
public class PaymentUtils {
    
    /**
     * 生成支付订单号
     * 
     * @param prefix 前缀
     * @return 支付订单号
     */
    public static String generatePaymentNo(String prefix) {
        String timestamp = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        String randomStr = IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
        return StrUtil.isBlank(prefix) ? 
            "PAY" + timestamp + randomStr : 
            prefix + timestamp + randomStr;
    }
    
    /**
     * 生成退款订单号
     * 
     * @param prefix 前缀
     * @return 退款订单号
     */
    public static String generateRefundNo(String prefix) {
        String timestamp = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        String randomStr = IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
        return StrUtil.isBlank(prefix) ? 
            "REF" + timestamp + randomStr : 
            prefix + timestamp + randomStr;
    }
    
    /**
     * 生成商户订单号
     * 
     * @return 商户订单号
     */
    public static String generateOutTradeNo() {
        return "TRD" + System.currentTimeMillis() + RandomUtil.randomInt(1000, 9999);
    }
    
    /**
     * 将金额从元转换为分
     * 
     * @param amount 金额（元）
     * @return 金额（分）
     */
    public static Long yuanToFen(BigDecimal amount) {
        if (amount == null) {
            return 0L;
        }
        return amount.multiply(new BigDecimal("100")).longValue();
    }
    
    /**
     * 将金额从分转换为元
     * 
     * @param amount 金额（分）
     * @return 金额（元）
     */
    public static BigDecimal fenToYuan(Long amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(amount).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    /**
     * 验证金额格式
     * 
     * @param amount 金额
     * @return 是否有效
     */
    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 && 
               amount.scale() <= 2;
    }
    
    /**
     * 格式化金额显示
     * 
     * @param amount 金额
     * @return 格式化后的金额字符串
     */
    public static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return amount.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
    }
    
    /**
     * 生成签名
     * 
     * @param params 参数Map
     * @param key 签名密钥
     * @param signType 签名类型（MD5、HMAC-SHA256等）
     * @return 签名字符串
     */
    public static String generateSign(Map<String, String> params, String key, String signType) {
        // 过滤空值和签名参数
        Map<String, String> filteredParams = new TreeMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (StrUtil.isNotBlank(entry.getValue()) && 
                !"sign".equals(entry.getKey()) && 
                !"sign_type".equals(entry.getKey())) {
                filteredParams.put(entry.getKey(), entry.getValue());
            }
        }
        
        // 构建签名字符串
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : filteredParams.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        
        String signStr = sb.toString();
        if (signStr.endsWith("&")) {
            signStr = signStr.substring(0, signStr.length() - 1);
        }
        
        // 添加密钥
        signStr += "&key=" + key;
        
        // 根据签名类型生成签名
        switch (signType.toUpperCase()) {
            case "MD5":
                return DigestUtil.md5Hex(signStr).toUpperCase();
            case "HMAC-SHA256":
                return hmacSha256(signStr, key).toUpperCase();
            default:
                throw new IllegalArgumentException("不支持的签名类型: " + signType);
        }
    }
    
    /**
     * HMAC-SHA256签名
     * 
     * @param data 待签名数据
     * @param key 密钥
     * @return 签名结果
     */
    public static String hmacSha256(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("HMAC-SHA256签名失败", e);
        }
    }
    
    /**
     * 字节数组转十六进制字符串
     * 
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
    
    /**
     * 验证签名
     * 
     * @param params 参数Map
     * @param key 签名密钥
     * @param signType 签名类型
     * @param expectedSign 期望的签名
     * @return 验证结果
     */
    public static boolean verifySign(Map<String, String> params, String key, String signType, String expectedSign) {
        if (StrUtil.isBlank(expectedSign)) {
            return false;
        }
        
        String actualSign = generateSign(params, key, signType);
        return expectedSign.equalsIgnoreCase(actualSign);
    }
    
    /**
     * 生成随机字符串
     * 
     * @param length 长度
     * @return 随机字符串
     */
    public static String generateNonceStr(int length) {
        return IdUtil.fastSimpleUUID().substring(0, Math.min(length, 32));
    }
    
    /**
     * 获取当前时间戳（秒）
     * 
     * @return 时间戳
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis() / 1000;
    }
    
    /**
     * 格式化时间为支付接口要求的格式
     * 
     * @param dateTime 时间
     * @return 格式化后的时间字符串
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    /**
     * 解析时间字符串
     * 
     * @param dateTimeStr 时间字符串
     * @return LocalDateTime
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        if (StrUtil.isBlank(dateTimeStr)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            log.warn("时间解析失败: {}", dateTimeStr, e);
            return null;
        }
    }
    
    /**
     * 构建回调URL
     * 
     * @param baseUrl 基础URL
     * @param path 路径
     * @return 完整的回调URL
     */
    public static String buildCallbackUrl(String baseUrl, String path) {
        if (StrUtil.isBlank(baseUrl)) {
            return path;
        }
        
        String url = baseUrl;
        if (!url.endsWith("/")) {
            url += "/";
        }
        
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        
        return url + path;
    }
    
    /**
     * 将对象转换为Map
     * 
     * @param obj 对象
     * @return Map
     */
    public static Map<String, String> objectToMap(Object obj) {
        if (obj == null) {
            return new HashMap<>();
        }
        
        String jsonStr = JSONUtil.toJsonStr(obj);
        Map<String, Object> map = JSONUtil.toBean(jsonStr, Map.class);
        
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() != null) {
                result.put(entry.getKey(), entry.getValue().toString());
            }
        }
        
        return result;
    }
    
    /**
     * 检查支付是否超时
     * 
     * @param createTime 创建时间
     * @param timeoutMinutes 超时时间（分钟）
     * @return 是否超时
     */
    public static boolean isPaymentTimeout(LocalDateTime createTime, int timeoutMinutes) {
        if (createTime == null) {
            return false;
        }
        
        LocalDateTime expireTime = createTime.plusMinutes(timeoutMinutes);
        return LocalDateTime.now().isAfter(expireTime);
    }
    
    /**
     * 脱敏处理支付信息
     * 
     * @param info 原始信息
     * @return 脱敏后的信息
     */
    public static String maskPaymentInfo(String info) {
        if (StrUtil.isBlank(info)) {
            return info;
        }
        
        if (info.length() <= 8) {
            return info.substring(0, 2) + "****" + info.substring(info.length() - 2);
        }
        
        return info.substring(0, 4) + "****" + info.substring(info.length() - 4);
    }
}