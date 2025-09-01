package com.ecommerce.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 日志工具类
 * 提供日志记录、管理、分析等功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class LogUtils {

    private static final Logger log = LoggerFactory.getLogger(LogUtils.class);

    // ==================== 常量定义 ====================

    /**
     * 日志级别
     */
    public static final String LEVEL_TRACE = "TRACE";
    public static final String LEVEL_DEBUG = "DEBUG";
    public static final String LEVEL_INFO = "INFO";
    public static final String LEVEL_WARN = "WARN";
    public static final String LEVEL_ERROR = "ERROR";

    /**
     * 日志类型
     */
    public static final String TYPE_SYSTEM = "SYSTEM";
    public static final String TYPE_BUSINESS = "BUSINESS";
    public static final String TYPE_SECURITY = "SECURITY";
    public static final String TYPE_PERFORMANCE = "PERFORMANCE";
    public static final String TYPE_AUDIT = "AUDIT";
    public static final String TYPE_ACCESS = "ACCESS";
    public static final String TYPE_ERROR = "ERROR";
    public static final String TYPE_SQL = "SQL";

    /**
     * MDC键名
     */
    public static final String MDC_TRACE_ID = "traceId";
    public static final String MDC_USER_ID = "userId";
    public static final String MDC_USER_NAME = "userName";
    public static final String MDC_IP = "ip";
    public static final String MDC_MODULE = "module";
    public static final String MDC_OPERATION = "operation";
    public static final String MDC_REQUEST_URI = "requestUri";
    public static final String MDC_REQUEST_METHOD = "requestMethod";
    public static final String MDC_SESSION_ID = "sessionId";
    public static final String MDC_TENANT_ID = "tenantId";

    /**
     * 默认配置
     */
    public static final String DEFAULT_LOG_DIR = "logs";
    public static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";
    public static final int DEFAULT_MAX_HISTORY_DAYS = 30;
    public static final long DEFAULT_MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB

    // ==================== 静态变量 ====================

    /**
     * 日志统计
     */
    private static final Map<String, AtomicLong> logCounters = new ConcurrentHashMap<>();
    
    /**
     * 性能监控
     */
    private static final Map<String, PerformanceMetric> performanceMetrics = new ConcurrentHashMap<>();
    
    /**
     * 错误统计
     */
    private static final Map<String, ErrorStatistic> errorStatistics = new ConcurrentHashMap<>();

    // ==================== 内部类定义 ====================

    /**
     * 日志配置
     */
    public static class LogConfig {
        private String logDir;
        private String datePattern;
        private int maxHistoryDays;
        private long maxFileSize;
        private boolean enableConsole;
        private boolean enableFile;
        private boolean enableJson;
        private String level;
        private Set<String> enabledTypes;
        private Map<String, String> customFields;

        // 构造方法
        public LogConfig() {
            this.logDir = DEFAULT_LOG_DIR;
            this.datePattern = DEFAULT_DATE_PATTERN;
            this.maxHistoryDays = DEFAULT_MAX_HISTORY_DAYS;
            this.maxFileSize = DEFAULT_MAX_FILE_SIZE;
            this.enableConsole = true;
            this.enableFile = true;
            this.enableJson = false;
            this.level = LEVEL_INFO;
            this.enabledTypes = new HashSet<>(Arrays.asList(TYPE_SYSTEM, TYPE_BUSINESS, TYPE_ERROR));
            this.customFields = new HashMap<>();
        }

        // Getters and Setters
        public String getLogDir() { return logDir; }
        public LogConfig setLogDir(String logDir) { this.logDir = logDir; return this; }
        public String getDatePattern() { return datePattern; }
        public LogConfig setDatePattern(String datePattern) { this.datePattern = datePattern; return this; }
        public int getMaxHistoryDays() { return maxHistoryDays; }
        public LogConfig setMaxHistoryDays(int maxHistoryDays) { this.maxHistoryDays = maxHistoryDays; return this; }
        public long getMaxFileSize() { return maxFileSize; }
        public LogConfig setMaxFileSize(long maxFileSize) { this.maxFileSize = maxFileSize; return this; }
        public boolean isEnableConsole() { return enableConsole; }
        public LogConfig setEnableConsole(boolean enableConsole) { this.enableConsole = enableConsole; return this; }
        public boolean isEnableFile() { return enableFile; }
        public LogConfig setEnableFile(boolean enableFile) { this.enableFile = enableFile; return this; }
        public boolean isEnableJson() { return enableJson; }
        public LogConfig setEnableJson(boolean enableJson) { this.enableJson = enableJson; return this; }
        public String getLevel() { return level; }
        public LogConfig setLevel(String level) { this.level = level; return this; }
        public Set<String> getEnabledTypes() { return enabledTypes; }
        public LogConfig setEnabledTypes(Set<String> enabledTypes) { this.enabledTypes = enabledTypes; return this; }
        public LogConfig addEnabledType(String type) { this.enabledTypes.add(type); return this; }
        public Map<String, String> getCustomFields() { return customFields; }
        public LogConfig setCustomFields(Map<String, String> customFields) { this.customFields = customFields; return this; }
        public LogConfig addCustomField(String key, String value) { this.customFields.put(key, value); return this; }
    }

    /**
     * 日志条目
     */
    public static class LogEntry {
        private String timestamp;
        private String level;
        private String type;
        private String logger;
        private String thread;
        private String message;
        private String exception;
        private Map<String, String> mdc;
        private Map<String, Object> extra;

        // 构造方法
        public LogEntry() {
            this.timestamp = DateTimeFormatter.ofPattern(DEFAULT_DATE_PATTERN).format(LocalDateTime.now());
            this.mdc = new HashMap<>();
            this.extra = new HashMap<>();
        }

        // Getters and Setters
        public String getTimestamp() { return timestamp; }
        public LogEntry setTimestamp(String timestamp) { this.timestamp = timestamp; return this; }
        public String getLevel() { return level; }
        public LogEntry setLevel(String level) { this.level = level; return this; }
        public String getType() { return type; }
        public LogEntry setType(String type) { this.type = type; return this; }
        public String getLogger() { return logger; }
        public LogEntry setLogger(String logger) { this.logger = logger; return this; }
        public String getThread() { return thread; }
        public LogEntry setThread(String thread) { this.thread = thread; return this; }
        public String getMessage() { return message; }
        public LogEntry setMessage(String message) { this.message = message; return this; }
        public String getException() { return exception; }
        public LogEntry setException(String exception) { this.exception = exception; return this; }
        public Map<String, String> getMdc() { return mdc; }
        public LogEntry setMdc(Map<String, String> mdc) { this.mdc = mdc; return this; }
        public LogEntry addMdc(String key, String value) { this.mdc.put(key, value); return this; }
        public Map<String, Object> getExtra() { return extra; }
        public LogEntry setExtra(Map<String, Object> extra) { this.extra = extra; return this; }
        public LogEntry addExtra(String key, Object value) { this.extra.put(key, value); return this; }

        // 转换为JSON
        public String toJson() {
            return JSONUtil.toJsonStr(this);
        }
    }

    /**
     * 性能指标
     */
    public static class PerformanceMetric {
        private String name;
        private long totalTime;
        private long count;
        private long minTime;
        private long maxTime;
        private double avgTime;
        private LocalDateTime lastUpdateTime;

        // 构造方法
        public PerformanceMetric(String name) {
            this.name = name;
            this.totalTime = 0;
            this.count = 0;
            this.minTime = Long.MAX_VALUE;
            this.maxTime = 0;
            this.avgTime = 0;
            this.lastUpdateTime = LocalDateTime.now();
        }

        // 添加时间记录
        public synchronized void addTime(long time) {
            this.totalTime += time;
            this.count++;
            this.minTime = Math.min(this.minTime, time);
            this.maxTime = Math.max(this.maxTime, time);
            this.avgTime = (double) this.totalTime / this.count;
            this.lastUpdateTime = LocalDateTime.now();
        }

        // Getters
        public String getName() { return name; }
        public long getTotalTime() { return totalTime; }
        public long getCount() { return count; }
        public long getMinTime() { return minTime == Long.MAX_VALUE ? 0 : minTime; }
        public long getMaxTime() { return maxTime; }
        public double getAvgTime() { return avgTime; }
        public LocalDateTime getLastUpdateTime() { return lastUpdateTime; }
    }

    /**
     * 错误统计
     */
    public static class ErrorStatistic {
        private String errorType;
        private long count;
        private String lastMessage;
        private LocalDateTime lastOccurTime;
        private LocalDateTime firstOccurTime;
        private Map<String, Long> detailCounts;

        // 构造方法
        public ErrorStatistic(String errorType) {
            this.errorType = errorType;
            this.count = 0;
            this.detailCounts = new HashMap<>();
        }

        // 添加错误记录
        public synchronized void addError(String message) {
            this.count++;
            this.lastMessage = message;
            this.lastOccurTime = LocalDateTime.now();
            if (this.firstOccurTime == null) {
                this.firstOccurTime = this.lastOccurTime;
            }
            
            // 统计详细错误信息
            String key = StrUtil.sub(message, 0, 100); // 截取前100个字符作为key
            this.detailCounts.merge(key, 1L, Long::sum);
        }

        // Getters
        public String getErrorType() { return errorType; }
        public long getCount() { return count; }
        public String getLastMessage() { return lastMessage; }
        public LocalDateTime getLastOccurTime() { return lastOccurTime; }
        public LocalDateTime getFirstOccurTime() { return firstOccurTime; }
        public Map<String, Long> getDetailCounts() { return detailCounts; }
    }

    /**
     * 日志上下文
     */
    public static class LogContext {
        private String traceId;
        private String userId;
        private String userName;
        private String ip;
        private String module;
        private String operation;
        private Map<String, String> attributes;

        // 构造方法
        public LogContext() {
            this.attributes = new HashMap<>();
        }

        // Getters and Setters
        public String getTraceId() { return traceId; }
        public LogContext setTraceId(String traceId) { this.traceId = traceId; return this; }
        public String getUserId() { return userId; }
        public LogContext setUserId(String userId) { this.userId = userId; return this; }
        public String getUserName() { return userName; }
        public LogContext setUserName(String userName) { this.userName = userName; return this; }
        public String getIp() { return ip; }
        public LogContext setIp(String ip) { this.ip = ip; return this; }
        public String getModule() { return module; }
        public LogContext setModule(String module) { this.module = module; return this; }
        public String getOperation() { return operation; }
        public LogContext setOperation(String operation) { this.operation = operation; return this; }
        public Map<String, String> getAttributes() { return attributes; }
        public LogContext setAttributes(Map<String, String> attributes) { this.attributes = attributes; return this; }
        public LogContext addAttribute(String key, String value) { this.attributes.put(key, value); return this; }

        // 应用到MDC
        public void applyToMDC() {
            if (StrUtil.isNotBlank(traceId)) MDC.put(MDC_TRACE_ID, traceId);
            if (StrUtil.isNotBlank(userId)) MDC.put(MDC_USER_ID, userId);
            if (StrUtil.isNotBlank(userName)) MDC.put(MDC_USER_NAME, userName);
            if (StrUtil.isNotBlank(ip)) MDC.put(MDC_IP, ip);
            if (StrUtil.isNotBlank(module)) MDC.put(MDC_MODULE, module);
            if (StrUtil.isNotBlank(operation)) MDC.put(MDC_OPERATION, operation);
            
            // 添加自定义属性
            attributes.forEach(MDC::put);
        }

        // 从MDC创建
        public static LogContext fromMDC() {
            LogContext context = new LogContext();
            context.setTraceId(MDC.get(MDC_TRACE_ID));
            context.setUserId(MDC.get(MDC_USER_ID));
            context.setUserName(MDC.get(MDC_USER_NAME));
            context.setIp(MDC.get(MDC_IP));
            context.setModule(MDC.get(MDC_MODULE));
            context.setOperation(MDC.get(MDC_OPERATION));
            return context;
        }
    }

    // ==================== MDC管理方法 ====================

    /**
     * 设置追踪ID
     * 
     * @param traceId 追踪ID
     */
    public static void setTraceId(String traceId) {
        MDC.put(MDC_TRACE_ID, traceId);
    }

    /**
     * 生成并设置追踪ID
     * 
     * @return 追踪ID
     */
    public static String generateAndSetTraceId() {
        String traceId = UUID.randomUUID().toString().replace("-", "");
        setTraceId(traceId);
        return traceId;
    }

    /**
     * 获取追踪ID
     * 
     * @return 追踪ID
     */
    public static String getTraceId() {
        return MDC.get(MDC_TRACE_ID);
    }

    /**
     * 设置用户信息
     * 
     * @param userId   用户ID
     * @param userName 用户名
     */
    public static void setUserInfo(String userId, String userName) {
        if (StrUtil.isNotBlank(userId)) {
            MDC.put(MDC_USER_ID, userId);
        }
        if (StrUtil.isNotBlank(userName)) {
            MDC.put(MDC_USER_NAME, userName);
        }
    }

    /**
     * 设置请求信息
     * 
     * @param ip     IP地址
     * @param uri    请求URI
     * @param method 请求方法
     */
    public static void setRequestInfo(String ip, String uri, String method) {
        if (StrUtil.isNotBlank(ip)) {
            MDC.put(MDC_IP, ip);
        }
        if (StrUtil.isNotBlank(uri)) {
            MDC.put(MDC_REQUEST_URI, uri);
        }
        if (StrUtil.isNotBlank(method)) {
            MDC.put(MDC_REQUEST_METHOD, method);
        }
    }

    /**
     * 设置业务信息
     * 
     * @param module    模块
     * @param operation 操作
     */
    public static void setBusinessInfo(String module, String operation) {
        if (StrUtil.isNotBlank(module)) {
            MDC.put(MDC_MODULE, module);
        }
        if (StrUtil.isNotBlank(operation)) {
            MDC.put(MDC_OPERATION, operation);
        }
    }

    /**
     * 设置日志上下文
     * 
     * @param context 日志上下文
     */
    public static void setContext(LogContext context) {
        if (context != null) {
            context.applyToMDC();
        }
    }

    /**
     * 清除MDC
     */
    public static void clearMDC() {
        MDC.clear();
    }

    /**
     * 清除指定的MDC键
     * 
     * @param key 键名
     */
    public static void removeMDC(String key) {
        MDC.remove(key);
    }

    // ==================== 日志记录方法 ====================

    /**
     * 记录系统日志
     * 
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void system(String level, String message, Object... args) {
        logWithType(TYPE_SYSTEM, level, message, args);
    }

    /**
     * 记录业务日志
     * 
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void business(String level, String message, Object... args) {
        logWithType(TYPE_BUSINESS, level, message, args);
    }

    /**
     * 记录安全日志
     * 
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void security(String level, String message, Object... args) {
        logWithType(TYPE_SECURITY, level, message, args);
    }

    /**
     * 记录性能日志
     * 
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void performance(String level, String message, Object... args) {
        logWithType(TYPE_PERFORMANCE, level, message, args);
    }

    /**
     * 记录审计日志
     * 
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void audit(String level, String message, Object... args) {
        logWithType(TYPE_AUDIT, level, message, args);
    }

    /**
     * 记录访问日志
     * 
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void access(String level, String message, Object... args) {
        logWithType(TYPE_ACCESS, level, message, args);
    }

    /**
     * 记录错误日志
     * 
     * @param message 日志消息
     * @param throwable 异常
     */
    public static void error(String message, Throwable throwable) {
        logWithType(TYPE_ERROR, LEVEL_ERROR, message, throwable);
        
        // 统计错误
        if (throwable != null) {
            String errorType = throwable.getClass().getSimpleName();
            ErrorStatistic statistic = errorStatistics.computeIfAbsent(errorType, ErrorStatistic::new);
            statistic.addError(message + ": " + throwable.getMessage());
        }
    }

    /**
     * 记录SQL日志
     * 
     * @param sql       SQL语句
     * @param params    参数
     * @param duration  执行时间（毫秒）
     */
    public static void sql(String sql, Object[] params, long duration) {
        String message = String.format("SQL执行: %s, 参数: %s, 耗时: %dms", 
                sql, Arrays.toString(params), duration);
        logWithType(TYPE_SQL, LEVEL_DEBUG, message);
        
        // 记录性能指标
        recordPerformance("sql_execution", duration);
    }

    /**
     * 带类型的日志记录
     * 
     * @param type    日志类型
     * @param level   日志级别
     * @param message 日志消息
     * @param args    参数
     */
    public static void logWithType(String type, String level, String message, Object... args) {
        // 设置日志类型到MDC
        MDC.put("logType", type);
        
        try {
            Logger logger = LoggerFactory.getLogger("com.ecommerce." + type.toLowerCase());
            
            // 格式化消息
            String formattedMessage = StrUtil.format(message, args);
            
            // 根据级别记录日志
            switch (level.toUpperCase()) {
                case LEVEL_TRACE:
                    logger.trace(formattedMessage);
                    break;
                case LEVEL_DEBUG:
                    logger.debug(formattedMessage);
                    break;
                case LEVEL_INFO:
                    logger.info(formattedMessage);
                    break;
                case LEVEL_WARN:
                    logger.warn(formattedMessage);
                    break;
                case LEVEL_ERROR:
                    if (args.length > 0 && args[args.length - 1] instanceof Throwable) {
                        logger.error(formattedMessage, (Throwable) args[args.length - 1]);
                    } else {
                        logger.error(formattedMessage);
                    }
                    break;
                default:
                    logger.info(formattedMessage);
            }
            
            // 统计日志数量
            incrementLogCounter(type + "_" + level);
            
        } finally {
            MDC.remove("logType");
        }
    }

    // ==================== 性能监控方法 ====================

    /**
     * 记录性能指标
     * 
     * @param name 指标名称
     * @param time 执行时间
     */
    public static void recordPerformance(String name, long time) {
        PerformanceMetric metric = performanceMetrics.computeIfAbsent(name, PerformanceMetric::new);
        metric.addTime(time);
    }

    /**
     * 开始性能监控
     * 
     * @param name 监控名称
     * @return 开始时间
     */
    public static long startPerformanceMonitor(String name) {
        long startTime = System.currentTimeMillis();
        MDC.put("performance_" + name + "_start", String.valueOf(startTime));
        return startTime;
    }

    /**
     * 结束性能监控
     * 
     * @param name 监控名称
     * @return 执行时间
     */
    public static long endPerformanceMonitor(String name) {
        String startTimeStr = MDC.get("performance_" + name + "_start");
        if (StrUtil.isNotBlank(startTimeStr)) {
            long startTime = Long.parseLong(startTimeStr);
            long duration = System.currentTimeMillis() - startTime;
            
            recordPerformance(name, duration);
            performance(LEVEL_INFO, "性能监控: {} 耗时: {}ms", name, duration);
            
            MDC.remove("performance_" + name + "_start");
            return duration;
        }
        return 0;
    }

    /**
     * 获取性能指标
     * 
     * @param name 指标名称
     * @return 性能指标
     */
    public static PerformanceMetric getPerformanceMetric(String name) {
        return performanceMetrics.get(name);
    }

    /**
     * 获取所有性能指标
     * 
     * @return 性能指标映射
     */
    public static Map<String, PerformanceMetric> getAllPerformanceMetrics() {
        return new HashMap<>(performanceMetrics);
    }

    // ==================== 统计分析方法 ====================

    /**
     * 增加日志计数
     * 
     * @param key 计数键
     */
    private static void incrementLogCounter(String key) {
        logCounters.computeIfAbsent(key, k -> new AtomicLong(0)).incrementAndGet();
    }

    /**
     * 获取日志统计
     * 
     * @return 日志统计
     */
    public static Map<String, Long> getLogStatistics() {
        Map<String, Long> stats = new HashMap<>();
        logCounters.forEach((key, counter) -> stats.put(key, counter.get()));
        return stats;
    }

    /**
     * 获取错误统计
     * 
     * @return 错误统计
     */
    public static Map<String, ErrorStatistic> getErrorStatistics() {
        return new HashMap<>(errorStatistics);
    }

    /**
     * 清除统计数据
     */
    public static void clearStatistics() {
        logCounters.clear();
        performanceMetrics.clear();
        errorStatistics.clear();
    }

    /**
     * 获取日志摘要
     * 
     * @return 日志摘要
     */
    public static Map<String, Object> getLogSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        // 日志统计
        Map<String, Long> logStats = getLogStatistics();
        summary.put("logStatistics", logStats);
        
        // 总日志数
        long totalLogs = logStats.values().stream().mapToLong(Long::longValue).sum();
        summary.put("totalLogs", totalLogs);
        
        // 错误统计
        Map<String, ErrorStatistic> errorStats = getErrorStatistics();
        summary.put("errorStatistics", errorStats);
        
        // 总错误数
        long totalErrors = errorStats.values().stream().mapToLong(ErrorStatistic::getCount).sum();
        summary.put("totalErrors", totalErrors);
        
        // 性能统计
        Map<String, PerformanceMetric> perfStats = getAllPerformanceMetrics();
        summary.put("performanceStatistics", perfStats);
        
        // 错误率
        double errorRate = totalLogs > 0 ? (double) totalErrors / totalLogs * 100 : 0;
        summary.put("errorRate", errorRate);
        
        return summary;
    }

    // ==================== 日志文件管理 ====================

    /**
     * 清理过期日志文件
     * 
     * @param logDir 日志目录
     * @param days   保留天数
     * @return 清理的文件数
     */
    public static int cleanupOldLogFiles(String logDir, int days) {
        if (StrUtil.isBlank(logDir) || days <= 0) {
            return 0;
        }
        
        File dir = new File(logDir);
        if (!dir.exists() || !dir.isDirectory()) {
            return 0;
        }
        
        long cutoffTime = System.currentTimeMillis() - (days * 24L * 60 * 60 * 1000);
        int deletedCount = 0;
        
        File[] files = dir.listFiles((file, name) -> name.endsWith(".log") || name.endsWith(".log.gz"));
        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        deletedCount++;
                        log.info("删除过期日志文件: {}", file.getName());
                    }
                }
            }
        }
        
        return deletedCount;
    }

    /**
     * 获取日志文件信息
     * 
     * @param logDir 日志目录
     * @return 日志文件信息
     */
    public static List<Map<String, Object>> getLogFileInfo(String logDir) {
        List<Map<String, Object>> fileInfos = new ArrayList<>();
        
        if (StrUtil.isBlank(logDir)) {
            return fileInfos;
        }
        
        File dir = new File(logDir);
        if (!dir.exists() || !dir.isDirectory()) {
            return fileInfos;
        }
        
        File[] files = dir.listFiles((file, name) -> name.endsWith(".log") || name.endsWith(".log.gz"));
        if (files != null) {
            for (File file : files) {
                Map<String, Object> info = new HashMap<>();
                info.put("name", file.getName());
                info.put("size", file.length());
                info.put("sizeFormatted", FileUtil.readableFileSize(file.length()));
                info.put("lastModified", DateUtil.formatDateTime(new Date(file.lastModified())));
                info.put("path", file.getAbsolutePath());
                fileInfos.add(info);
            }
        }
        
        // 按修改时间倒序排列
        fileInfos.sort((a, b) -> {
            String timeA = (String) a.get("lastModified");
            String timeB = (String) b.get("lastModified");
            return timeB.compareTo(timeA);
        });
        
        return fileInfos;
    }

    // ==================== 业务相关方法 ====================

    /**
     * 记录用户操作日志
     * 
     * @param userId    用户ID
     * @param userName  用户名
     * @param operation 操作
     * @param details   详情
     */
    public static void logUserOperation(String userId, String userName, String operation, String details) {
        setUserInfo(userId, userName);
        setBusinessInfo("user", operation);
        audit(LEVEL_INFO, "用户操作: {} - {}", operation, details);
    }

    /**
     * 记录登录日志
     * 
     * @param userId   用户ID
     * @param userName 用户名
     * @param ip       IP地址
     * @param success  是否成功
     * @param reason   失败原因
     */
    public static void logLogin(String userId, String userName, String ip, boolean success, String reason) {
        setUserInfo(userId, userName);
        MDC.put(MDC_IP, ip);
        setBusinessInfo("auth", "login");
        
        if (success) {
            security(LEVEL_INFO, "用户登录成功: {} from {}", userName, ip);
        } else {
            security(LEVEL_WARN, "用户登录失败: {} from {}, 原因: {}", userName, ip, reason);
        }
    }

    /**
     * 记录API调用日志
     * 
     * @param method   请求方法
     * @param uri      请求URI
     * @param params   请求参数
     * @param response 响应结果
     * @param duration 执行时间
     */
    public static void logApiCall(String method, String uri, String params, String response, long duration) {
        setRequestInfo(null, uri, method);
        setBusinessInfo("api", "call");
        
        access(LEVEL_INFO, "API调用: {} {} - 参数: {} - 响应: {} - 耗时: {}ms", 
                method, uri, params, response, duration);
        
        recordPerformance("api_" + method.toLowerCase() + uri.replace("/", "_"), duration);
    }

    /**
     * 记录数据库操作日志
     * 
     * @param operation 操作类型
     * @param table     表名
     * @param condition 条件
     * @param duration  执行时间
     */
    public static void logDatabaseOperation(String operation, String table, String condition, long duration) {
        setBusinessInfo("database", operation);
        
        String message = String.format("数据库操作: %s %s", operation, table);
        if (StrUtil.isNotBlank(condition)) {
            message += " WHERE " + condition;
        }
        message += String.format(" - 耗时: %dms", duration);
        
        performance(LEVEL_DEBUG, message);
        recordPerformance("db_" + operation.toLowerCase() + "_" + table, duration);
    }

    /**
     * 记录订单操作日志
     * 
     * @param orderId   订单ID
     * @param operation 操作
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @param remark    备注
     */
    public static void logOrderOperation(String orderId, String operation, String oldStatus, String newStatus, String remark) {
        setBusinessInfo("order", operation);
        MDC.put("orderId", orderId);
        
        String message = String.format("订单操作: %s - 订单: %s", operation, orderId);
        if (StrUtil.isNotBlank(oldStatus) && StrUtil.isNotBlank(newStatus)) {
            message += String.format(" - 状态变更: %s -> %s", oldStatus, newStatus);
        }
        if (StrUtil.isNotBlank(remark)) {
            message += " - 备注: " + remark;
        }
        
        business(LEVEL_INFO, message);
    }

    /**
     * 记录支付日志
     * 
     * @param paymentId 支付ID
     * @param orderId   订单ID
     * @param amount    金额
     * @param method    支付方式
     * @param status    支付状态
     */
    public static void logPayment(String paymentId, String orderId, String amount, String method, String status) {
        setBusinessInfo("payment", "process");
        MDC.put("paymentId", paymentId);
        MDC.put("orderId", orderId);
        
        business(LEVEL_INFO, "支付处理: 支付ID: {} - 订单: {} - 金额: {} - 方式: {} - 状态: {}", 
                paymentId, orderId, amount, method, status);
    }

    /**
     * 记录异常日志
     * 
     * @param module    模块
     * @param operation 操作
     * @param exception 异常
     * @param context   上下文信息
     */
    public static void logException(String module, String operation, Throwable exception, Map<String, Object> context) {
        setBusinessInfo(module, operation);
        
        // 添加上下文信息到MDC
        if (context != null) {
            context.forEach((key, value) -> {
                if (value != null) {
                    MDC.put("ctx_" + key, value.toString());
                }
            });
        }
        
        error(String.format("模块异常: %s - 操作: %s - 异常: %s", module, operation, exception.getMessage()), exception);
        
        // 清理上下文MDC
        if (context != null) {
            context.keySet().forEach(key -> MDC.remove("ctx_" + key));
        }
    }
}