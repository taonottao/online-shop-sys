package com.ecommerce.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 日期时间工具类
 * 提供常用的日期时间处理功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class DateTimeUtils {
    
    private static final Logger log = LoggerFactory.getLogger(DateTimeUtils.class);

    // ==================== 常量定义 ====================

    /** 默认日期格式 */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    
    /** 默认时间格式 */
    public static final String DEFAULT_TIME_FORMAT = "HH:mm:ss";
    
    /** 默认日期时间格式 */
    public static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    /** 紧凑日期格式 */
    public static final String COMPACT_DATE_FORMAT = "yyyyMMdd";
    
    /** 紧凑时间格式 */
    public static final String COMPACT_TIME_FORMAT = "HHmmss";
    
    /** 紧凑日期时间格式 */
    public static final String COMPACT_DATETIME_FORMAT = "yyyyMMddHHmmss";
    
    /** ISO日期格式 */
    public static final String ISO_DATE_FORMAT = "yyyy-MM-dd";
    
    /** ISO时间格式 */
    public static final String ISO_TIME_FORMAT = "HH:mm:ss";
    
    /** ISO日期时间格式 */
    public static final String ISO_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    
    /** 中文日期格式 */
    public static final String CHINESE_DATE_FORMAT = "yyyy年MM月dd日";
    
    /** 中文时间格式 */
    public static final String CHINESE_TIME_FORMAT = "HH时mm分ss秒";
    
    /** 中文日期时间格式 */
    public static final String CHINESE_DATETIME_FORMAT = "yyyy年MM月dd日 HH时mm分ss秒";
    
    /** 默认时区 */
    public static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();
    
    /** UTC时区 */
    public static final ZoneId UTC_ZONE_ID = ZoneId.of("UTC");
    
    /** 上海时区 */
    public static final ZoneId SHANGHAI_ZONE_ID = ZoneId.of("Asia/Shanghai");
    
    /** 一天的毫秒数 */
    public static final long MILLIS_PER_DAY = 24 * 60 * 60 * 1000L;
    
    /** 一小时的毫秒数 */
    public static final long MILLIS_PER_HOUR = 60 * 60 * 1000L;
    
    /** 一分钟的毫秒数 */
    public static final long MILLIS_PER_MINUTE = 60 * 1000L;
    
    /** 一秒的毫秒数 */
    public static final long MILLIS_PER_SECOND = 1000L;
    
    /** 格式化器缓存 */
    private static final ConcurrentMap<String, DateTimeFormatter> FORMATTER_CACHE = new ConcurrentHashMap<>();
    
    // ==================== 内部类 ====================
    
    /**
     * 时间段信息
     */
    public static class TimeRange {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Duration duration;
        
        // 构造方法
        public TimeRange() {}
        
        public TimeRange(LocalDateTime startTime, LocalDateTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.duration = Duration.between(startTime, endTime);
        }
        
        // Getter和Setter方法
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { 
            this.startTime = startTime;
            if (endTime != null) {
                this.duration = Duration.between(startTime, endTime);
            }
        }
        
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { 
            this.endTime = endTime;
            if (startTime != null) {
                this.duration = Duration.between(startTime, endTime);
            }
        }
        
        public Duration getDuration() { return duration; }
        public void setDuration(Duration duration) { this.duration = duration; }
        
        /**
         * 获取持续时间（毫秒）
         */
        public long getDurationMillis() {
            return duration != null ? duration.toMillis() : 0;
        }
        
        /**
         * 获取持续时间（秒）
         */
        public long getDurationSeconds() {
            return duration != null ? duration.getSeconds() : 0;
        }
        
        /**
         * 获取持续时间（分钟）
         */
        public long getDurationMinutes() {
            return duration != null ? duration.toMinutes() : 0;
        }
        
        /**
         * 获取持续时间（小时）
         */
        public long getDurationHours() {
            return duration != null ? duration.toHours() : 0;
        }
        
        /**
         * 获取持续时间（天）
         */
        public long getDurationDays() {
            return duration != null ? duration.toDays() : 0;
        }
        
        /**
         * 检查时间是否在范围内
         */
        public boolean contains(LocalDateTime time) {
            if (startTime == null || endTime == null || time == null) {
                return false;
            }
            return !time.isBefore(startTime) && !time.isAfter(endTime);
        }
        
        /**
         * 检查是否与另一个时间段重叠
         */
        public boolean overlaps(TimeRange other) {
            if (other == null || startTime == null || endTime == null || 
                other.startTime == null || other.endTime == null) {
                return false;
            }
            return startTime.isBefore(other.endTime) && endTime.isAfter(other.startTime);
        }
    }
    
    /**
     * 时间差信息
     */
    public static class TimeDifference {
        private long days;
        private long hours;
        private long minutes;
        private long seconds;
        private long totalMillis;
        private String description;
        
        // 构造方法
        public TimeDifference() {}
        
        public TimeDifference(long totalMillis) {
            this.totalMillis = totalMillis;
            calculateComponents();
            generateDescription();
        }
        
        private void calculateComponents() {
            long remaining = Math.abs(totalMillis);
            this.days = remaining / MILLIS_PER_DAY;
            remaining %= MILLIS_PER_DAY;
            this.hours = remaining / MILLIS_PER_HOUR;
            remaining %= MILLIS_PER_HOUR;
            this.minutes = remaining / MILLIS_PER_MINUTE;
            remaining %= MILLIS_PER_MINUTE;
            this.seconds = remaining / MILLIS_PER_SECOND;
        }
        
        private void generateDescription() {
            StringBuilder sb = new StringBuilder();
            if (days > 0) sb.append(days).append("天");
            if (hours > 0) sb.append(hours).append("小时");
            if (minutes > 0) sb.append(minutes).append("分钟");
            if (seconds > 0) sb.append(seconds).append("秒");
            
            if (sb.length() == 0) {
                sb.append("0秒");
            }
            
            this.description = sb.toString();
        }
        
        // Getter和Setter方法
        public long getDays() { return days; }
        public void setDays(long days) { this.days = days; }
        
        public long getHours() { return hours; }
        public void setHours(long hours) { this.hours = hours; }
        
        public long getMinutes() { return minutes; }
        public void setMinutes(long minutes) { this.minutes = minutes; }
        
        public long getSeconds() { return seconds; }
        public void setSeconds(long seconds) { this.seconds = seconds; }
        
        public long getTotalMillis() { return totalMillis; }
        public void setTotalMillis(long totalMillis) { this.totalMillis = totalMillis; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
    
    // ==================== 格式化器管理 ====================
    
    /**
     * 获取格式化器
     * 
     * @param pattern 格式模式
     * @return 格式化器
     */
    public static DateTimeFormatter getFormatter(String pattern) {
        if (StrUtil.isBlank(pattern)) {
            pattern = DEFAULT_DATETIME_FORMAT;
        }
        
        return FORMATTER_CACHE.computeIfAbsent(pattern, DateTimeFormatter::ofPattern);
    }
    
    /**
     * 清空格式化器缓存
     */
    public static void clearFormatterCache() {
        FORMATTER_CACHE.clear();
        log.info("格式化器缓存已清空");
    }
    
    // ==================== 当前时间获取 ====================
    
    /**
     * 获取当前时间戳（毫秒）
     * 
     * @return 时间戳
     */
    public static long currentTimeMillis() {
        return System.currentTimeMillis();
    }
    
    /**
     * 获取当前时间戳（秒）
     * 
     * @return 时间戳
     */
    public static long currentTimeSeconds() {
        return System.currentTimeMillis() / 1000;
    }
    
    /**
     * 获取当前日期
     * 
     * @return 当前日期
     */
    public static LocalDate currentDate() {
        return LocalDate.now();
    }
    
    /**
     * 获取当前时间
     * 
     * @return 当前时间
     */
    public static LocalTime currentTime() {
        return LocalTime.now();
    }
    
    /**
     * 获取当前日期时间
     * 
     * @return 当前日期时间
     */
    public static LocalDateTime currentDateTime() {
        return LocalDateTime.now();
    }
    
    /**
     * 获取当前UTC日期时间
     * 
     * @return UTC日期时间
     */
    public static LocalDateTime currentUtcDateTime() {
        return LocalDateTime.now(UTC_ZONE_ID);
    }
    
    /**
     * 获取当前日期字符串
     * 
     * @return 日期字符串
     */
    public static String currentDateString() {
        return currentDate().format(getFormatter(DEFAULT_DATE_FORMAT));
    }
    
    /**
     * 获取当前时间字符串
     * 
     * @return 时间字符串
     */
    public static String currentTimeString() {
        return currentTime().format(getFormatter(DEFAULT_TIME_FORMAT));
    }
    
    /**
     * 获取当前日期时间字符串
     * 
     * @return 日期时间字符串
     */
    public static String currentDateTimeString() {
        return currentDateTime().format(getFormatter(DEFAULT_DATETIME_FORMAT));
    }
    
    /**
     * 获取当前日期时间字符串（指定格式）
     * 
     * @param pattern 格式模式
     * @return 日期时间字符串
     */
    public static String currentDateTimeString(String pattern) {
        return currentDateTime().format(getFormatter(pattern));
    }
    
    // ==================== 格式化方法 ====================
    
    /**
     * 格式化日期
     * 
     * @param date 日期
     * @return 格式化字符串
     */
    public static String formatDate(LocalDate date) {
        return formatDate(date, DEFAULT_DATE_FORMAT);
    }
    
    /**
     * 格式化日期
     * 
     * @param date    日期
     * @param pattern 格式模式
     * @return 格式化字符串
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            return "";
        }
        try {
            return date.format(getFormatter(pattern));
        } catch (Exception e) {
            log.error("日期格式化失败: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * 格式化时间
     * 
     * @param time 时间
     * @return 格式化字符串
     */
    public static String formatTime(LocalTime time) {
        return formatTime(time, DEFAULT_TIME_FORMAT);
    }
    
    /**
     * 格式化时间
     * 
     * @param time    时间
     * @param pattern 格式模式
     * @return 格式化字符串
     */
    public static String formatTime(LocalTime time, String pattern) {
        if (time == null) {
            return "";
        }
        try {
            return time.format(getFormatter(pattern));
        } catch (Exception e) {
            log.error("时间格式化失败: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * 格式化日期时间
     * 
     * @param dateTime 日期时间
     * @return 格式化字符串
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return formatDateTime(dateTime, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * 格式化日期时间
     * 
     * @param dateTime 日期时间
     * @param pattern  格式模式
     * @return 格式化字符串
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            return "";
        }
        try {
            return dateTime.format(getFormatter(pattern));
        } catch (Exception e) {
            log.error("日期时间格式化失败: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * 格式化时间戳
     * 
     * @param timestamp 时间戳（毫秒）
     * @return 格式化字符串
     */
    public static String formatTimestamp(long timestamp) {
        return formatTimestamp(timestamp, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * 格式化时间戳
     * 
     * @param timestamp 时间戳（毫秒）
     * @param pattern   格式模式
     * @return 格式化字符串
     */
    public static String formatTimestamp(long timestamp, String pattern) {
        try {
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp), DEFAULT_ZONE_ID);
            return formatDateTime(dateTime, pattern);
        } catch (Exception e) {
            log.error("时间戳格式化失败: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * 格式化Date对象
     * 
     * @param date Date对象
     * @return 格式化字符串
     */
    public static String formatDate(Date date) {
        return formatDate(date, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * 格式化Date对象
     * 
     * @param date    Date对象
     * @param pattern 格式模式
     * @return 格式化字符串
     */
    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            return "";
        }
        return formatTimestamp(date.getTime(), pattern);
    }
    
    // ==================== 解析方法 ====================
    
    /**
     * 解析日期字符串
     * 
     * @param dateString 日期字符串
     * @return 日期对象
     */
    public static LocalDate parseDate(String dateString) {
        return parseDate(dateString, DEFAULT_DATE_FORMAT);
    }
    
    /**
     * 解析日期字符串
     * 
     * @param dateString 日期字符串
     * @param pattern    格式模式
     * @return 日期对象
     */
    public static LocalDate parseDate(String dateString, String pattern) {
        if (StrUtil.isBlank(dateString)) {
            return null;
        }
        try {
            return LocalDate.parse(dateString, getFormatter(pattern));
        } catch (DateTimeParseException e) {
            log.error("日期解析失败: {}, pattern: {}", dateString, pattern);
            return null;
        }
    }
    
    /**
     * 解析时间字符串
     * 
     * @param timeString 时间字符串
     * @return 时间对象
     */
    public static LocalTime parseTime(String timeString) {
        return parseTime(timeString, DEFAULT_TIME_FORMAT);
    }
    
    /**
     * 解析时间字符串
     * 
     * @param timeString 时间字符串
     * @param pattern    格式模式
     * @return 时间对象
     */
    public static LocalTime parseTime(String timeString, String pattern) {
        if (StrUtil.isBlank(timeString)) {
            return null;
        }
        try {
            return LocalTime.parse(timeString, getFormatter(pattern));
        } catch (DateTimeParseException e) {
            log.error("时间解析失败: {}, pattern: {}", timeString, pattern);
            return null;
        }
    }
    
    /**
     * 解析日期时间字符串
     * 
     * @param dateTimeString 日期时间字符串
     * @return 日期时间对象
     */
    public static LocalDateTime parseDateTime(String dateTimeString) {
        return parseDateTime(dateTimeString, DEFAULT_DATETIME_FORMAT);
    }
    
    /**
     * 解析日期时间字符串
     * 
     * @param dateTimeString 日期时间字符串
     * @param pattern        格式模式
     * @return 日期时间对象
     */
    public static LocalDateTime parseDateTime(String dateTimeString, String pattern) {
        if (StrUtil.isBlank(dateTimeString)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeString, getFormatter(pattern));
        } catch (DateTimeParseException e) {
            log.error("日期时间解析失败: {}, pattern: {}", dateTimeString, pattern);
            return null;
        }
    }
    
    /**
     * 智能解析日期时间字符串
     * 
     * @param dateTimeString 日期时间字符串
     * @return 日期时间对象
     */
    public static LocalDateTime parseSmartDateTime(String dateTimeString) {
        if (StrUtil.isBlank(dateTimeString)) {
            return null;
        }
        
        // 常用格式列表
        String[] patterns = {
            DEFAULT_DATETIME_FORMAT,
            COMPACT_DATETIME_FORMAT,
            ISO_DATETIME_FORMAT,
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy/MM/dd HH:mm",
            DEFAULT_DATE_FORMAT,
            "yyyy/MM/dd",
            COMPACT_DATE_FORMAT
        };
        
        for (String pattern : patterns) {
            try {
                if (pattern.contains("HH")) {
                    return LocalDateTime.parse(dateTimeString, getFormatter(pattern));
                } else {
                    LocalDate date = LocalDate.parse(dateTimeString, getFormatter(pattern));
                    return date.atStartOfDay();
                }
            } catch (DateTimeParseException ignored) {
                // 继续尝试下一个格式
            }
        }
        
        log.warn("无法解析日期时间字符串: {}", dateTimeString);
        return null;
    }
    
    // ==================== 转换方法 ====================
    
    /**
     * LocalDateTime转时间戳
     * 
     * @param dateTime 日期时间
     * @return 时间戳（毫秒）
     */
    public static long toTimestamp(LocalDateTime dateTime) {
        if (dateTime == null) {
            return 0;
        }
        return dateTime.atZone(DEFAULT_ZONE_ID).toInstant().toEpochMilli();
    }
    
    /**
     * LocalDateTime转时间戳（秒）
     * 
     * @param dateTime 日期时间
     * @return 时间戳（秒）
     */
    public static long toTimestampSeconds(LocalDateTime dateTime) {
        return toTimestamp(dateTime) / 1000;
    }
    
    /**
     * 时间戳转LocalDateTime
     * 
     * @param timestamp 时间戳（毫秒）
     * @return 日期时间
     */
    public static LocalDateTime fromTimestamp(long timestamp) {
        try {
            return LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp), DEFAULT_ZONE_ID);
        } catch (Exception e) {
            log.error("时间戳转换失败: {}", timestamp);
            return null;
        }
    }
    
    /**
     * 时间戳（秒）转LocalDateTime
     * 
     * @param timestampSeconds 时间戳（秒）
     * @return 日期时间
     */
    public static LocalDateTime fromTimestampSeconds(long timestampSeconds) {
        return fromTimestamp(timestampSeconds * 1000);
    }
    
    /**
     * 时间戳转LocalDateTime（别名方法）
     * 
     * @param timestamp 时间戳（毫秒）
     * @return 日期时间
     */
    public static LocalDateTime timestampToLocalDateTime(long timestamp) {
        return fromTimestamp(timestamp);
    }
    
    /**
     * Date转LocalDateTime
     * 
     * @param date Date对象
     * @return 日期时间
     */
    public static LocalDateTime fromDate(Date date) {
        if (date == null) {
            return null;
        }
        return fromTimestamp(date.getTime());
    }
    
    /**
     * LocalDateTime转Date
     * 
     * @param dateTime 日期时间
     * @return Date对象
     */
    public static Date toDate(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return new Date(toTimestamp(dateTime));
    }
    
    /**
     * LocalDate转LocalDateTime（开始时间）
     * 
     * @param date 日期
     * @return 日期时间
     */
    public static LocalDateTime toStartOfDay(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.atStartOfDay();
    }
    
    /**
     * LocalDate转LocalDateTime（结束时间）
     * 
     * @param date 日期
     * @return 日期时间
     */
    public static LocalDateTime toEndOfDay(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.atTime(LocalTime.MAX);
    }
    
    // ==================== 计算方法 ====================
    
    /**
     * 计算两个日期之间的天数
     * 
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 天数
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * 计算两个时间之间的小时数
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 小时数
     */
    public static long hoursBetween(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.HOURS.between(startTime, endTime);
    }
    
    /**
     * 计算两个时间之间的分钟数
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 分钟数
     */
    public static long minutesBetween(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(startTime, endTime);
    }
    
    /**
     * 计算两个时间之间的秒数
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 秒数
     */
    public static long secondsBetween(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.SECONDS.between(startTime, endTime);
    }
    
    /**
     * 计算两个时间之间的毫秒数
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 毫秒数
     */
    public static long millisBetween(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.MILLIS.between(startTime, endTime);
    }
    
    /**
     * 计算时间差
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 时间差信息
     */
    public static TimeDifference calculateTimeDifference(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return new TimeDifference(0);
        }
        
        long millis = millisBetween(startTime, endTime);
        return new TimeDifference(millis);
    }
    
    /**
     * 计算年龄
     * 
     * @param birthDate 出生日期
     * @return 年龄
     */
    public static int calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return 0;
        }
        return (int) ChronoUnit.YEARS.between(birthDate, LocalDate.now());
    }
    
    /**
     * 计算年龄
     * 
     * @param birthDate 出生日期
     * @param currentDate 当前日期
     * @return 年龄
     */
    public static int calculateAge(LocalDate birthDate, LocalDate currentDate) {
        if (birthDate == null || currentDate == null) {
            return 0;
        }
        return (int) ChronoUnit.YEARS.between(birthDate, currentDate);
    }
    
    // ==================== 日期操作 ====================
    
    /**
     * 添加天数
     * 
     * @param date 日期
     * @param days 天数
     * @return 新日期
     */
    public static LocalDate addDays(LocalDate date, long days) {
        if (date == null) {
            return null;
        }
        return date.plusDays(days);
    }
    
    /**
     * 添加月数
     * 
     * @param date   日期
     * @param months 月数
     * @return 新日期
     */
    public static LocalDate addMonths(LocalDate date, long months) {
        if (date == null) {
            return null;
        }
        return date.plusMonths(months);
    }
    
    /**
     * 添加年数
     * 
     * @param date  日期
     * @param years 年数
     * @return 新日期
     */
    public static LocalDate addYears(LocalDate date, long years) {
        if (date == null) {
            return null;
        }
        return date.plusYears(years);
    }
    
    /**
     * 添加小时
     * 
     * @param dateTime 日期时间
     * @param hours    小时数
     * @return 新日期时间
     */
    public static LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.plusHours(hours);
    }
    
    /**
     * 添加分钟
     * 
     * @param dateTime 日期时间
     * @param minutes  分钟数
     * @return 新日期时间
     */
    public static LocalDateTime addMinutes(LocalDateTime dateTime, long minutes) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.plusMinutes(minutes);
    }
    
    /**
     * 添加秒数
     * 
     * @param dateTime 日期时间
     * @param seconds  秒数
     * @return 新日期时间
     */
    public static LocalDateTime addSeconds(LocalDateTime dateTime, long seconds) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.plusSeconds(seconds);
    }
    
    // ==================== 日期范围 ====================
    
    /**
     * 获取本周开始日期
     * 
     * @return 本周开始日期
     */
    public static LocalDate getStartOfWeek() {
        return getStartOfWeek(LocalDate.now());
    }
    
    /**
     * 获取指定日期所在周的开始日期
     * 
     * @param date 指定日期
     * @return 周开始日期
     */
    public static LocalDate getStartOfWeek(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.with(DayOfWeek.MONDAY);
    }
    
    /**
     * 获取本周结束日期
     * 
     * @return 本周结束日期
     */
    public static LocalDate getEndOfWeek() {
        return getEndOfWeek(LocalDate.now());
    }
    
    /**
     * 获取指定日期所在周的结束日期
     * 
     * @param date 指定日期
     * @return 周结束日期
     */
    public static LocalDate getEndOfWeek(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.with(DayOfWeek.SUNDAY);
    }
    
    /**
     * 获取本月开始日期
     * 
     * @return 本月开始日期
     */
    public static LocalDate getStartOfMonth() {
        return getStartOfMonth(LocalDate.now());
    }
    
    /**
     * 获取指定日期所在月的开始日期
     * 
     * @param date 指定日期
     * @return 月开始日期
     */
    public static LocalDate getStartOfMonth(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.with(TemporalAdjusters.firstDayOfMonth());
    }
    
    /**
     * 获取本月结束日期
     * 
     * @return 本月结束日期
     */
    public static LocalDate getEndOfMonth() {
        return getEndOfMonth(LocalDate.now());
    }
    
    /**
     * 获取指定日期所在月的结束日期
     * 
     * @param date 指定日期
     * @return 月结束日期
     */
    public static LocalDate getEndOfMonth(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.with(TemporalAdjusters.lastDayOfMonth());
    }
    
    /**
     * 获取本年开始日期
     * 
     * @return 本年开始日期
     */
    public static LocalDate getStartOfYear() {
        return getStartOfYear(LocalDate.now());
    }
    
    /**
     * 获取指定日期所在年的开始日期
     * 
     * @param date 指定日期
     * @return 年开始日期
     */
    public static LocalDate getStartOfYear(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.with(TemporalAdjusters.firstDayOfYear());
    }
    
    /**
     * 获取本年结束日期
     * 
     * @return 本年结束日期
     */
    public static LocalDate getEndOfYear() {
        return getEndOfYear(LocalDate.now());
    }
    
    /**
     * 获取指定日期所在年的结束日期
     * 
     * @param date 指定日期
     * @return 年结束日期
     */
    public static LocalDate getEndOfYear(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.with(TemporalAdjusters.lastDayOfYear());
    }
    
    /**
     * 获取时间范围
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 时间范围
     */
    public static TimeRange getTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return new TimeRange(startTime, endTime);
    }
    
    /**
     * 获取今天的时间范围
     * 
     * @return 今天的时间范围
     */
    public static TimeRange getTodayRange() {
        LocalDate today = LocalDate.now();
        return new TimeRange(toStartOfDay(today), toEndOfDay(today));
    }
    
    /**
     * 获取本周的时间范围
     * 
     * @return 本周的时间范围
     */
    public static TimeRange getThisWeekRange() {
        LocalDate startOfWeek = getStartOfWeek();
        LocalDate endOfWeek = getEndOfWeek();
        return new TimeRange(toStartOfDay(startOfWeek), toEndOfDay(endOfWeek));
    }
    
    /**
     * 获取本月的时间范围
     * 
     * @return 本月的时间范围
     */
    public static TimeRange getThisMonthRange() {
        LocalDate startOfMonth = getStartOfMonth();
        LocalDate endOfMonth = getEndOfMonth();
        return new TimeRange(toStartOfDay(startOfMonth), toEndOfDay(endOfMonth));
    }
    
    /**
     * 获取本年的时间范围
     * 
     * @return 本年的时间范围
     */
    public static TimeRange getThisYearRange() {
        LocalDate startOfYear = getStartOfYear();
        LocalDate endOfYear = getEndOfYear();
        return new TimeRange(toStartOfDay(startOfYear), toEndOfDay(endOfYear));
    }
    
    // ==================== 日期列表生成 ====================
    
    /**
     * 生成日期范围内的所有日期
     * 
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 日期列表
     */
    public static List<LocalDate> getDateRange(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dates = new ArrayList<>();
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return dates;
        }
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current);
            current = current.plusDays(1);
        }
        
        return dates;
    }
    
    /**
     * 生成月份范围内的所有月份
     * 
     * @param startMonth 开始月份
     * @param endMonth   结束月份
     * @return 月份列表
     */
    public static List<YearMonth> getMonthRange(YearMonth startMonth, YearMonth endMonth) {
        List<YearMonth> months = new ArrayList<>();
        if (startMonth == null || endMonth == null || startMonth.isAfter(endMonth)) {
            return months;
        }
        
        YearMonth current = startMonth;
        while (!current.isAfter(endMonth)) {
            months.add(current);
            current = current.plusMonths(1);
        }
        
        return months;
    }
    
    // ==================== 判断方法 ====================
    
    /**
     * 判断是否为闰年
     * 
     * @param year 年份
     * @return 是否为闰年
     */
    public static boolean isLeapYear(int year) {
        return Year.of(year).isLeap();
    }
    
    /**
     * 判断是否为工作日
     * 
     * @param date 日期
     * @return 是否为工作日
     */
    public static boolean isWorkday(LocalDate date) {
        if (date == null) {
            return false;
        }
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
    }
    
    /**
     * 判断是否为周末
     * 
     * @param date 日期
     * @return 是否为周末
     */
    public static boolean isWeekend(LocalDate date) {
        return !isWorkday(date);
    }
    
    /**
     * 判断是否为今天
     * 
     * @param date 日期
     * @return 是否为今天
     */
    public static boolean isToday(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.equals(LocalDate.now());
    }
    
    /**
     * 判断是否为昨天
     * 
     * @param date 日期
     * @return 是否为昨天
     */
    public static boolean isYesterday(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.equals(LocalDate.now().minusDays(1));
    }
    
    /**
     * 判断是否为明天
     * 
     * @param date 日期
     * @return 是否为明天
     */
    public static boolean isTomorrow(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.equals(LocalDate.now().plusDays(1));
    }
    
    /**
     * 判断日期是否在范围内
     * 
     * @param date      要判断的日期
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 是否在范围内
     */
    public static boolean isInRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (date == null || startDate == null || endDate == null) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
    
    /**
     * 判断时间是否在范围内
     * 
     * @param dateTime  要判断的时间
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 是否在范围内
     */
    public static boolean isInRange(LocalDateTime dateTime, LocalDateTime startTime, LocalDateTime endTime) {
        if (dateTime == null || startTime == null || endTime == null) {
            return false;
        }
        return !dateTime.isBefore(startTime) && !dateTime.isAfter(endTime);
    }
    
    // ==================== 时区转换 ====================
    
    /**
     * 转换时区
     * 
     * @param dateTime   日期时间
     * @param fromZoneId 源时区
     * @param toZoneId   目标时区
     * @return 转换后的日期时间
     */
    public static LocalDateTime convertTimeZone(LocalDateTime dateTime, ZoneId fromZoneId, ZoneId toZoneId) {
        if (dateTime == null || fromZoneId == null || toZoneId == null) {
            return dateTime;
        }
        
        ZonedDateTime zonedDateTime = dateTime.atZone(fromZoneId);
        return zonedDateTime.withZoneSameInstant(toZoneId).toLocalDateTime();
    }
    
    /**
     * 转换为UTC时间
     * 
     * @param dateTime 本地时间
     * @return UTC时间
     */
    public static LocalDateTime toUtc(LocalDateTime dateTime) {
        return convertTimeZone(dateTime, DEFAULT_ZONE_ID, UTC_ZONE_ID);
    }
    
    /**
     * 从UTC时间转换为本地时间
     * 
     * @param utcDateTime UTC时间
     * @return 本地时间
     */
    public static LocalDateTime fromUtc(LocalDateTime utcDateTime) {
        return convertTimeZone(utcDateTime, UTC_ZONE_ID, DEFAULT_ZONE_ID);
    }
    
    // ==================== 业务相关方法 ====================
    
    /**
     * 生成订单创建时间
     * 
     * @return 订单创建时间
     */
    public static LocalDateTime generateOrderCreateTime() {
        return currentDateTime();
    }
    
    /**
     * 计算订单过期时间
     * 
     * @param createTime    创建时间
     * @param expireMinutes 过期分钟数
     * @return 过期时间
     */
    public static LocalDateTime calculateOrderExpireTime(LocalDateTime createTime, long expireMinutes) {
        if (createTime == null) {
            return null;
        }
        return createTime.plusMinutes(expireMinutes);
    }
    
    /**
     * 判断订单是否过期
     * 
     * @param expireTime 过期时间
     * @return 是否过期
     */
    public static boolean isOrderExpired(LocalDateTime expireTime) {
        if (expireTime == null) {
            return false;
        }
        return expireTime.isBefore(currentDateTime());
    }
    
    /**
     * 计算会员到期时间
     * 
     * @param startTime 开始时间
     * @param months    月数
     * @return 到期时间
     */
    public static LocalDateTime calculateMembershipExpireTime(LocalDateTime startTime, long months) {
        if (startTime == null) {
            return null;
        }
        return startTime.plusMonths(months);
    }
    
    /**
     * 判断会员是否过期
     * 
     * @param expireTime 到期时间
     * @return 是否过期
     */
    public static boolean isMembershipExpired(LocalDateTime expireTime) {
        return isOrderExpired(expireTime);
    }
    
    /**
     * 计算优惠券有效期
     * 
     * @param startTime 开始时间
     * @param days      有效天数
     * @return 结束时间
     */
    public static LocalDateTime calculateCouponExpireTime(LocalDateTime startTime, long days) {
        if (startTime == null) {
            return null;
        }
        return startTime.plusDays(days);
    }
    
    /**
     * 判断优惠券是否有效
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 是否有效
     */
    public static boolean isCouponValid(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = currentDateTime();
        return startTime != null && endTime != null && 
               !now.isBefore(startTime) && !now.isAfter(endTime);
    }
    
    /**
     * 生成活动开始时间（整点）
     * 
     * @param date 日期
     * @param hour 小时
     * @return 活动开始时间
     */
    public static LocalDateTime generateActivityStartTime(LocalDate date, int hour) {
        if (date == null) {
            return null;
        }
        return date.atTime(hour, 0, 0);
    }
    
    /**
     * 生成活动结束时间
     * 
     * @param startTime     开始时间
     * @param durationHours 持续小时数
     * @return 活动结束时间
     */
    public static LocalDateTime generateActivityEndTime(LocalDateTime startTime, long durationHours) {
        if (startTime == null) {
            return null;
        }
        return startTime.plusHours(durationHours);
    }
    
    /**
     * 判断活动是否进行中
     * 
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 是否进行中
     */
    public static boolean isActivityActive(LocalDateTime startTime, LocalDateTime endTime) {
        return isCouponValid(startTime, endTime);
    }
    
    /**
     * 格式化相对时间（如：3分钟前、2小时前）
     * 
     * @param dateTime 时间
     * @return 相对时间描述
     */
    public static String formatRelativeTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        
        LocalDateTime now = currentDateTime();
        long seconds = secondsBetween(dateTime, now);
        
        if (seconds < 0) {
            return "未来时间";
        }
        
        if (seconds < 60) {
            return "刚刚";
        }
        
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + "分钟前";
        }
        
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + "小时前";
        }
        
        long days = hours / 24;
        if (days < 30) {
            return days + "天前";
        }
        
        long months = days / 30;
        if (months < 12) {
            return months + "个月前";
        }
        
        long years = months / 12;
        return years + "年前";
    }
    
    /**
     * 获取生日祝福时间（当年生日）
     * 
     * @param birthDate 出生日期
     * @return 当年生日
     */
    public static LocalDate getBirthdayThisYear(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        
        int currentYear = LocalDate.now().getYear();
        return birthDate.withYear(currentYear);
    }
    
    /**
     * 判断今天是否为生日
     * 
     * @param birthDate 出生日期
     * @return 是否为生日
     */
    public static boolean isBirthdayToday(LocalDate birthDate) {
        LocalDate birthdayThisYear = getBirthdayThisYear(birthDate);
        return isToday(birthdayThisYear);
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        log.info("DateTimeUtils 初始化完成");
    }
    
    /**
     * 私有构造方法，防止实例化
     */
    private DateTimeUtils() {
        throw new UnsupportedOperationException("工具类不能被实例化");
    }
}