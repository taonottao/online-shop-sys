package com.ecommerce.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Random;

/**
 * 序列号生成工具类
 * 提供各种业务序列号生成功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class SerialNumberUtils {

    private static final Logger log = LoggerFactory.getLogger(SerialNumberUtils.class);

    /**
     * 序列号计数器
     */
    private static final Map<String, AtomicLong> COUNTERS = new ConcurrentHashMap<>();

    /**
     * 默认机器ID（可以从配置文件读取）
     */
    private static final String DEFAULT_MACHINE_ID = "01";

    /**
     * 随机数生成器
     */
    private static final Random RANDOM = new Random();

    // ==================== 基础序列号生成 ====================

    /**
     * 生成基于时间戳的序列号
     * 
     * @param prefix 前缀
     * @return 序列号
     */
    public static String generateTimestampSerial(String prefix) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        return StrUtil.isBlank(prefix) ? timestamp : prefix + timestamp;
    }

    /**
     * 生成基于日期时间的序列号
     * 
     * @param prefix  前缀
     * @param pattern 日期时间格式
     * @return 序列号
     */
    public static String generateDateTimeSerial(String prefix, String pattern) {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
        return StrUtil.isBlank(prefix) ? dateTime : prefix + dateTime;
    }

    /**
     * 生成带计数器的序列号
     * 
     * @param prefix      前缀
     * @param counterKey  计数器键
     * @param counterLen  计数器长度
     * @return 序列号
     */
    public static String generateCounterSerial(String prefix, String counterKey, int counterLen) {
        AtomicLong counter = COUNTERS.computeIfAbsent(counterKey, k -> new AtomicLong(0));
        long count = counter.incrementAndGet();
        
        // 如果计数器超过最大值，重置为1
        long maxValue = (long) Math.pow(10, counterLen) - 1;
        if (count > maxValue) {
            counter.set(1);
            count = 1;
        }
        
        String counterStr = String.format("%0" + counterLen + "d", count);
        return StrUtil.isBlank(prefix) ? counterStr : prefix + counterStr;
    }

    /**
     * 生成UUID序列号
     * 
     * @param prefix     前缀
     * @param removeHyphen 是否移除连字符
     * @return 序列号
     */
    public static String generateUuidSerial(String prefix, boolean removeHyphen) {
        String uuid = IdUtil.randomUUID();
        if (removeHyphen) {
            uuid = uuid.replace("-", "");
        }
        return StrUtil.isBlank(prefix) ? uuid : prefix + uuid;
    }

    /**
     * 生成雪花ID序列号
     * 
     * @param prefix 前缀
     * @return 序列号
     */
    public static String generateSnowflakeSerial(String prefix) {
        long snowflakeId = IdUtil.getSnowflake().nextId();
        return StrUtil.isBlank(prefix) ? String.valueOf(snowflakeId) : prefix + snowflakeId;
    }

    /**
     * 生成随机字符串序列号
     * 
     * @param prefix 前缀
     * @param length 随机字符串长度
     * @param onlyNumber 是否只包含数字
     * @return 序列号
     */
    public static String generateRandomSerial(String prefix, int length, boolean onlyNumber) {
        String randomStr;
        if (onlyNumber) {
            randomStr = RandomUtil.randomNumbers(length);
        } else {
            randomStr = RandomUtil.randomString(length);
        }
        return StrUtil.isBlank(prefix) ? randomStr : prefix + randomStr;
    }

    // ==================== 业务序列号生成 ====================

    /**
     * 生成订单号
     * 格式：ORD + yyyyMMddHHmmss + 4位随机数
     * 
     * @return 订单号
     */
    public static String generateOrderNumber() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = RandomUtil.randomNumbers(4);
        return "ORD" + dateTime + random;
    }

    /**
     * 生成订单号（带用户ID）
     * 格式：ORD + yyyyMMddHHmmss + 用户ID后4位 + 2位随机数
     * 
     * @param userId 用户ID
     * @return 订单号
     */
    public static String generateOrderNumber(Long userId) {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String userIdSuffix = String.format("%04d", userId % 10000);
        String random = RandomUtil.randomNumbers(2);
        return "ORD" + dateTime + userIdSuffix + random;
    }

    /**
     * 生成支付单号
     * 格式：PAY + yyyyMMddHHmmss + 6位随机数
     * 
     * @return 支付单号
     */
    public static String generatePaymentNumber() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = RandomUtil.randomNumbers(6);
        return "PAY" + dateTime + random;
    }

    /**
     * 生成退款单号
     * 格式：REF + yyyyMMddHHmmss + 6位随机数
     * 
     * @return 退款单号
     */
    public static String generateRefundNumber() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = RandomUtil.randomNumbers(6);
        return "REF" + dateTime + random;
    }

    /**
     * 生成商品编码
     * 格式：PRD + 分类ID(3位) + yyyyMMdd + 4位计数器
     * 
     * @param categoryId 分类ID
     * @return 商品编码
     */
    public static String generateProductCode(Long categoryId) {
        String categoryCode = String.format("%03d", categoryId % 1000);
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String counterKey = "product_" + date;
        String counter = generateCounterSerial("", counterKey, 4);
        return "PRD" + categoryCode + date + counter;
    }

    /**
     * 生成SKU编码
     * 格式：SKU + 商品ID(6位) + 规格编码(4位)
     * 
     * @param productId 商品ID
     * @param specCode  规格编码
     * @return SKU编码
     */
    public static String generateSkuCode(Long productId, String specCode) {
        String productCode = String.format("%06d", productId % 1000000);
        String spec = StrUtil.isBlank(specCode) ? "0000" : 
                     String.format("%04d", Math.abs(specCode.hashCode()) % 10000);
        return "SKU" + productCode + spec;
    }

    /**
     * 生成用户编号
     * 格式：USR + yyyyMMdd + 6位计数器
     * 
     * @return 用户编号
     */
    public static String generateUserNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String counterKey = "user_" + date;
        String counter = generateCounterSerial("", counterKey, 6);
        return "USR" + date + counter;
    }

    /**
     * 生成优惠券编码
     * 格式：CPN + yyyyMMdd + 8位随机字符串
     * 
     * @return 优惠券编码
     */
    public static String generateCouponCode() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 8);
        return "CPN" + date + random;
    }

    /**
     * 生成邀请码
     * 格式：6位大写字母和数字组合
     * 
     * @return 邀请码
     */
    public static String generateInviteCode() {
        return RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 6);
    }

    /**
     * 生成推广码
     * 格式：PROMO + 8位大写字母和数字组合
     * 
     * @return 推广码
     */
    public static String generatePromoCode() {
        String random = RandomUtil.randomString("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 8);
        return "PROMO" + random;
    }

    /**
     * 生成物流单号
     * 格式：LGS + yyyyMMddHHmmss + 6位随机数
     * 
     * @return 物流单号
     */
    public static String generateLogisticsNumber() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = RandomUtil.randomNumbers(6);
        return "LGS" + dateTime + random;
    }

    /**
     * 生成售后单号
     * 格式：AFS + yyyyMMddHHmmss + 4位随机数
     * 
     * @return 售后单号
     */
    public static String generateAfterSalesNumber() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = RandomUtil.randomNumbers(4);
        return "AFS" + dateTime + random;
    }

    /**
     * 生成评价编号
     * 格式：REV + yyyyMMdd + 8位计数器
     * 
     * @return 评价编号
     */
    public static String generateReviewNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String counterKey = "review_" + date;
        String counter = generateCounterSerial("", counterKey, 8);
        return "REV" + date + counter;
    }

    /**
     * 生成活动编号
     * 格式：ACT + yyyyMMdd + 活动类型(2位) + 4位计数器
     * 
     * @param activityType 活动类型
     * @return 活动编号
     */
    public static String generateActivityNumber(String activityType) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String typeCode = StrUtil.isBlank(activityType) ? "00" : 
                         String.format("%02d", Math.abs(activityType.hashCode()) % 100);
        String counterKey = "activity_" + date;
        String counter = generateCounterSerial("", counterKey, 4);
        return "ACT" + date + typeCode + counter;
    }

    /**
     * 生成供应商编号
     * 格式：SUP + yyyyMMdd + 6位计数器
     * 
     * @return 供应商编号
     */
    public static String generateSupplierNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String counterKey = "supplier_" + date;
        String counter = generateCounterSerial("", counterKey, 6);
        return "SUP" + date + counter;
    }

    /**
     * 生成仓库编号
     * 格式：WHS + 地区编码(3位) + 4位计数器
     * 
     * @param regionCode 地区编码
     * @return 仓库编号
     */
    public static String generateWarehouseNumber(String regionCode) {
        String region = StrUtil.isBlank(regionCode) ? "000" : 
                       String.format("%03d", Math.abs(regionCode.hashCode()) % 1000);
        String counterKey = "warehouse_" + region;
        String counter = generateCounterSerial("", counterKey, 4);
        return "WHS" + region + counter;
    }

    // ==================== 特殊序列号生成 ====================

    /**
     * 生成带校验位的序列号
     * 
     * @param prefix 前缀
     * @param number 数字部分
     * @return 带校验位的序列号
     */
    public static String generateSerialWithChecksum(String prefix, String number) {
        int checksum = calculateChecksum(number);
        return prefix + number + checksum;
    }

    /**
     * 计算校验位（简单的模10算法）
     * 
     * @param number 数字字符串
     * @return 校验位
     */
    private static int calculateChecksum(String number) {
        int sum = 0;
        boolean alternate = false;
        
        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(number.charAt(i));
            
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit = digit / 10 + digit % 10;
                }
            }
            
            sum += digit;
            alternate = !alternate;
        }
        
        return (10 - (sum % 10)) % 10;
    }

    /**
     * 验证带校验位的序列号
     * 
     * @param serial 序列号
     * @param prefix 前缀
     * @return 是否有效
     */
    public static boolean validateSerialWithChecksum(String serial, String prefix) {
        if (StrUtil.isBlank(serial) || !serial.startsWith(prefix)) {
            return false;
        }
        
        String numberPart = serial.substring(prefix.length());
        if (numberPart.length() < 2) {
            return false;
        }
        
        String number = numberPart.substring(0, numberPart.length() - 1);
        int providedChecksum = Character.getNumericValue(numberPart.charAt(numberPart.length() - 1));
        int calculatedChecksum = calculateChecksum(number);
        
        return providedChecksum == calculatedChecksum;
    }

    /**
     * 生成分布式序列号
     * 格式：前缀 + 机器ID + 时间戳 + 计数器
     * 
     * @param prefix    前缀
     * @param machineId 机器ID
     * @return 分布式序列号
     */
    public static String generateDistributedSerial(String prefix, String machineId) {
        String machine = StrUtil.isBlank(machineId) ? DEFAULT_MACHINE_ID : machineId;
        String timestamp = String.valueOf(System.currentTimeMillis());
        String counterKey = "distributed_" + machine + "_" + DateUtil.today();
        String counter = generateCounterSerial("", counterKey, 4);
        
        return prefix + machine + timestamp + counter;
    }

    /**
     * 生成可读性强的序列号
     * 排除容易混淆的字符：0, O, 1, I, L
     * 
     * @param prefix 前缀
     * @param length 长度
     * @return 可读序列号
     */
    public static String generateReadableSerial(String prefix, int length) {
        String chars = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        
        return StrUtil.isBlank(prefix) ? sb.toString() : prefix + sb.toString();
    }

    /**
     * 生成短链接ID
     * 使用Base62编码
     * 
     * @param id 原始ID
     * @return 短链接ID
     */
    public static String generateShortId(long id) {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        StringBuilder sb = new StringBuilder();
        
        while (id > 0) {
            sb.append(chars.charAt((int) (id % 62)));
            id /= 62;
        }
        
        return sb.reverse().toString();
    }

    /**
     * 解码短链接ID
     * 
     * @param shortId 短链接ID
     * @return 原始ID
     */
    public static long decodeShortId(String shortId) {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        long id = 0;
        
        for (char c : shortId.toCharArray()) {
            id = id * 62 + chars.indexOf(c);
        }
        
        return id;
    }

    // ==================== 序列号工具方法 ====================

    /**
     * 解析序列号信息
     * 
     * @param serial 序列号
     * @return 序列号信息
     */
    public static Map<String, Object> parseSerial(String serial) {
        Map<String, Object> info = new ConcurrentHashMap<>();
        
        if (StrUtil.isBlank(serial)) {
            return info;
        }
        
        info.put("serial", serial);
        info.put("length", serial.length());
        
        // 尝试解析前缀
        if (serial.length() >= 3) {
            String prefix = serial.substring(0, 3);
            info.put("prefix", prefix);
            info.put("type", getSerialType(prefix));
        }
        
        // 尝试解析时间信息
        if (serial.contains("202")) {
            int yearIndex = serial.indexOf("202");
            if (yearIndex >= 0 && serial.length() >= yearIndex + 8) {
                String dateStr = serial.substring(yearIndex, yearIndex + 8);
                try {
                    info.put("date", dateStr);
                    info.put("year", dateStr.substring(0, 4));
                    info.put("month", dateStr.substring(4, 6));
                    info.put("day", dateStr.substring(6, 8));
                } catch (Exception e) {
                    log.debug("解析序列号日期失败: {}", e.getMessage());
                }
            }
        }
        
        return info;
    }

    /**
     * 根据前缀获取序列号类型
     * 
     * @param prefix 前缀
     * @return 类型描述
     */
    private static String getSerialType(String prefix) {
        switch (prefix.toUpperCase()) {
            case "ORD": return "订单";
            case "PAY": return "支付";
            case "REF": return "退款";
            case "PRD": return "商品";
            case "SKU": return "SKU";
            case "USR": return "用户";
            case "CPN": return "优惠券";
            case "LGS": return "物流";
            case "AFS": return "售后";
            case "REV": return "评价";
            case "ACT": return "活动";
            case "SUP": return "供应商";
            case "WHS": return "仓库";
            default: return "未知";
        }
    }

    /**
     * 验证序列号格式
     * 
     * @param serial     序列号
     * @param prefix     期望前缀
     * @param minLength  最小长度
     * @param maxLength  最大长度
     * @return 是否有效
     */
    public static boolean validateSerialFormat(String serial, String prefix, int minLength, int maxLength) {
        if (StrUtil.isBlank(serial)) {
            return false;
        }
        
        // 检查长度
        if (serial.length() < minLength || serial.length() > maxLength) {
            return false;
        }
        
        // 检查前缀
        if (StrUtil.isNotBlank(prefix) && !serial.startsWith(prefix)) {
            return false;
        }
        
        return true;
    }

    /**
     * 批量生成序列号
     * 
     * @param generator 序列号生成器
     * @param count     生成数量
     * @return 序列号列表
     */
    public static java.util.List<String> batchGenerate(java.util.function.Supplier<String> generator, int count) {
        java.util.List<String> serials = new java.util.ArrayList<>();
        java.util.Set<String> uniqueCheck = new java.util.HashSet<>();
        
        int attempts = 0;
        int maxAttempts = count * 10; // 防止无限循环
        
        while (serials.size() < count && attempts < maxAttempts) {
            String serial = generator.get();
            if (uniqueCheck.add(serial)) {
                serials.add(serial);
            }
            attempts++;
        }
        
        if (serials.size() < count) {
            log.warn("批量生成序列号未达到预期数量: 期望={}, 实际={}", count, serials.size());
        }
        
        return serials;
    }

    /**
     * 重置计数器
     * 
     * @param counterKey 计数器键
     */
    public static void resetCounter(String counterKey) {
        COUNTERS.remove(counterKey);
        log.info("重置计数器: {}", counterKey);
    }

    /**
     * 获取计数器当前值
     * 
     * @param counterKey 计数器键
     * @return 当前值
     */
    public static long getCounterValue(String counterKey) {
        AtomicLong counter = COUNTERS.get(counterKey);
        return counter != null ? counter.get() : 0;
    }

    /**
     * 设置计数器值
     * 
     * @param counterKey 计数器键
     * @param value      值
     */
    public static void setCounterValue(String counterKey, long value) {
        COUNTERS.put(counterKey, new AtomicLong(value));
        log.info("设置计数器: {} = {}", counterKey, value);
    }

    /**
     * 清理所有计数器
     */
    public static void clearAllCounters() {
        COUNTERS.clear();
        log.info("清理所有计数器");
    }

    /**
     * 获取所有计数器信息
     * 
     * @return 计数器信息
     */
    public static Map<String, Long> getAllCounters() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        COUNTERS.forEach((key, value) -> result.put(key, value.get()));
        return result;
    }
}