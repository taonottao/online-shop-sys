package com.ecommerce.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ID生成器工具类
 * 用于生成各种业务ID，如订单号、商品编码等
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Component
public class IdGenerator {

    /**
     * 订单号计数器
     */
    private static final AtomicLong ORDER_COUNTER = new AtomicLong(0);

    /**
     * 商品编码计数器
     */
    private static final AtomicLong PRODUCT_COUNTER = new AtomicLong(0);

    /**
     * 用户编码计数器
     */
    private static final AtomicLong USER_COUNTER = new AtomicLong(0);

    /**
     * 日期时间格式化器
     */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成订单号
     * 格式：ORD + yyyyMMddHHmmss + 4位随机数 + 3位递增序号
     * 例如：ORD20240830160500123456001
     * 
     * @return 订单号
     */
    public String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String randomNum = RandomUtil.randomNumbers(4);
        long counter = ORDER_COUNTER.incrementAndGet() % 1000;
        String sequence = String.format("%03d", counter);
        return "ORD" + timestamp + randomNum + sequence;
    }

    /**
     * 生成商品编码
     * 格式：PRD + yyyyMMdd + 4位随机数 + 4位递增序号
     * 例如：PRD20240830123456001
     * 
     * @return 商品编码
     */
    public String generateProductCode() {
        String date = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String randomNum = RandomUtil.randomNumbers(4);
        long counter = PRODUCT_COUNTER.incrementAndGet() % 10000;
        String sequence = String.format("%04d", counter);
        return "PRD" + date + randomNum + sequence;
    }

    /**
     * 生成用户编码
     * 格式：USR + yyyyMMdd + 4位随机数 + 4位递增序号
     * 例如：USR20240830123456001
     * 
     * @return 用户编码
     */
    public String generateUserCode() {
        String date = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String randomNum = RandomUtil.randomNumbers(4);
        long counter = USER_COUNTER.incrementAndGet() % 10000;
        String sequence = String.format("%04d", counter);
        return "USR" + date + randomNum + sequence;
    }

    /**
     * 生成支付单号
     * 格式：PAY + yyyyMMddHHmmss + 4位随机数 + 3位递增序号
     * 例如：PAY20240830160500123456001
     * 
     * @return 支付单号
     */
    public String generatePaymentNo() {
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String randomNum = RandomUtil.randomNumbers(4);
        long counter = ORDER_COUNTER.incrementAndGet() % 1000;
        String sequence = String.format("%03d", counter);
        return "PAY" + timestamp + randomNum + sequence;
    }

    /**
     * 生成退款单号
     * 格式：REF + yyyyMMddHHmmss + 4位随机数 + 3位递增序号
     * 例如：REF20240830160500123456001
     * 
     * @return 退款单号
     */
    public String generateRefundNo() {
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String randomNum = RandomUtil.randomNumbers(4);
        long counter = ORDER_COUNTER.incrementAndGet() % 1000;
        String sequence = String.format("%03d", counter);
        return "REF" + timestamp + randomNum + sequence;
    }

    /**
     * 生成通用业务编号
     * 
     * @param prefix 前缀
     * @return 业务编号
     */
    public String generateBusinessNo(String prefix) {
        String timestamp = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String randomNum = RandomUtil.randomNumbers(6);
        return prefix + timestamp + randomNum;
    }

    /**
     * 生成雪花ID（简化版）
     * 基于时间戳和随机数生成唯一ID
     * 
     * @return 唯一ID
     */
    public long generateSnowflakeId() {
        long timestamp = System.currentTimeMillis();
        long random = RandomUtil.randomLong(1000, 9999);
        return timestamp * 10000 + random;
    }
}