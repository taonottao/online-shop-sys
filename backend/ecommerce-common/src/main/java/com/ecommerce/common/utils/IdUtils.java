package com.ecommerce.common.utils;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * ID生成工具类
 * 提供各种类型的ID生成方法，包括UUID、雪花算法、自定义业务ID等
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class IdUtils {

    /**
     * 雪花算法实例（单例）
     */
    private static final cn.hutool.core.lang.Snowflake SNOWFLAKE = IdUtil.getSnowflake(1, 1);

    /**
     * 日期时间格式化器（用于生成带时间戳的ID）
     */
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmss");

    /**
     * 私有构造函数，防止实例化
     */
    private IdUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // ==================== UUID相关 ====================

    /**
     * 生成标准UUID（带连字符）
     * 
     * @return UUID字符串
     */
    public static String uuid() {
        return IdUtil.randomUUID();
    }

    /**
     * 生成简化UUID（不带连字符）
     * 
     * @return 简化UUID字符串
     */
    public static String simpleUuid() {
        return IdUtil.simpleUUID();
    }

    /**
     * 生成快速UUID（性能更好）
     * 
     * @return 快速UUID字符串
     */
    public static String fastUuid() {
        return IdUtil.fastUUID();
    }

    /**
     * 生成简化的快速UUID（不带连字符，性能更好）
     * 
     * @return 简化快速UUID字符串
     */
    public static String fastSimpleUuid() {
        return IdUtil.fastSimpleUUID();
    }

    // ==================== 雪花算法ID ====================

    /**
     * 生成雪花算法ID
     * 
     * @return 雪花算法ID
     */
    public static long snowflakeId() {
        return SNOWFLAKE.nextId();
    }

    /**
     * 生成雪花算法ID字符串
     * 
     * @return 雪花算法ID字符串
     */
    public static String snowflakeIdStr() {
        return String.valueOf(snowflakeId());
    }

    /**
     * 创建新的雪花算法实例
     * 
     * @param workerId     工作机器ID（0-31）
     * @param datacenterId 数据中心ID（0-31）
     * @return 雪花算法实例
     */
    public static cn.hutool.core.lang.Snowflake createSnowflake(long workerId, long datacenterId) {
        return IdUtil.getSnowflake(workerId, datacenterId);
    }

    // ==================== 随机数字ID ====================

    /**
     * 生成指定长度的随机数字ID
     * 
     * @param length 长度
     * @return 随机数字ID
     */
    public static String randomNumericId(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        return RandomUtil.randomNumbers(length);
    }

    /**
     * 生成指定长度的随机字符串ID（包含字母和数字）
     * 
     * @param length 长度
     * @return 随机字符串ID
     */
    public static String randomStringId(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        return RandomUtil.randomString(length);
    }

    /**
     * 生成指定长度的随机字母ID（只包含字母）
     * 
     * @param length 长度
     * @return 随机字母ID
     */
    public static String randomLettersId(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        return RandomUtil.randomStringUpper(length);
    }

    /**
     * 生成指定长度的随机小写字母ID
     * 
     * @param length 长度
     * @return 随机小写字母ID
     */
    public static String randomLowerLettersId(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        return RandomUtil.randomString("abcdefghijklmnopqrstuvwxyz", length);
    }

    /**
     * 生成指定长度的随机大写字母ID
     * 
     * @param length 长度
     * @return 随机大写字母ID
     */
    public static String randomUpperLettersId(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        return RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ", length);
    }

    // ==================== 业务ID生成 ====================

    /**
     * 生成用户ID（U + 时间戳 + 4位随机数）
     * 
     * @return 用户ID
     */
    public static String generateUserId() {
        return "U" + System.currentTimeMillis() + randomNumericId(4);
    }

    /**
     * 生成商品ID（P + 日期 + 6位随机数）
     * 
     * @return 商品ID
     */
    public static String generateProductId() {
        String date = LocalDateTime.now().format(DATE_FORMATTER);
        return "P" + date + randomNumericId(6);
    }

    /**
     * 生成订单ID（O + 日期时间 + 4位随机数）
     * 
     * @return 订单ID
     */
    public static String generateOrderId() {
        String dateTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        return "O" + dateTime + randomNumericId(4);
    }

    /**
     * 生成支付ID（PAY + 日期时间 + 6位随机数）
     * 
     * @return 支付ID
     */
    public static String generatePaymentId() {
        String dateTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        return "PAY" + dateTime + randomNumericId(6);
    }

    /**
     * 生成退款ID（REF + 日期时间 + 6位随机数）
     * 
     * @return 退款ID
     */
    public static String generateRefundId() {
        String dateTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        return "REF" + dateTime + randomNumericId(6);
    }

    /**
     * 生成优惠券ID（CPN + 日期 + 8位随机数）
     * 
     * @return 优惠券ID
     */
    public static String generateCouponId() {
        String date = LocalDateTime.now().format(DATE_FORMATTER);
        return "CPN" + date + randomNumericId(8);
    }

    /**
     * 生成优惠券码（8位大写字母和数字组合）
     * 
     * @return 优惠券码
     */
    public static String generateCouponCode() {
        return RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 8);
    }

    /**
     * 生成邀请码（6位大写字母和数字组合，排除易混淆字符）
     * 
     * @return 邀请码
     */
    public static String generateInviteCode() {
        // 排除易混淆的字符：0、O、1、I、L
        return RandomUtil.randomString("ABCDEFGHJKMNPQRSTUVWXYZ23456789", 6);
    }

    /**
     * 生成验证码（纯数字）
     * 
     * @param length 长度
     * @return 验证码
     */
    public static String generateVerifyCode(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        return randomNumericId(length);
    }

    /**
     * 生成6位数字验证码
     * 
     * @return 6位数字验证码
     */
    public static String generateSmsCode() {
        return generateVerifyCode(6);
    }

    /**
     * 生成4位数字验证码
     * 
     * @return 4位数字验证码
     */
    public static String generateEmailCode() {
        return generateVerifyCode(4);
    }

    // ==================== 自定义业务ID ====================

    /**
     * 生成自定义前缀的业务ID
     * 
     * @param prefix       前缀
     * @param randomLength 随机数长度
     * @return 业务ID
     */
    public static String generateBusinessId(String prefix, int randomLength) {
        if (StrUtil.isBlank(prefix)) {
            throw new IllegalArgumentException("Prefix cannot be blank");
        }
        if (randomLength <= 0) {
            throw new IllegalArgumentException("Random length must be positive");
        }
        return prefix + randomNumericId(randomLength);
    }

    /**
     * 生成带时间戳的自定义业务ID
     * 
     * @param prefix       前缀
     * @param randomLength 随机数长度
     * @return 业务ID
     */
    public static String generateBusinessIdWithTimestamp(String prefix, int randomLength) {
        if (StrUtil.isBlank(prefix)) {
            throw new IllegalArgumentException("Prefix cannot be blank");
        }
        if (randomLength <= 0) {
            throw new IllegalArgumentException("Random length must be positive");
        }
        return prefix + System.currentTimeMillis() + randomNumericId(randomLength);
    }

    /**
     * 生成带日期的自定义业务ID
     * 
     * @param prefix       前缀
     * @param randomLength 随机数长度
     * @return 业务ID
     */
    public static String generateBusinessIdWithDate(String prefix, int randomLength) {
        if (StrUtil.isBlank(prefix)) {
            throw new IllegalArgumentException("Prefix cannot be blank");
        }
        if (randomLength <= 0) {
            throw new IllegalArgumentException("Random length must be positive");
        }
        String date = LocalDateTime.now().format(DATE_FORMATTER);
        return prefix + date + randomNumericId(randomLength);
    }

    /**
     * 生成带日期时间的自定义业务ID
     * 
     * @param prefix       前缀
     * @param randomLength 随机数长度
     * @return 业务ID
     */
    public static String generateBusinessIdWithDateTime(String prefix, int randomLength) {
        if (StrUtil.isBlank(prefix)) {
            throw new IllegalArgumentException("Prefix cannot be blank");
        }
        if (randomLength <= 0) {
            throw new IllegalArgumentException("Random length must be positive");
        }
        String dateTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        return prefix + dateTime + randomNumericId(randomLength);
    }

    // ==================== 序列号生成 ====================

    /**
     * 生成序列号（基于当前时间和随机数）
     * 
     * @param prefix 前缀
     * @return 序列号
     */
    public static String generateSerialNumber(String prefix) {
        if (StrUtil.isBlank(prefix)) {
            prefix = "SN";
        }
        String dateTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        return prefix + dateTime + randomNumericId(6);
    }

    /**
     * 生成批次号
     * 
     * @return 批次号
     */
    public static String generateBatchNumber() {
        return generateSerialNumber("BATCH");
    }

    /**
     * 生成流水号
     * 
     * @return 流水号
     */
    public static String generateTransactionNumber() {
        return generateSerialNumber("TXN");
    }

    // ==================== 工具方法 ====================

    /**
     * 检查ID是否有效（非空且符合基本格式）
     * 
     * @param id ID字符串
     * @return 是否有效
     */
    public static boolean isValidId(String id) {
        return StrUtil.isNotBlank(id) && id.trim().length() > 0;
    }

    /**
     * 检查是否为UUID格式
     * 
     * @param id ID字符串
     * @return 是否为UUID格式
     */
    public static boolean isUuid(String id) {
        if (StrUtil.isBlank(id)) {
            return false;
        }
        // UUID格式：8-4-4-4-12
        return id.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    }

    /**
     * 检查是否为简化UUID格式（32位十六进制字符）
     * 
     * @param id ID字符串
     * @return 是否为简化UUID格式
     */
    public static boolean isSimpleUuid(String id) {
        if (StrUtil.isBlank(id)) {
            return false;
        }
        return id.matches("^[0-9a-fA-F]{32}$");
    }

    /**
     * 检查是否为雪花算法ID格式（19位数字）
     * 
     * @param id ID字符串
     * @return 是否为雪花算法ID格式
     */
    public static boolean isSnowflakeId(String id) {
        if (StrUtil.isBlank(id)) {
            return false;
        }
        return id.matches("^\\d{19}$");
    }

    /**
     * 检查是否为数字ID
     * 
     * @param id ID字符串
     * @return 是否为数字ID
     */
    public static boolean isNumericId(String id) {
        if (StrUtil.isBlank(id)) {
            return false;
        }
        return id.matches("^\\d+$");
    }

    /**
     * 从雪花算法ID中提取时间戳
     * 
     * @param snowflakeId 雪花算法ID
     * @return 时间戳（毫秒）
     */
    public static long extractTimestampFromSnowflake(long snowflakeId) {
        // 雪花算法时间戳偏移量（2010-11-04 09:42:54）
        long twepoch = 1288834974657L;
        return ((snowflakeId >> 22) + twepoch);
    }

    /**
     * 从雪花算法ID字符串中提取时间戳
     * 
     * @param snowflakeIdStr 雪花算法ID字符串
     * @return 时间戳（毫秒），解析失败返回-1
     */
    public static long extractTimestampFromSnowflake(String snowflakeIdStr) {
        if (!isSnowflakeId(snowflakeIdStr)) {
            return -1L;
        }
        try {
            long snowflakeId = Long.parseLong(snowflakeIdStr);
            return extractTimestampFromSnowflake(snowflakeId);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    /**
     * 生成指定范围内的随机数字ID
     * 
     * @param min 最小值（包含）
     * @param max 最大值（不包含）
     * @return 随机数字ID
     */
    public static long randomLongId(long min, long max) {
        if (min >= max) {
            throw new IllegalArgumentException("Min must be less than max");
        }
        return ThreadLocalRandom.current().nextLong(min, max);
    }

    /**
     * 生成指定范围内的随机整数ID
     * 
     * @param min 最小值（包含）
     * @param max 最大值（不包含）
     * @return 随机整数ID
     */
    public static int randomIntId(int min, int max) {
        if (min >= max) {
            throw new IllegalArgumentException("Min must be less than max");
        }
        return ThreadLocalRandom.current().nextInt(min, max);
    }

    /**
     * 格式化ID（添加分隔符）
     * 
     * @param id        原始ID
     * @param separator 分隔符
     * @param groupSize 分组大小
     * @return 格式化后的ID
     */
    public static String formatId(String id, String separator, int groupSize) {
        if (StrUtil.isBlank(id) || StrUtil.isBlank(separator) || groupSize <= 0) {
            return id;
        }
        
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < id.length(); i++) {
            if (i > 0 && i % groupSize == 0) {
                formatted.append(separator);
            }
            formatted.append(id.charAt(i));
        }
        return formatted.toString();
    }

    /**
     * 移除ID中的分隔符
     * 
     * @param formattedId 格式化的ID
     * @param separator   分隔符
     * @return 原始ID
     */
    public static String unformatId(String formattedId, String separator) {
        if (StrUtil.isBlank(formattedId) || StrUtil.isBlank(separator)) {
            return formattedId;
        }
        return formattedId.replace(separator, "");
    }

    /**
     * 生成带校验位的ID
     * 
     * @param id ID字符串
     * @return 带校验位的ID
     */
    public static String generateIdWithChecksum(String id) {
        if (StrUtil.isBlank(id)) {
            return id;
        }
        
        // 简单的校验位算法：所有字符ASCII值之和的模10
        int sum = 0;
        for (char c : id.toCharArray()) {
            sum += (int) c;
        }
        int checksum = sum % 10;
        return id + checksum;
    }

    /**
     * 验证带校验位的ID
     * 
     * @param idWithChecksum 带校验位的ID
     * @return 是否验证通过
     */
    public static boolean validateIdWithChecksum(String idWithChecksum) {
        if (StrUtil.isBlank(idWithChecksum) || idWithChecksum.length() < 2) {
            return false;
        }
        
        String id = idWithChecksum.substring(0, idWithChecksum.length() - 1);
        String expectedIdWithChecksum = generateIdWithChecksum(id);
        return idWithChecksum.equals(expectedIdWithChecksum);
    }
}