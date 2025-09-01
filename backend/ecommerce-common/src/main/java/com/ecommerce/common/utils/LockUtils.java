package com.ecommerce.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.collection.CollUtil;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * 分布式锁工具类
 * 提供Redis分布式锁和本地锁的实现
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class LockUtils {

    private static final Logger log = LoggerFactory.getLogger(LockUtils.class);

    // ==================== 常量定义 ====================

    /**
     * 锁类型
     */
    public static final String LOCK_TYPE_LOCAL = "LOCAL";
    public static final String LOCK_TYPE_REDIS = "REDIS";
    public static final String LOCK_TYPE_ZOOKEEPER = "ZOOKEEPER";

    /**
     * 锁状态
     */
    public static final String LOCK_STATUS_WAITING = "WAITING";
    public static final String LOCK_STATUS_ACQUIRED = "ACQUIRED";
    public static final String LOCK_STATUS_RELEASED = "RELEASED";
    public static final String LOCK_STATUS_EXPIRED = "EXPIRED";
    public static final String LOCK_STATUS_FAILED = "FAILED";

    /**
     * 默认配置
     */
    public static final long DEFAULT_WAIT_TIME = 10; // 默认等待时间（秒）
    public static final long DEFAULT_LEASE_TIME = 30; // 默认租约时间（秒）
    public static final long DEFAULT_RETRY_INTERVAL = 100; // 默认重试间隔（毫秒）
    public static final int DEFAULT_MAX_RETRY = 100; // 默认最大重试次数
    public static final String DEFAULT_LOCK_PREFIX = "lock:";
    public static final String DEFAULT_LOCK_VALUE_PREFIX = "lock_value_";

    /**
     * 锁前缀
     */
    public static final String PREFIX_USER = "user";
    public static final String PREFIX_PRODUCT = "product";
    public static final String PREFIX_ORDER = "order";
    public static final String PREFIX_PAYMENT = "payment";
    public static final String PREFIX_INVENTORY = "inventory";
    public static final String PREFIX_CART = "cart";
    public static final String PREFIX_COUPON = "coupon";
    public static final String PREFIX_SECKILL = "seckill";
    public static final String PREFIX_BUSINESS = "business";
    public static final String PREFIX_SYSTEM = "system";

    // ==================== 静态变量 ====================

    /**
     * 本地锁存储
     */
    private static final Map<String, LocalLockEntry> localLocks = new ConcurrentHashMap<>();
    
    /**
     * 锁配置
     */
    private static LockConfig lockConfig = new LockConfig();
    
    /**
     * 锁统计
     */
    private static final LockStatistics statistics = new LockStatistics();

    // ==================== 内部类定义 ====================

    /**
     * 锁配置
     */
    public static class LockConfig {
        private String lockPrefix;
        private String lockValuePrefix;
        private long defaultWaitTime;
        private long defaultLeaseTime;
        private long retryInterval;
        private int maxRetry;
        private boolean enableLocalLock;
        private boolean enableRedisLock;
        private boolean enableStatistics;
        private boolean enableAutoRenewal;
        private double renewalRatio;

        // 构造方法
        public LockConfig() {
            this.lockPrefix = DEFAULT_LOCK_PREFIX;
            this.lockValuePrefix = DEFAULT_LOCK_VALUE_PREFIX;
            this.defaultWaitTime = DEFAULT_WAIT_TIME;
            this.defaultLeaseTime = DEFAULT_LEASE_TIME;
            this.retryInterval = DEFAULT_RETRY_INTERVAL;
            this.maxRetry = DEFAULT_MAX_RETRY;
            this.enableLocalLock = true;
            this.enableRedisLock = true;
            this.enableStatistics = true;
            this.enableAutoRenewal = true;
            this.renewalRatio = 0.3; // 在剩余30%时间时续约
        }

        // Getters and Setters
        public String getLockPrefix() { return lockPrefix; }
        public LockConfig setLockPrefix(String lockPrefix) { this.lockPrefix = lockPrefix; return this; }
        public String getLockValuePrefix() { return lockValuePrefix; }
        public LockConfig setLockValuePrefix(String lockValuePrefix) { this.lockValuePrefix = lockValuePrefix; return this; }
        public long getDefaultWaitTime() { return defaultWaitTime; }
        public LockConfig setDefaultWaitTime(long defaultWaitTime) { this.defaultWaitTime = defaultWaitTime; return this; }
        public long getDefaultLeaseTime() { return defaultLeaseTime; }
        public LockConfig setDefaultLeaseTime(long defaultLeaseTime) { this.defaultLeaseTime = defaultLeaseTime; return this; }
        public long getRetryInterval() { return retryInterval; }
        public LockConfig setRetryInterval(long retryInterval) { this.retryInterval = retryInterval; return this; }
        public int getMaxRetry() { return maxRetry; }
        public LockConfig setMaxRetry(int maxRetry) { this.maxRetry = maxRetry; return this; }
        public boolean isEnableLocalLock() { return enableLocalLock; }
        public LockConfig setEnableLocalLock(boolean enableLocalLock) { this.enableLocalLock = enableLocalLock; return this; }
        public boolean isEnableRedisLock() { return enableRedisLock; }
        public LockConfig setEnableRedisLock(boolean enableRedisLock) { this.enableRedisLock = enableRedisLock; return this; }
        public boolean isEnableStatistics() { return enableStatistics; }
        public LockConfig setEnableStatistics(boolean enableStatistics) { this.enableStatistics = enableStatistics; return this; }
        public boolean isEnableAutoRenewal() { return enableAutoRenewal; }
        public LockConfig setEnableAutoRenewal(boolean enableAutoRenewal) { this.enableAutoRenewal = enableAutoRenewal; return this; }
        public double getRenewalRatio() { return renewalRatio; }
        public LockConfig setRenewalRatio(double renewalRatio) { this.renewalRatio = renewalRatio; return this; }
    }

    /**
     * 锁信息
     */
    public static class LockInfo {
        private String lockKey;
        private String lockValue;
        private String lockType;
        private String status;
        private long createTime;
        private long acquireTime;
        private long releaseTime;
        private long leaseTime;
        private long waitTime;
        private String threadName;
        private String threadId;
        private Map<String, Object> metadata;

        // 构造方法
        public LockInfo(String lockKey, String lockValue, String lockType) {
            this.lockKey = lockKey;
            this.lockValue = lockValue;
            this.lockType = lockType;
            this.status = LOCK_STATUS_WAITING;
            this.createTime = System.currentTimeMillis();
            this.threadName = Thread.currentThread().getName();
            this.threadId = String.valueOf(Thread.currentThread().getId());
            this.metadata = new HashMap<>();
        }

        // 是否已获取
        public boolean isAcquired() {
            return LOCK_STATUS_ACQUIRED.equals(status);
        }

        // 是否已释放
        public boolean isReleased() {
            return LOCK_STATUS_RELEASED.equals(status) || LOCK_STATUS_EXPIRED.equals(status);
        }

        // 是否过期
        public boolean isExpired() {
            return leaseTime > 0 && System.currentTimeMillis() > acquireTime + leaseTime * 1000;
        }

        // 获取持有时间
        public long getHoldTime() {
            if (acquireTime > 0) {
                long endTime = releaseTime > 0 ? releaseTime : System.currentTimeMillis();
                return endTime - acquireTime;
            }
            return 0;
        }

        // Getters and Setters
        public String getLockKey() { return lockKey; }
        public LockInfo setLockKey(String lockKey) { this.lockKey = lockKey; return this; }
        public String getLockValue() { return lockValue; }
        public LockInfo setLockValue(String lockValue) { this.lockValue = lockValue; return this; }
        public String getLockType() { return lockType; }
        public LockInfo setLockType(String lockType) { this.lockType = lockType; return this; }
        public String getStatus() { return status; }
        public LockInfo setStatus(String status) { this.status = status; return this; }
        public long getCreateTime() { return createTime; }
        public LockInfo setCreateTime(long createTime) { this.createTime = createTime; return this; }
        public long getAcquireTime() { return acquireTime; }
        public LockInfo setAcquireTime(long acquireTime) { this.acquireTime = acquireTime; return this; }
        public long getReleaseTime() { return releaseTime; }
        public LockInfo setReleaseTime(long releaseTime) { this.releaseTime = releaseTime; return this; }
        public long getLeaseTime() { return leaseTime; }
        public LockInfo setLeaseTime(long leaseTime) { this.leaseTime = leaseTime; return this; }
        public long getWaitTime() { return waitTime; }
        public LockInfo setWaitTime(long waitTime) { this.waitTime = waitTime; return this; }
        public String getThreadName() { return threadName; }
        public LockInfo setThreadName(String threadName) { this.threadName = threadName; return this; }
        public String getThreadId() { return threadId; }
        public LockInfo setThreadId(String threadId) { this.threadId = threadId; return this; }
        public Map<String, Object> getMetadata() { return metadata; }
        public LockInfo setMetadata(Map<String, Object> metadata) { this.metadata = metadata; return this; }
        public LockInfo addMetadata(String key, Object value) { this.metadata.put(key, value); return this; }
    }

    /**
     * 本地锁条目
     */
    public static class LocalLockEntry {
        private ReentrantLock lock;
        private LockInfo lockInfo;
        private long createTime;
        private long expireTime;

        // 构造方法
        public LocalLockEntry(String lockKey, String lockValue, long leaseTime) {
            this.lock = new ReentrantLock();
            this.lockInfo = new LockInfo(lockKey, lockValue, LOCK_TYPE_LOCAL);
            this.lockInfo.setLeaseTime(leaseTime);
            this.createTime = System.currentTimeMillis();
            this.expireTime = leaseTime > 0 ? this.createTime + leaseTime * 1000 : 0;
        }

        // 是否过期
        public boolean isExpired() {
            return expireTime > 0 && System.currentTimeMillis() > expireTime;
        }

        // Getters and Setters
        public ReentrantLock getLock() { return lock; }
        public LocalLockEntry setLock(ReentrantLock lock) { this.lock = lock; return this; }
        public LockInfo getLockInfo() { return lockInfo; }
        public LocalLockEntry setLockInfo(LockInfo lockInfo) { this.lockInfo = lockInfo; return this; }
        public long getCreateTime() { return createTime; }
        public LocalLockEntry setCreateTime(long createTime) { this.createTime = createTime; return this; }
        public long getExpireTime() { return expireTime; }
        public LocalLockEntry setExpireTime(long expireTime) { this.expireTime = expireTime; return this; }
    }

    /**
     * 锁统计
     */
    public static class LockStatistics {
        private long acquireCount;
        private long acquireSuccessCount;
        private long acquireFailCount;
        private long releaseCount;
        private long expiredCount;
        private long totalWaitTime;
        private long totalHoldTime;
        private long maxWaitTime;
        private long maxHoldTime;
        private Map<String, Long> lockTypeCounts;
        private Map<String, Long> lockPrefixCounts;

        // 构造方法
        public LockStatistics() {
            this.lockTypeCounts = new ConcurrentHashMap<>();
            this.lockPrefixCounts = new ConcurrentHashMap<>();
        }

        // 记录获取尝试
        public synchronized void recordAcquireAttempt(String lockType, String lockPrefix) {
            acquireCount++;
            lockTypeCounts.merge(lockType, 1L, Long::sum);
            if (StrUtil.isNotBlank(lockPrefix)) {
                lockPrefixCounts.merge(lockPrefix, 1L, Long::sum);
            }
        }

        // 记录获取成功
        public synchronized void recordAcquireSuccess(long waitTime) {
            acquireSuccessCount++;
            totalWaitTime += waitTime;
            maxWaitTime = Math.max(maxWaitTime, waitTime);
        }

        // 记录获取失败
        public synchronized void recordAcquireFail() {
            acquireFailCount++;
        }

        // 记录释放
        public synchronized void recordRelease(long holdTime) {
            releaseCount++;
            totalHoldTime += holdTime;
            maxHoldTime = Math.max(maxHoldTime, holdTime);
        }

        // 记录过期
        public synchronized void recordExpired() {
            expiredCount++;
        }

        // 获取成功率
        public double getSuccessRate() {
            return acquireCount > 0 ? (double) acquireSuccessCount / acquireCount : 0.0;
        }

        // 获取平均等待时间
        public double getAvgWaitTime() {
            return acquireSuccessCount > 0 ? (double) totalWaitTime / acquireSuccessCount : 0.0;
        }

        // 获取平均持有时间
        public double getAvgHoldTime() {
            return releaseCount > 0 ? (double) totalHoldTime / releaseCount : 0.0;
        }

        // 重置统计
        public synchronized void reset() {
            acquireCount = 0;
            acquireSuccessCount = 0;
            acquireFailCount = 0;
            releaseCount = 0;
            expiredCount = 0;
            totalWaitTime = 0;
            totalHoldTime = 0;
            maxWaitTime = 0;
            maxHoldTime = 0;
            lockTypeCounts.clear();
            lockPrefixCounts.clear();
        }

        // Getters
        public long getAcquireCount() { return acquireCount; }
        public long getAcquireSuccessCount() { return acquireSuccessCount; }
        public long getAcquireFailCount() { return acquireFailCount; }
        public long getReleaseCount() { return releaseCount; }
        public long getExpiredCount() { return expiredCount; }
        public long getTotalWaitTime() { return totalWaitTime; }
        public long getTotalHoldTime() { return totalHoldTime; }
        public long getMaxWaitTime() { return maxWaitTime; }
        public long getMaxHoldTime() { return maxHoldTime; }
        public Map<String, Long> getLockTypeCounts() { return new HashMap<>(lockTypeCounts); }
        public Map<String, Long> getLockPrefixCounts() { return new HashMap<>(lockPrefixCounts); }
    }

    /**
     * 锁操作结果
     */
    public static class LockResult {
        private boolean success;
        private LockInfo lockInfo;
        private String error;
        private long duration;
        private Map<String, Object> metadata;

        // 构造方法
        public LockResult() {
            this.metadata = new HashMap<>();
        }

        // 成功结果
        public static LockResult success(LockInfo lockInfo) {
            LockResult result = new LockResult();
            result.success = true;
            result.lockInfo = lockInfo;
            return result;
        }

        // 失败结果
        public static LockResult failure(String error) {
            LockResult result = new LockResult();
            result.success = false;
            result.error = error;
            return result;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public LockResult setSuccess(boolean success) { this.success = success; return this; }
        public LockInfo getLockInfo() { return lockInfo; }
        public LockResult setLockInfo(LockInfo lockInfo) { this.lockInfo = lockInfo; return this; }
        public String getError() { return error; }
        public LockResult setError(String error) { this.error = error; return this; }
        public long getDuration() { return duration; }
        public LockResult setDuration(long duration) { this.duration = duration; return this; }
        public Map<String, Object> getMetadata() { return metadata; }
        public LockResult setMetadata(Map<String, Object> metadata) { this.metadata = metadata; return this; }
        public LockResult addMetadata(String key, Object value) { this.metadata.put(key, value); return this; }
    }

    // ==================== 配置管理方法 ====================

    /**
     * 设置锁配置
     * 
     * @param config 锁配置
     */
    public static void setLockConfig(LockConfig config) {
        if (config != null) {
            lockConfig = config;
        }
    }

    /**
     * 获取锁配置
     * 
     * @return 锁配置
     */
    public static LockConfig getLockConfig() {
        return lockConfig;
    }

    // ==================== 键管理方法 ====================

    /**
     * 构建锁键
     * 
     * @param prefix 前缀
     * @param parts  键部分
     * @return 锁键
     */
    public static String buildLockKey(String prefix, String... parts) {
        StringBuilder key = new StringBuilder();
        
        // 添加锁前缀
        if (StrUtil.isNotBlank(lockConfig.getLockPrefix())) {
            key.append(lockConfig.getLockPrefix());
        }
        
        // 添加业务前缀
        if (StrUtil.isNotBlank(prefix)) {
            if (key.length() > 0) {
                key.append(":");
            }
            key.append(prefix);
        }
        
        // 添加键部分
        if (parts != null && parts.length > 0) {
            for (String part : parts) {
                if (StrUtil.isNotBlank(part)) {
                    key.append(":").append(part);
                }
            }
        }
        
        return key.toString();
    }

    /**
     * 生成锁值
     * 
     * @return 锁值
     */
    public static String generateLockValue() {
        return lockConfig.getLockValuePrefix() + System.currentTimeMillis() + "_" + Thread.currentThread().getId();
    }

    /**
     * 获取锁前缀
     * 
     * @param lockKey 锁键
     * @return 锁前缀
     */
    public static String getLockPrefix(String lockKey) {
        if (StrUtil.isBlank(lockKey)) {
            return "";
        }
        
        String[] parts = lockKey.split(":");
        if (parts.length >= 2) {
            return parts[1]; // 跳过全局锁前缀
        }
        return "";
    }

    // ==================== 本地锁方法 ====================

    /**
     * 获取本地锁
     * 
     * @param lockKey   锁键
     * @param waitTime  等待时间（秒）
     * @param leaseTime 租约时间（秒）
     * @return 锁结果
     */
    public static LockResult acquireLocalLock(String lockKey, long waitTime, long leaseTime) {
        if (!lockConfig.isEnableLocalLock() || StrUtil.isBlank(lockKey)) {
            return LockResult.failure("本地锁未启用或锁键为空");
        }
        
        long startTime = System.currentTimeMillis();
        String lockValue = generateLockValue();
        String lockPrefix = getLockPrefix(lockKey);
        
        // 统计
        if (lockConfig.isEnableStatistics()) {
            statistics.recordAcquireAttempt(LOCK_TYPE_LOCAL, lockPrefix);
        }
        
        try {
            // 获取或创建本地锁条目
            LocalLockEntry lockEntry = localLocks.computeIfAbsent(lockKey, k -> new LocalLockEntry(k, lockValue, leaseTime));
            
            // 检查是否过期
            if (lockEntry.isExpired()) {
                localLocks.remove(lockKey);
                lockEntry = new LocalLockEntry(lockKey, lockValue, leaseTime);
                localLocks.put(lockKey, lockEntry);
            }
            
            // 尝试获取锁
            boolean acquired = lockEntry.getLock().tryLock(waitTime, TimeUnit.SECONDS);
            
            if (acquired) {
                // 获取成功
                LockInfo lockInfo = lockEntry.getLockInfo();
                lockInfo.setStatus(LOCK_STATUS_ACQUIRED);
                lockInfo.setAcquireTime(System.currentTimeMillis());
                lockInfo.setWaitTime(waitTime);
                lockInfo.setLeaseTime(leaseTime);
                
                long duration = System.currentTimeMillis() - startTime;
                
                // 统计
                if (lockConfig.isEnableStatistics()) {
                    statistics.recordAcquireSuccess(duration);
                }
                
                log.debug("本地锁获取成功: key={}, value={}, waitTime={}ms", lockKey, lockValue, duration);
                return LockResult.success(lockInfo).setDuration(duration);
            } else {
                // 获取失败
                if (lockConfig.isEnableStatistics()) {
                    statistics.recordAcquireFail();
                }
                
                log.debug("本地锁获取失败: key={}, waitTime={}s", lockKey, waitTime);
                return LockResult.failure("获取本地锁超时");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (lockConfig.isEnableStatistics()) {
                statistics.recordAcquireFail();
            }
            log.error("获取本地锁被中断: key={}", lockKey, e);
            return LockResult.failure("获取本地锁被中断: " + e.getMessage());
        } catch (Exception e) {
            if (lockConfig.isEnableStatistics()) {
                statistics.recordAcquireFail();
            }
            log.error("获取本地锁异常: key={}", lockKey, e);
            return LockResult.failure("获取本地锁异常: " + e.getMessage());
        }
    }

    /**
     * 释放本地锁
     * 
     * @param lockKey   锁键
     * @param lockValue 锁值
     * @return 是否释放成功
     */
    public static boolean releaseLocalLock(String lockKey, String lockValue) {
        if (!lockConfig.isEnableLocalLock() || StrUtil.isBlank(lockKey)) {
            return false;
        }
        
        try {
            LocalLockEntry lockEntry = localLocks.get(lockKey);
            if (lockEntry == null) {
                log.debug("本地锁不存在: key={}", lockKey);
                return false;
            }
            
            LockInfo lockInfo = lockEntry.getLockInfo();
            
            // 检查锁值是否匹配（防止释放别人的锁）
            if (!lockValue.equals(lockInfo.getLockValue())) {
                log.warn("本地锁值不匹配: key={}, expected={}, actual={}", lockKey, lockInfo.getLockValue(), lockValue);
                return false;
            }
            
            // 释放锁
            if (lockEntry.getLock().isHeldByCurrentThread()) {
                lockEntry.getLock().unlock();
                
                // 更新锁信息
                lockInfo.setStatus(LOCK_STATUS_RELEASED);
                lockInfo.setReleaseTime(System.currentTimeMillis());
                
                // 统计
                if (lockConfig.isEnableStatistics()) {
                    statistics.recordRelease(lockInfo.getHoldTime());
                }
                
                // 移除锁条目
                localLocks.remove(lockKey);
                
                log.debug("本地锁释放成功: key={}, value={}, holdTime={}ms", lockKey, lockValue, lockInfo.getHoldTime());
                return true;
            } else {
                log.warn("本地锁不是当前线程持有: key={}", lockKey);
                return false;
            }
        } catch (Exception e) {
            log.error("释放本地锁异常: key={}", lockKey, e);
            return false;
        }
    }

    /**
     * 检查本地锁是否存在
     * 
     * @param lockKey 锁键
     * @return 是否存在
     */
    public static boolean existsLocalLock(String lockKey) {
        if (!lockConfig.isEnableLocalLock() || StrUtil.isBlank(lockKey)) {
            return false;
        }
        
        LocalLockEntry lockEntry = localLocks.get(lockKey);
        if (lockEntry == null) {
            return false;
        }
        
        // 检查是否过期
        if (lockEntry.isExpired()) {
            localLocks.remove(lockKey);
            return false;
        }
        
        return lockEntry.getLock().isLocked();
    }

    // ==================== 通用锁方法 ====================

    /**
     * 获取锁
     * 
     * @param lockKey   锁键
     * @param waitTime  等待时间（秒）
     * @param leaseTime 租约时间（秒）
     * @return 锁结果
     */
    public static LockResult acquireLock(String lockKey, long waitTime, long leaseTime) {
        // 优先使用Redis锁
        if (lockConfig.isEnableRedisLock()) {
            // TODO: 实现Redis锁
            // return acquireRedisLock(lockKey, waitTime, leaseTime);
        }
        
        // 使用本地锁
        if (lockConfig.isEnableLocalLock()) {
            return acquireLocalLock(lockKey, waitTime, leaseTime);
        }
        
        return LockResult.failure("没有可用的锁实现");
    }

    /**
     * 获取锁（使用默认配置）
     * 
     * @param lockKey 锁键
     * @return 锁结果
     */
    public static LockResult acquireLock(String lockKey) {
        return acquireLock(lockKey, lockConfig.getDefaultWaitTime(), lockConfig.getDefaultLeaseTime());
    }

    /**
     * 释放锁
     * 
     * @param lockInfo 锁信息
     * @return 是否释放成功
     */
    public static boolean releaseLock(LockInfo lockInfo) {
        if (lockInfo == null) {
            return false;
        }
        
        String lockType = lockInfo.getLockType();
        String lockKey = lockInfo.getLockKey();
        String lockValue = lockInfo.getLockValue();
        
        switch (lockType) {
            case LOCK_TYPE_LOCAL:
                return releaseLocalLock(lockKey, lockValue);
            case LOCK_TYPE_REDIS:
                // TODO: 实现Redis锁释放
                // return releaseRedisLock(lockKey, lockValue);
                break;
        }
        
        return false;
    }

    /**
     * 释放锁
     * 
     * @param lockResult 锁结果
     * @return 是否释放成功
     */
    public static boolean releaseLock(LockResult lockResult) {
        if (lockResult == null || !lockResult.isSuccess()) {
            return false;
        }
        
        return releaseLock(lockResult.getLockInfo());
    }

    /**
     * 检查锁是否存在
     * 
     * @param lockKey 锁键
     * @return 是否存在
     */
    public static boolean existsLock(String lockKey) {
        // 检查Redis锁
        if (lockConfig.isEnableRedisLock()) {
            // TODO: 实现Redis锁检查
            // if (existsRedisLock(lockKey)) {
            //     return true;
            // }
        }
        
        // 检查本地锁
        if (lockConfig.isEnableLocalLock()) {
            return existsLocalLock(lockKey);
        }
        
        return false;
    }

    // ==================== 高级锁方法 ====================

    /**
     * 执行带锁的操作
     * 
     * @param lockKey   锁键
     * @param waitTime  等待时间（秒）
     * @param leaseTime 租约时间（秒）
     * @param action    操作
     * @param <T>       返回类型
     * @return 操作结果
     */
    public static <T> T executeWithLock(String lockKey, long waitTime, long leaseTime, Supplier<T> action) {
        if (action == null) {
            return null;
        }
        
        LockResult lockResult = acquireLock(lockKey, waitTime, leaseTime);
        if (!lockResult.isSuccess()) {
            throw new RuntimeException("获取锁失败: " + lockResult.getError());
        }
        
        try {
            return action.get();
        } finally {
            releaseLock(lockResult);
        }
    }

    /**
     * 执行带锁的操作（使用默认配置）
     * 
     * @param lockKey 锁键
     * @param action  操作
     * @param <T>     返回类型
     * @return 操作结果
     */
    public static <T> T executeWithLock(String lockKey, Supplier<T> action) {
        return executeWithLock(lockKey, lockConfig.getDefaultWaitTime(), lockConfig.getDefaultLeaseTime(), action);
    }

    /**
     * 执行带锁的操作（无返回值）
     * 
     * @param lockKey   锁键
     * @param waitTime  等待时间（秒）
     * @param leaseTime 租约时间（秒）
     * @param action    操作
     */
    public static void executeWithLock(String lockKey, long waitTime, long leaseTime, Runnable action) {
        executeWithLock(lockKey, waitTime, leaseTime, () -> {
            action.run();
            return null;
        });
    }

    /**
     * 执行带锁的操作（无返回值，使用默认配置）
     * 
     * @param lockKey 锁键
     * @param action  操作
     */
    public static void executeWithLock(String lockKey, Runnable action) {
        executeWithLock(lockKey, lockConfig.getDefaultWaitTime(), lockConfig.getDefaultLeaseTime(), action);
    }

    // ==================== 业务锁方法 ====================

    /**
     * 用户锁键
     * 
     * @param userId 用户ID
     * @param suffix 后缀
     * @return 锁键
     */
    public static String userLockKey(String userId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(userId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_USER, CollUtil.join(parts, ":"));
    }

    /**
     * 商品锁键
     * 
     * @param productId 商品ID
     * @param suffix    后缀
     * @return 锁键
     */
    public static String productLockKey(String productId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(productId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_PRODUCT, CollUtil.join(parts, ":"));
    }

    /**
     * 订单锁键
     * 
     * @param orderId 订单ID
     * @param suffix  后缀
     * @return 锁键
     */
    public static String orderLockKey(String orderId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(orderId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_ORDER, CollUtil.join(parts, ":"));
    }

    /**
     * 支付锁键
     * 
     * @param paymentId 支付ID
     * @param suffix    后缀
     * @return 锁键
     */
    public static String paymentLockKey(String paymentId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(paymentId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_PAYMENT, CollUtil.join(parts, ":"));
    }

    /**
     * 库存锁键
     * 
     * @param productId 商品ID
     * @param suffix    后缀
     * @return 锁键
     */
    public static String inventoryLockKey(String productId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(productId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_INVENTORY, CollUtil.join(parts, ":"));
    }

    /**
     * 购物车锁键
     * 
     * @param userId 用户ID
     * @param suffix 后缀
     * @return 锁键
     */
    public static String cartLockKey(String userId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(userId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_CART, CollUtil.join(parts, ":"));
    }

    /**
     * 优惠券锁键
     * 
     * @param couponId 优惠券ID
     * @param suffix   后缀
     * @return 锁键
     */
    public static String couponLockKey(String couponId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(couponId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_COUPON, CollUtil.join(parts, ":"));
    }

    /**
     * 秒杀锁键
     * 
     * @param seckillId 秒杀ID
     * @param suffix    后缀
     * @return 锁键
     */
    public static String seckillLockKey(String seckillId, String... suffix) {
        List<String> parts = CollUtil.newArrayList(seckillId);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_SECKILL, CollUtil.join(parts, ":"));
    }

    /**
     * 业务锁键
     * 
     * @param businessKey 业务键
     * @param suffix      后缀
     * @return 锁键
     */
    public static String businessLockKey(String businessKey, String... suffix) {
        List<String> parts = CollUtil.newArrayList(businessKey);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_BUSINESS, CollUtil.join(parts, ":"));
    }

    /**
     * 系统锁键
     * 
     * @param systemKey 系统键
     * @param suffix    后缀
     * @return 锁键
     */
    public static String systemLockKey(String systemKey, String... suffix) {
        List<String> parts = CollUtil.newArrayList(systemKey);
        parts.addAll(Arrays.asList(suffix));
        return buildLockKey(PREFIX_SYSTEM, CollUtil.join(parts, ":"));
    }

    // ==================== 统计分析方法 ====================

    /**
     * 获取锁统计
     * 
     * @return 锁统计
     */
    public static LockStatistics getStatistics() {
        return statistics;
    }

    /**
     * 重置锁统计
     */
    public static void resetStatistics() {
        statistics.reset();
    }

    /**
     * 获取锁信息
     * 
     * @return 锁信息
     */
    public static Map<String, Object> getLockInfo() {
        Map<String, Object> info = new HashMap<>();
        
        // 基本信息
        info.put("config", lockConfig);
        info.put("statistics", statistics);
        
        // 本地锁信息
        if (lockConfig.isEnableLocalLock()) {
            Map<String, Object> localInfo = new HashMap<>();
            localInfo.put("size", localLocks.size());
            
            // 统计各前缀的锁数量
            Map<String, Integer> prefixCounts = new HashMap<>();
            for (String key : localLocks.keySet()) {
                String prefix = getLockPrefix(key);
                prefixCounts.merge(prefix, 1, Integer::sum);
            }
            localInfo.put("prefixCounts", prefixCounts);
            
            // 统计锁状态
            Map<String, Integer> statusCounts = new HashMap<>();
            for (LocalLockEntry entry : localLocks.values()) {
                String status = entry.getLockInfo().getStatus();
                statusCounts.merge(status, 1, Integer::sum);
            }
            localInfo.put("statusCounts", statusCounts);
            
            info.put("local", localInfo);
        }
        
        // TODO: Redis锁信息
        
        return info;
    }

    /**
     * 获取活跃锁
     * 
     * @param limit 限制数量
     * @return 活跃锁列表
     */
    public static List<Map<String, Object>> getActiveLocks(int limit) {
        List<Map<String, Object>> activeLocks = new ArrayList<>();
        
        if (!lockConfig.isEnableLocalLock()) {
            return activeLocks;
        }
        
        // 按创建时间排序
        localLocks.entrySet().stream()
                .filter(entry -> entry.getValue().getLock().isLocked())
                .sorted((e1, e2) -> Long.compare(e2.getValue().getCreateTime(), e1.getValue().getCreateTime()))
                .limit(limit)
                .forEach(entry -> {
                    Map<String, Object> lockInfo = new HashMap<>();
                    LocalLockEntry lockEntry = entry.getValue();
                    LockInfo info = lockEntry.getLockInfo();
                    
                    lockInfo.put("lockKey", entry.getKey());
                    lockInfo.put("lockValue", info.getLockValue());
                    lockInfo.put("status", info.getStatus());
                    lockInfo.put("createTime", info.getCreateTime());
                    lockInfo.put("acquireTime", info.getAcquireTime());
                    lockInfo.put("leaseTime", info.getLeaseTime());
                    lockInfo.put("holdTime", info.getHoldTime());
                    lockInfo.put("threadName", info.getThreadName());
                    lockInfo.put("threadId", info.getThreadId());
                    
                    activeLocks.add(lockInfo);
                });
        
        return activeLocks;
    }

    /**
     * 清理过期锁
     * 
     * @return 清理的数量
     */
    public static int cleanupExpiredLocks() {
        if (!lockConfig.isEnableLocalLock()) {
            return 0;
        }
        
        List<String> expiredKeys = new ArrayList<>();
        
        for (Map.Entry<String, LocalLockEntry> entry : localLocks.entrySet()) {
            LocalLockEntry lockEntry = entry.getValue();
            if (lockEntry.isExpired() && !lockEntry.getLock().isLocked()) {
                expiredKeys.add(entry.getKey());
            }
        }
        
        for (String key : expiredKeys) {
            LocalLockEntry removed = localLocks.remove(key);
            if (removed != null && lockConfig.isEnableStatistics()) {
                statistics.recordExpired();
            }
        }
        
        if (!expiredKeys.isEmpty()) {
            log.debug("清理过期锁: {} 个", expiredKeys.size());
        }
        
        return expiredKeys.size();
    }

    /**
     * 清空所有锁
     */
    public static void clearAllLocks() {
        // 清空本地锁
        if (lockConfig.isEnableLocalLock()) {
            localLocks.clear();
            log.info("本地锁已清空");
        }
        
        // TODO: 清空Redis锁
    }
}