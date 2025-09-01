package com.ecommerce.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 缓存工具类
 * 提供基于内存的缓存功能，支持过期时间、容量限制、统计信息等
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class CacheUtils {
    
    private static final Logger log = LoggerFactory.getLogger(CacheUtils.class);
    
    // ==================== 常量定义 ====================
    
    /** 默认缓存容量 */
    private static final int DEFAULT_CAPACITY = 1000;
    
    /** 默认过期时间（毫秒） */
    private static final long DEFAULT_EXPIRE_TIME = 30 * 60 * 1000L; // 30分钟
    
    /** 清理任务执行间隔（毫秒） */
    private static final long CLEANUP_INTERVAL = 5 * 60 * 1000L; // 5分钟
    
    /** 默认缓存名称 */
    private static final String DEFAULT_CACHE_NAME = "default";
    
    // ==================== 静态变量 ====================
    
    /** 缓存实例映射 */
    private static final Map<String, Cache<Object, Object>> CACHE_MAP = new ConcurrentHashMap<>();
    
    /** 定时清理任务调度器 */
    private static final ScheduledExecutorService CLEANUP_EXECUTOR = 
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "cache-cleanup-thread");
            thread.setDaemon(true);
            return thread;
        });
    
    /** 默认缓存实例 */
    private static volatile Cache<Object, Object> defaultCache;
    
    // ==================== 内部类 ====================
    
    /**
     * 缓存配置
     */
    public static class CacheConfig {
        /** 最大容量 */
        private int maxSize = DEFAULT_CAPACITY;
        /** 默认过期时间（毫秒） */
        private long defaultExpireTime = DEFAULT_EXPIRE_TIME;
        /** 是否启用统计 */
        private boolean enableStats = true;
        /** 是否启用自动清理 */
        private boolean enableAutoCleanup = true;
        
        public CacheConfig() {}
        
        public CacheConfig(int maxSize, long defaultExpireTime) {
            this.maxSize = maxSize;
            this.defaultExpireTime = defaultExpireTime;
        }
        
        // getter和setter方法
        public int getMaxSize() { return maxSize; }
        public CacheConfig setMaxSize(int maxSize) { this.maxSize = maxSize; return this; }
        public long getDefaultExpireTime() { return defaultExpireTime; }
        public CacheConfig setDefaultExpireTime(long defaultExpireTime) { this.defaultExpireTime = defaultExpireTime; return this; }
        public boolean isEnableStats() { return enableStats; }
        public CacheConfig setEnableStats(boolean enableStats) { this.enableStats = enableStats; return this; }
        public boolean isEnableAutoCleanup() { return enableAutoCleanup; }
        public CacheConfig setEnableAutoCleanup(boolean enableAutoCleanup) { this.enableAutoCleanup = enableAutoCleanup; return this; }
    }
    
    /**
     * 缓存项
     */
    private static class CacheItem<V> {
        /** 值 */
        private final V value;
        /** 创建时间 */
        private final long createTime;
        /** 过期时间 */
        private final long expireTime;
        /** 访问次数 */
        private volatile long accessCount;
        /** 最后访问时间 */
        private volatile long lastAccessTime;
        
        public CacheItem(V value, long expireTime) {
            this.value = value;
            this.createTime = System.currentTimeMillis();
            this.expireTime = expireTime;
            this.accessCount = 0;
            this.lastAccessTime = createTime;
        }
        
        /**
         * 是否已过期
         */
        public boolean isExpired() {
            return expireTime > 0 && System.currentTimeMillis() > expireTime;
        }
        
        /**
         * 访问缓存项
         */
        public V access() {
            accessCount++;
            lastAccessTime = System.currentTimeMillis();
            return value;
        }
        
        // getter方法
        public V getValue() { return value; }
        public long getCreateTime() { return createTime; }
        public long getExpireTime() { return expireTime; }
        public long getAccessCount() { return accessCount; }
        public long getLastAccessTime() { return lastAccessTime; }
    }
    
    /**
     * 缓存统计信息
     */
    public static class CacheStats {
        /** 缓存名称 */
        private final String cacheName;
        /** 当前大小 */
        private final int size;
        /** 最大容量 */
        private final int maxSize;
        /** 命中次数 */
        private final long hitCount;
        /** 未命中次数 */
        private final long missCount;
        /** 总请求次数 */
        private final long requestCount;
        /** 命中率 */
        private final double hitRate;
        /** 过期清理次数 */
        private final long evictionCount;
        /** 创建时间 */
        private final LocalDateTime createTime;
        
        public CacheStats(String cacheName, int size, int maxSize, long hitCount, 
                         long missCount, long evictionCount, LocalDateTime createTime) {
            this.cacheName = cacheName;
            this.size = size;
            this.maxSize = maxSize;
            this.hitCount = hitCount;
            this.missCount = missCount;
            this.requestCount = hitCount + missCount;
            this.hitRate = requestCount > 0 ? (double) hitCount / requestCount : 0.0;
            this.evictionCount = evictionCount;
            this.createTime = createTime;
        }
        
        // getter方法
        public String getCacheName() { return cacheName; }
        public int getSize() { return size; }
        public int getMaxSize() { return maxSize; }
        public long getHitCount() { return hitCount; }
        public long getMissCount() { return missCount; }
        public long getRequestCount() { return requestCount; }
        public double getHitRate() { return hitRate; }
        public long getEvictionCount() { return evictionCount; }
        public LocalDateTime getCreateTime() { return createTime; }
        
        @Override
        public String toString() {
            return String.format("CacheStats{cacheName='%s', size=%d, maxSize=%d, hitCount=%d, " +
                "missCount=%d, hitRate=%.2f%%, evictionCount=%d}", 
                cacheName, size, maxSize, hitCount, missCount, hitRate * 100, evictionCount);
        }
    }
    
    /**
     * 缓存实现
     */
    private static class Cache<K, V> {
        /** 缓存名称 */
        private final String name;
        /** 缓存配置 */
        private final CacheConfig config;
        /** 缓存数据 */
        private final Map<K, CacheItem<V>> cache;
        /** 访问顺序队列（LRU） */
        private final LinkedHashMap<K, Long> accessOrder;
        /** 统计信息 */
        private final AtomicLong hitCount = new AtomicLong(0);
        private final AtomicLong missCount = new AtomicLong(0);
        private final AtomicLong evictionCount = new AtomicLong(0);
        /** 创建时间 */
        private final LocalDateTime createTime;
        /** 读写锁 */
        private final ReadWriteLock lock = new ReentrantReadWriteLock();
        
        public Cache(String name, CacheConfig config) {
            this.name = name;
            this.config = config;
            this.cache = new ConcurrentHashMap<>();
            this.accessOrder = new LinkedHashMap<K, Long>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<K, Long> eldest) {
                    return size() > config.getMaxSize();
                }
            };
            this.createTime = LocalDateTime.now();
            
            // 启动定时清理任务
            if (config.isEnableAutoCleanup()) {
                startCleanupTask();
            }
        }
        
        /**
         * 放入缓存
         */
        public void put(K key, V value) {
            put(key, value, config.getDefaultExpireTime());
        }
        
        /**
         * 放入缓存（指定过期时间）
         */
        public void put(K key, V value, long expireTime) {
            if (key == null) {
                return;
            }
            
            long expireTimestamp = expireTime > 0 ? System.currentTimeMillis() + expireTime : 0;
            CacheItem<V> item = new CacheItem<>(value, expireTimestamp);
            
            lock.writeLock().lock();
            try {
                // 检查容量限制
                if (cache.size() >= config.getMaxSize() && !cache.containsKey(key)) {
                    evictLRU();
                }
                
                cache.put(key, item);
                accessOrder.put(key, System.currentTimeMillis());
            } finally {
                lock.writeLock().unlock();
            }
        }
        
        /**
         * 获取缓存
         */
        public V get(K key) {
            if (key == null) {
                return null;
            }
            
            lock.readLock().lock();
            try {
                CacheItem<V> item = cache.get(key);
                if (item == null) {
                    if (config.isEnableStats()) {
                        missCount.incrementAndGet();
                    }
                    return null;
                }
                
                // 检查是否过期
                if (item.isExpired()) {
                    lock.readLock().unlock();
                    lock.writeLock().lock();
                    try {
                        cache.remove(key);
                        accessOrder.remove(key);
                        if (config.isEnableStats()) {
                            missCount.incrementAndGet();
                            evictionCount.incrementAndGet();
                        }
                        return null;
                    } finally {
                        lock.readLock().lock();
                        lock.writeLock().unlock();
                    }
                }
                
                // 更新访问顺序
                accessOrder.put(key, System.currentTimeMillis());
                
                if (config.isEnableStats()) {
                    hitCount.incrementAndGet();
                }
                
                return item.access();
            } finally {
                lock.readLock().unlock();
            }
        }
        
        /**
         * 获取缓存（如果不存在则加载）
         */
        public V get(K key, Function<K, V> loader) {
            V value = get(key);
            if (value == null && loader != null) {
                value = loader.apply(key);
                if (value != null) {
                    put(key, value);
                }
            }
            return value;
        }
        
        /**
         * 获取缓存（如果不存在则加载，指定过期时间）
         */
        public V get(K key, Function<K, V> loader, long expireTime) {
            V value = get(key);
            if (value == null && loader != null) {
                value = loader.apply(key);
                if (value != null) {
                    put(key, value, expireTime);
                }
            }
            return value;
        }
        
        /**
         * 移除缓存
         */
        public V remove(K key) {
            if (key == null) {
                return null;
            }
            
            lock.writeLock().lock();
            try {
                CacheItem<V> item = cache.remove(key);
                accessOrder.remove(key);
                return item != null ? item.getValue() : null;
            } finally {
                lock.writeLock().unlock();
            }
        }
        
        /**
         * 检查是否包含键
         */
        public boolean containsKey(K key) {
            if (key == null) {
                return false;
            }
            
            lock.readLock().lock();
            try {
                CacheItem<V> item = cache.get(key);
                return item != null && !item.isExpired();
            } finally {
                lock.readLock().unlock();
            }
        }
        
        /**
         * 获取缓存大小
         */
        public int size() {
            lock.readLock().lock();
            try {
                return cache.size();
            } finally {
                lock.readLock().unlock();
            }
        }
        
        /**
         * 检查是否为空
         */
        public boolean isEmpty() {
            return size() == 0;
        }
        
        /**
         * 清空缓存
         */
        public void clear() {
            lock.writeLock().lock();
            try {
                cache.clear();
                accessOrder.clear();
            } finally {
                lock.writeLock().unlock();
            }
        }
        
        /**
         * 获取所有键
         */
        public Set<K> keySet() {
            lock.readLock().lock();
            try {
                return new HashSet<>(cache.keySet());
            } finally {
                lock.readLock().unlock();
            }
        }
        
        /**
         * 获取统计信息
         */
        public CacheStats getStats() {
            lock.readLock().lock();
            try {
                return new CacheStats(
                    name,
                    cache.size(),
                    config.getMaxSize(),
                    hitCount.get(),
                    missCount.get(),
                    evictionCount.get(),
                    createTime
                );
            } finally {
                lock.readLock().unlock();
            }
        }
        
        /**
         * 清理过期缓存
         */
        public void cleanupExpired() {
            lock.writeLock().lock();
            try {
                Iterator<Map.Entry<K, CacheItem<V>>> iterator = cache.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<K, CacheItem<V>> entry = iterator.next();
                    if (entry.getValue().isExpired()) {
                        iterator.remove();
                        accessOrder.remove(entry.getKey());
                        if (config.isEnableStats()) {
                            evictionCount.incrementAndGet();
                        }
                    }
                }
            } finally {
                lock.writeLock().unlock();
            }
        }
        
        /**
         * LRU淘汰
         */
        private void evictLRU() {
            if (!accessOrder.isEmpty()) {
                K eldestKey = accessOrder.keySet().iterator().next();
                cache.remove(eldestKey);
                accessOrder.remove(eldestKey);
                if (config.isEnableStats()) {
                    evictionCount.incrementAndGet();
                }
            }
        }
        
        /**
         * 启动清理任务
         */
        private void startCleanupTask() {
            CLEANUP_EXECUTOR.scheduleWithFixedDelay(
                this::cleanupExpired,
                CLEANUP_INTERVAL,
                CLEANUP_INTERVAL,
                TimeUnit.MILLISECONDS
            );
        }
    }
    
    // ==================== 静态方法 ====================
    
    /**
     * 获取默认缓存实例
     */
    private static Cache<Object, Object> getDefaultCache() {
        if (defaultCache == null) {
            synchronized (CacheUtils.class) {
                if (defaultCache == null) {
                    defaultCache = new Cache<>(DEFAULT_CACHE_NAME, new CacheConfig());
                }
            }
        }
        return defaultCache;
    }
    
    /**
     * 获取指定名称的缓存实例
     */
    @SuppressWarnings("unchecked")
    public static <K, V> Cache<K, V> getCache(String name) {
        return (Cache<K, V>) CACHE_MAP.computeIfAbsent(name, 
            n -> new Cache<>(n, new CacheConfig()));
    }
    
    /**
     * 获取指定名称和配置的缓存实例
     */
    @SuppressWarnings("unchecked")
    public static <K, V> Cache<K, V> getCache(String name, CacheConfig config) {
        return (Cache<K, V>) CACHE_MAP.computeIfAbsent(name, 
            n -> new Cache<>(n, config));
    }
    
    /**
     * 移除缓存实例
     */
    public static void removeCache(String name) {
        Cache<Object, Object> cache = CACHE_MAP.remove(name);
        if (cache != null) {
            cache.clear();
        }
    }
    
    /**
     * 获取所有缓存名称
     */
    public static Set<String> getCacheNames() {
        Set<String> names = new HashSet<>(CACHE_MAP.keySet());
        if (defaultCache != null) {
            names.add(DEFAULT_CACHE_NAME);
        }
        return names;
    }
    
    // ==================== 默认缓存操作方法 ====================
    
    /**
     * 放入默认缓存
     */
    public static void put(Object key, Object value) {
        getDefaultCache().put(key, value);
    }
    
    /**
     * 放入默认缓存（指定过期时间）
     */
    public static void put(Object key, Object value, long expireTime) {
        getDefaultCache().put(key, value, expireTime);
    }
    
    /**
     * 从默认缓存获取
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(Object key) {
        return (T) getDefaultCache().get(key);
    }
    
    /**
     * 从默认缓存获取（如果不存在则加载）
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(Object key, Function<Object, T> loader) {
        return (T) getDefaultCache().get(key, k -> loader.apply(k));
    }
    
    /**
     * 从默认缓存获取（如果不存在则加载，指定过期时间）
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(Object key, Function<Object, T> loader, long expireTime) {
        return (T) getDefaultCache().get(key, k -> loader.apply(k), expireTime);
    }
    
    /**
     * 从默认缓存移除
     */
    @SuppressWarnings("unchecked")
    public static <T> T remove(Object key) {
        return (T) getDefaultCache().remove(key);
    }
    
    /**
     * 检查默认缓存是否包含键
     */
    public static boolean containsKey(Object key) {
        return getDefaultCache().containsKey(key);
    }
    
    /**
     * 获取默认缓存大小
     */
    public static int size() {
        return getDefaultCache().size();
    }
    
    /**
     * 检查默认缓存是否为空
     */
    public static boolean isEmpty() {
        return getDefaultCache().isEmpty();
    }
    
    /**
     * 清空默认缓存
     */
    public static void clear() {
        getDefaultCache().clear();
    }
    
    /**
     * 获取默认缓存的所有键
     */
    public static Set<Object> keySet() {
        return getDefaultCache().keySet();
    }
    
    /**
     * 获取默认缓存统计信息
     */
    public static CacheStats getStats() {
        return getDefaultCache().getStats();
    }
    
    /**
     * 清理默认缓存过期项
     */
    public static void cleanupExpired() {
        getDefaultCache().cleanupExpired();
    }
    
    // ==================== 批量操作方法 ====================
    
    /**
     * 批量放入缓存
     */
    public static void putAll(String cacheName, Map<?, ?> map) {
        if (map == null || map.isEmpty()) {
            return;
        }
        
        Cache<Object, Object> cache = getCache(cacheName);
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            cache.put(entry.getKey(), entry.getValue());
        }
    }
    
    /**
     * 批量获取缓存
     */
    public static Map<Object, Object> getAll(String cacheName, Collection<?> keys) {
        if (keys == null || keys.isEmpty()) {
            return new HashMap<>();
        }
        
        Cache<Object, Object> cache = getCache(cacheName);
        Map<Object, Object> result = new HashMap<>();
        for (Object key : keys) {
            Object value = cache.get(key);
            if (value != null) {
                result.put(key, value);
            }
        }
        return result;
    }
    
    /**
     * 批量移除缓存
     */
    public static void removeAll(String cacheName, Collection<?> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        
        Cache<Object, Object> cache = getCache(cacheName);
        for (Object key : keys) {
            cache.remove(key);
        }
    }
    
    // ==================== 统计和监控方法 ====================
    
    /**
     * 获取所有缓存的统计信息
     */
    public static List<CacheStats> getAllStats() {
        List<CacheStats> statsList = new ArrayList<>();
        
        // 默认缓存
        if (defaultCache != null) {
            statsList.add(defaultCache.getStats());
        }
        
        // 命名缓存
        for (Cache<Object, Object> cache : CACHE_MAP.values()) {
            statsList.add(cache.getStats());
        }
        
        return statsList;
    }
    
    /**
     * 清理所有缓存的过期项
     */
    public static void cleanupAllExpired() {
        if (defaultCache != null) {
            defaultCache.cleanupExpired();
        }
        
        for (Cache<Object, Object> cache : CACHE_MAP.values()) {
            cache.cleanupExpired();
        }
    }
    
    /**
     * 清空所有缓存
     */
    public static void clearAll() {
        if (defaultCache != null) {
            defaultCache.clear();
        }
        
        for (Cache<Object, Object> cache : CACHE_MAP.values()) {
            cache.clear();
        }
    }
    
    /**
     * 获取缓存总体信息
     */
    public static String getCacheInfo() {
        StringBuilder info = new StringBuilder();
        info.append("缓存总体信息:\n");
        info.append(String.format("缓存实例数量: %d\n", CACHE_MAP.size() + (defaultCache != null ? 1 : 0)));
        
        List<CacheStats> statsList = getAllStats();
        for (CacheStats stats : statsList) {
            info.append(String.format("- %s\n", stats.toString()));
        }
        
        return info.toString();
    }
    
    // ==================== 业务相关缓存方法 ====================
    
    /**
     * 缓存用户信息
     */
    public static void cacheUser(Long userId, Object userInfo) {
        put("user:" + userId, userInfo, 60 * 60 * 1000L); // 1小时
    }
    
    /**
     * 获取缓存的用户信息
     */
    @SuppressWarnings("unchecked")
    public static <T> T getCachedUser(Long userId) {
        return (T) get("user:" + userId);
    }
    
    /**
     * 移除用户缓存
     */
    public static void removeUserCache(Long userId) {
        remove("user:" + userId);
    }
    
    /**
     * 缓存商品信息
     */
    public static void cacheProduct(Long productId, Object productInfo) {
        put("product:" + productId, productInfo, 30 * 60 * 1000L); // 30分钟
    }
    
    /**
     * 获取缓存的商品信息
     */
    @SuppressWarnings("unchecked")
    public static <T> T getCachedProduct(Long productId) {
        return (T) get("product:" + productId);
    }
    
    /**
     * 移除商品缓存
     */
    public static void removeProductCache(Long productId) {
        remove("product:" + productId);
    }
    
    /**
     * 缓存验证码
     */
    public static void cacheVerificationCode(String key, String code) {
        put("verification:" + key, code, 5 * 60 * 1000L); // 5分钟
    }
    
    /**
     * 获取验证码
     */
    public static String getVerificationCode(String key) {
        return get("verification:" + key);
    }
    
    /**
     * 移除验证码
     */
    public static void removeVerificationCode(String key) {
        remove("verification:" + key);
    }
    
    /**
     * 缓存会话信息
     */
    public static void cacheSession(String sessionId, Object sessionInfo) {
        put("session:" + sessionId, sessionInfo, 2 * 60 * 60 * 1000L); // 2小时
    }
    
    /**
     * 获取会话信息
     */
    @SuppressWarnings("unchecked")
    public static <T> T getSession(String sessionId) {
        return (T) get("session:" + sessionId);
    }
    
    /**
     * 移除会话缓存
     */
    public static void removeSession(String sessionId) {
        remove("session:" + sessionId);
    }
    
    /**
     * 缓存配置信息
     */
    public static void cacheConfig(String configKey, Object configValue) {
        put("config:" + configKey, configValue, 24 * 60 * 60 * 1000L); // 24小时
    }
    
    /**
     * 获取配置信息
     */
    @SuppressWarnings("unchecked")
    public static <T> T getConfig(String configKey) {
        return (T) get("config:" + configKey);
    }
    
    /**
     * 获取配置信息（如果不存在则加载）
     */
    @SuppressWarnings("unchecked")
    public static <T> T getConfig(String configKey, Supplier<T> loader) {
        return (T) get("config:" + configKey, k -> loader.get());
    }
    
    /**
     * 移除配置缓存
     */
    public static void removeConfig(String configKey) {
        remove("config:" + configKey);
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        // 注册JVM关闭钩子
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("正在关闭缓存清理任务...");
            CLEANUP_EXECUTOR.shutdown();
            try {
                if (!CLEANUP_EXECUTOR.awaitTermination(5, TimeUnit.SECONDS)) {
                    CLEANUP_EXECUTOR.shutdownNow();
                }
            } catch (InterruptedException e) {
                CLEANUP_EXECUTOR.shutdownNow();
                Thread.currentThread().interrupt();
            }
            log.info("缓存清理任务已关闭");
        }));
        
        log.info("CacheUtils工具类初始化完成");
    }
    
    // ==================== 私有构造方法 ====================
    
    /**
     * 私有构造方法，防止实例化
     */
    private CacheUtils() {
        throw new UnsupportedOperationException("CacheUtils是工具类，不能被实例化");
    }
}