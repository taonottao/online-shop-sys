package com.ecommerce.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.pattern.CronPattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

/**
 * 定时任务工具类
 * 提供定时任务的创建、管理、监控等功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class ScheduleUtils {

    private static final Logger log = LoggerFactory.getLogger(ScheduleUtils.class);

    // ==================== 常量定义 ====================

    /**
     * 默认线程池大小
     */
    public static final int DEFAULT_CORE_POOL_SIZE = 5;
    public static final int DEFAULT_MAX_POOL_SIZE = 20;
    public static final long DEFAULT_KEEP_ALIVE_TIME = 60L;

    /**
     * 任务状态
     */
    public static final String STATUS_WAITING = "WAITING";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    /**
     * 常用Cron表达式
     */
    public static final String CRON_EVERY_SECOND = "* * * * * ?";
    public static final String CRON_EVERY_MINUTE = "0 * * * * ?";
    public static final String CRON_EVERY_HOUR = "0 0 * * * ?";
    public static final String CRON_EVERY_DAY = "0 0 0 * * ?";
    public static final String CRON_EVERY_WEEK = "0 0 0 ? * MON";
    public static final String CRON_EVERY_MONTH = "0 0 0 1 * ?";
    public static final String CRON_EVERY_YEAR = "0 0 0 1 1 ?";

    // ==================== 静态变量 ====================

    /**
     * 线程池执行器
     */
    private static ScheduledExecutorService scheduledExecutor;
    
    /**
     * 任务注册表
     */
    private static final Map<String, ScheduledTask> taskRegistry = new ConcurrentHashMap<>();
    
    /**
     * 任务执行历史
     */
    private static final Map<String, List<TaskExecution>> executionHistory = new ConcurrentHashMap<>();

    // ==================== 内部类定义 ====================

    /**
     * 定时任务配置
     */
    public static class TaskConfig {
        private String taskId;
        private String taskName;
        private String description;
        private String cronExpression;
        private long delay;
        private long period;
        private TimeUnit timeUnit;
        private boolean enabled;
        private int maxRetries;
        private long retryDelay;
        private boolean allowConcurrent;
        private int timeout;
        private Map<String, Object> parameters;
        private String group;
        private int priority;

        // 构造方法
        public TaskConfig() {
            this.enabled = true;
            this.maxRetries = 0;
            this.retryDelay = 1000L;
            this.allowConcurrent = false;
            this.timeout = 0;
            this.parameters = new HashMap<>();
            this.group = "default";
            this.priority = 5;
            this.timeUnit = TimeUnit.MILLISECONDS;
        }

        // Getters and Setters
        public String getTaskId() { return taskId; }
        public TaskConfig setTaskId(String taskId) { this.taskId = taskId; return this; }
        public String getTaskName() { return taskName; }
        public TaskConfig setTaskName(String taskName) { this.taskName = taskName; return this; }
        public String getDescription() { return description; }
        public TaskConfig setDescription(String description) { this.description = description; return this; }
        public String getCronExpression() { return cronExpression; }
        public TaskConfig setCronExpression(String cronExpression) { this.cronExpression = cronExpression; return this; }
        public long getDelay() { return delay; }
        public TaskConfig setDelay(long delay) { this.delay = delay; return this; }
        public long getPeriod() { return period; }
        public TaskConfig setPeriod(long period) { this.period = period; return this; }
        public TimeUnit getTimeUnit() { return timeUnit; }
        public TaskConfig setTimeUnit(TimeUnit timeUnit) { this.timeUnit = timeUnit; return this; }
        public boolean isEnabled() { return enabled; }
        public TaskConfig setEnabled(boolean enabled) { this.enabled = enabled; return this; }
        public int getMaxRetries() { return maxRetries; }
        public TaskConfig setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; return this; }
        public long getRetryDelay() { return retryDelay; }
        public TaskConfig setRetryDelay(long retryDelay) { this.retryDelay = retryDelay; return this; }
        public boolean isAllowConcurrent() { return allowConcurrent; }
        public TaskConfig setAllowConcurrent(boolean allowConcurrent) { this.allowConcurrent = allowConcurrent; return this; }
        public int getTimeout() { return timeout; }
        public TaskConfig setTimeout(int timeout) { this.timeout = timeout; return this; }
        public Map<String, Object> getParameters() { return parameters; }
        public TaskConfig setParameters(Map<String, Object> parameters) { this.parameters = parameters; return this; }
        public TaskConfig addParameter(String key, Object value) { this.parameters.put(key, value); return this; }
        public String getGroup() { return group; }
        public TaskConfig setGroup(String group) { this.group = group; return this; }
        public int getPriority() { return priority; }
        public TaskConfig setPriority(int priority) { this.priority = priority; return this; }
    }

    /**
     * 定时任务
     */
    public static class ScheduledTask {
        private TaskConfig config;
        private Runnable task;
        private ScheduledFuture<?> future;
        private String status;
        private LocalDateTime createTime;
        private LocalDateTime lastExecuteTime;
        private LocalDateTime nextExecuteTime;
        private int executeCount;
        private int successCount;
        private int failureCount;
        private String lastError;
        private boolean running;

        // 构造方法
        public ScheduledTask(TaskConfig config, Runnable task) {
            this.config = config;
            this.task = task;
            this.status = STATUS_WAITING;
            this.createTime = LocalDateTime.now();
            this.executeCount = 0;
            this.successCount = 0;
            this.failureCount = 0;
            this.running = false;
        }

        // Getters and Setters
        public TaskConfig getConfig() { return config; }
        public void setConfig(TaskConfig config) { this.config = config; }
        public Runnable getTask() { return task; }
        public void setTask(Runnable task) { this.task = task; }
        public ScheduledFuture<?> getFuture() { return future; }
        public void setFuture(ScheduledFuture<?> future) { this.future = future; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDateTime getCreateTime() { return createTime; }
        public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
        public LocalDateTime getLastExecuteTime() { return lastExecuteTime; }
        public void setLastExecuteTime(LocalDateTime lastExecuteTime) { this.lastExecuteTime = lastExecuteTime; }
        public LocalDateTime getNextExecuteTime() { return nextExecuteTime; }
        public void setNextExecuteTime(LocalDateTime nextExecuteTime) { this.nextExecuteTime = nextExecuteTime; }
        public int getExecuteCount() { return executeCount; }
        public void setExecuteCount(int executeCount) { this.executeCount = executeCount; }
        public int getSuccessCount() { return successCount; }
        public void setSuccessCount(int successCount) { this.successCount = successCount; }
        public int getFailureCount() { return failureCount; }
        public void setFailureCount(int failureCount) { this.failureCount = failureCount; }
        public String getLastError() { return lastError; }
        public void setLastError(String lastError) { this.lastError = lastError; }
        public boolean isRunning() { return running; }
        public void setRunning(boolean running) { this.running = running; }

        // 工具方法
        public void incrementExecuteCount() { this.executeCount++; }
        public void incrementSuccessCount() { this.successCount++; }
        public void incrementFailureCount() { this.failureCount++; }
        public double getSuccessRate() {
            return executeCount > 0 ? (double) successCount / executeCount * 100 : 0;
        }
    }

    /**
     * 任务执行记录
     */
    public static class TaskExecution {
        private String taskId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private long duration;
        private String status;
        private String result;
        private String error;
        private Map<String, Object> context;

        // 构造方法
        public TaskExecution(String taskId) {
            this.taskId = taskId;
            this.startTime = LocalDateTime.now();
            this.context = new HashMap<>();
        }

        // Getters and Setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public long getDuration() { return duration; }
        public void setDuration(long duration) { this.duration = duration; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public Map<String, Object> getContext() { return context; }
        public void setContext(Map<String, Object> context) { this.context = context; }
        public void addContext(String key, Object value) { this.context.put(key, value); }

        // 完成执行
        public void complete(String status, String result, String error) {
            this.endTime = LocalDateTime.now();
            this.duration = java.time.Duration.between(startTime, endTime).toMillis();
            this.status = status;
            this.result = result;
            this.error = error;
        }
    }

    /**
     * 任务执行器接口
     */
    @FunctionalInterface
    public interface TaskExecutor {
        void execute(TaskConfig config) throws Exception;
    }

    // ==================== 初始化方法 ====================

    /**
     * 初始化线程池
     */
    public static synchronized void init() {
        init(DEFAULT_CORE_POOL_SIZE, DEFAULT_MAX_POOL_SIZE);
    }

    /**
     * 初始化线程池
     * 
     * @param corePoolSize 核心线程数
     * @param maxPoolSize  最大线程数
     */
    public static synchronized void init(int corePoolSize, int maxPoolSize) {
        if (scheduledExecutor == null || scheduledExecutor.isShutdown()) {
            scheduledExecutor = new ScheduledThreadPoolExecutor(
                    corePoolSize,
                    new ThreadFactory() {
                        private int counter = 0;
                        @Override
                        public Thread newThread(Runnable r) {
                            Thread thread = new Thread(r, "ScheduleUtils-" + (++counter));
                            thread.setDaemon(true);
                            return thread;
                        }
                    },
                    new ThreadPoolExecutor.CallerRunsPolicy()
            );
            
            log.info("定时任务线程池初始化完成: corePoolSize={}, maxPoolSize={}", corePoolSize, maxPoolSize);
        }
    }

    /**
     * 关闭线程池
     */
    public static synchronized void shutdown() {
        if (scheduledExecutor != null && !scheduledExecutor.isShutdown()) {
            // 取消所有任务
            taskRegistry.values().forEach(task -> {
                if (task.getFuture() != null) {
                    task.getFuture().cancel(true);
                }
            });
            
            scheduledExecutor.shutdown();
            try {
                if (!scheduledExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    scheduledExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduledExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            
            taskRegistry.clear();
            executionHistory.clear();
            
            log.info("定时任务线程池已关闭");
        }
    }

    // ==================== 任务调度方法 ====================

    /**
     * 延迟执行任务
     * 
     * @param task  任务
     * @param delay 延迟时间
     * @param unit  时间单位
     * @return 任务Future
     */
    public static ScheduledFuture<?> schedule(Runnable task, long delay, TimeUnit unit) {
        ensureInitialized();
        return scheduledExecutor.schedule(task, delay, unit);
    }

    /**
     * 固定频率执行任务
     * 
     * @param task         任务
     * @param initialDelay 初始延迟
     * @param period       执行周期
     * @param unit         时间单位
     * @return 任务Future
     */
    public static ScheduledFuture<?> scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        ensureInitialized();
        return scheduledExecutor.scheduleAtFixedRate(task, initialDelay, period, unit);
    }

    /**
     * 固定延迟执行任务
     * 
     * @param task         任务
     * @param initialDelay 初始延迟
     * @param delay        延迟时间
     * @param unit         时间单位
     * @return 任务Future
     */
    public static ScheduledFuture<?> scheduleWithFixedDelay(Runnable task, long initialDelay, long delay, TimeUnit unit) {
        ensureInitialized();
        return scheduledExecutor.scheduleWithFixedDelay(task, initialDelay, delay, unit);
    }

    /**
     * 添加定时任务
     * 
     * @param config   任务配置
     * @param executor 任务执行器
     * @return 任务ID
     */
    public static String addTask(TaskConfig config, TaskExecutor executor) {
        ensureInitialized();
        
        if (StrUtil.isBlank(config.getTaskId())) {
            config.setTaskId(generateTaskId());
        }
        
        // 创建包装的任务
        Runnable wrappedTask = createWrappedTask(config, executor);
        ScheduledTask scheduledTask = new ScheduledTask(config, wrappedTask);
        
        // 根据配置调度任务
        ScheduledFuture<?> future = scheduleTask(scheduledTask);
        scheduledTask.setFuture(future);
        
        // 注册任务
        taskRegistry.put(config.getTaskId(), scheduledTask);
        
        log.info("添加定时任务: taskId={}, taskName={}", config.getTaskId(), config.getTaskName());
        return config.getTaskId();
    }

    /**
     * 添加Cron任务
     * 
     * @param taskId         任务ID
     * @param cronExpression Cron表达式
     * @param executor       任务执行器
     * @return 任务ID
     */
    public static String addCronTask(String taskId, String cronExpression, TaskExecutor executor) {
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setCronExpression(cronExpression);
        return addTask(config, executor);
    }

    /**
     * 添加固定频率任务
     * 
     * @param taskId       任务ID
     * @param initialDelay 初始延迟
     * @param period       执行周期
     * @param unit         时间单位
     * @param executor     任务执行器
     * @return 任务ID
     */
    public static String addFixedRateTask(String taskId, long initialDelay, long period, TimeUnit unit, TaskExecutor executor) {
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setDelay(initialDelay)
                .setPeriod(period)
                .setTimeUnit(unit);
        return addTask(config, executor);
    }

    /**
     * 添加固定延迟任务
     * 
     * @param taskId       任务ID
     * @param initialDelay 初始延迟
     * @param delay        延迟时间
     * @param unit         时间单位
     * @param executor     任务执行器
     * @return 任务ID
     */
    public static String addFixedDelayTask(String taskId, long initialDelay, long delay, TimeUnit unit, TaskExecutor executor) {
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setDelay(initialDelay)
                .setPeriod(delay)
                .setTimeUnit(unit);
        return addTask(config, executor);
    }

    // ==================== 任务管理方法 ====================

    /**
     * 移除任务
     * 
     * @param taskId 任务ID
     * @return 是否成功
     */
    public static boolean removeTask(String taskId) {
        ScheduledTask task = taskRegistry.get(taskId);
        if (task != null) {
            if (task.getFuture() != null) {
                task.getFuture().cancel(true);
            }
            taskRegistry.remove(taskId);
            log.info("移除定时任务: taskId={}", taskId);
            return true;
        }
        return false;
    }

    /**
     * 暂停任务
     * 
     * @param taskId 任务ID
     * @return 是否成功
     */
    public static boolean pauseTask(String taskId) {
        ScheduledTask task = taskRegistry.get(taskId);
        if (task != null) {
            task.getConfig().setEnabled(false);
            task.setStatus("PAUSED");
            log.info("暂停定时任务: taskId={}", taskId);
            return true;
        }
        return false;
    }

    /**
     * 恢复任务
     * 
     * @param taskId 任务ID
     * @return 是否成功
     */
    public static boolean resumeTask(String taskId) {
        ScheduledTask task = taskRegistry.get(taskId);
        if (task != null) {
            task.getConfig().setEnabled(true);
            task.setStatus(STATUS_WAITING);
            log.info("恢复定时任务: taskId={}", taskId);
            return true;
        }
        return false;
    }

    /**
     * 立即执行任务
     * 
     * @param taskId 任务ID
     * @return 是否成功
     */
    public static boolean executeTask(String taskId) {
        ScheduledTask task = taskRegistry.get(taskId);
        if (task != null) {
            scheduledExecutor.execute(task.getTask());
            log.info("立即执行定时任务: taskId={}", taskId);
            return true;
        }
        return false;
    }

    /**
     * 获取任务信息
     * 
     * @param taskId 任务ID
     * @return 任务信息
     */
    public static ScheduledTask getTask(String taskId) {
        return taskRegistry.get(taskId);
    }

    /**
     * 获取所有任务
     * 
     * @return 任务列表
     */
    public static List<ScheduledTask> getAllTasks() {
        return new ArrayList<>(taskRegistry.values());
    }

    /**
     * 获取指定组的任务
     * 
     * @param group 组名
     * @return 任务列表
     */
    public static List<ScheduledTask> getTasksByGroup(String group) {
        return taskRegistry.values().stream()
                .filter(task -> group.equals(task.getConfig().getGroup()))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取任务执行历史
     * 
     * @param taskId 任务ID
     * @return 执行历史
     */
    public static List<TaskExecution> getExecutionHistory(String taskId) {
        return executionHistory.getOrDefault(taskId, new ArrayList<>());
    }

    // ==================== Cron表达式工具 ====================

    /**
     * 验证Cron表达式
     * 
     * @param cronExpression Cron表达式
     * @return 是否有效
     */
    public static boolean isValidCron(String cronExpression) {
        try {
            new CronPattern(cronExpression);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取Cron表达式的下次执行时间
     * 
     * @param cronExpression Cron表达式
     * @return 下次执行时间
     */
    public static Date getNextExecutionTime(String cronExpression) {
        try {
            CronPattern pattern = new CronPattern(cronExpression);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            Calendar nextCalendar = pattern.nextMatchAfter(calendar);
            return nextCalendar != null ? nextCalendar.getTime() : null;
        } catch (Exception e) {
            log.error("获取Cron下次执行时间失败: {}", cronExpression, e);
            return null;
        }
    }

    /**
     * 获取Cron表达式的前N次执行时间
     * 
     * @param cronExpression Cron表达式
     * @param count          次数
     * @return 执行时间列表
     */
    public static List<Date> getNextExecutionTimes(String cronExpression, int count) {
        List<Date> times = new ArrayList<>();
        try {
            CronPattern pattern = new CronPattern(cronExpression);
            Calendar current = Calendar.getInstance();
            current.setTime(new Date());
            for (int i = 0; i < count; i++) {
                Calendar nextCalendar = pattern.nextMatchAfter(current);
                if (nextCalendar != null) {
                    Date nextTime = nextCalendar.getTime();
                    times.add(nextTime);
                    current.setTime(nextTime);
                } else {
                    break;
                }
            }
        } catch (Exception e) {
            log.error("获取Cron执行时间列表失败: {}", cronExpression, e);
        }
        return times;
    }

    /**
     * 构建Cron表达式
     * 
     * @param second     秒（0-59）
     * @param minute     分（0-59）
     * @param hour       时（0-23）
     * @param dayOfMonth 日（1-31）
     * @param month      月（1-12）
     * @param dayOfWeek  周（1-7，1=周日）
     * @return Cron表达式
     */
    public static String buildCron(String second, String minute, String hour, 
                                   String dayOfMonth, String month, String dayOfWeek) {
        return String.format("%s %s %s %s %s %s", 
                StrUtil.blankToDefault(second, "0"),
                StrUtil.blankToDefault(minute, "*"),
                StrUtil.blankToDefault(hour, "*"),
                StrUtil.blankToDefault(dayOfMonth, "*"),
                StrUtil.blankToDefault(month, "*"),
                StrUtil.blankToDefault(dayOfWeek, "?"));
    }

    // ==================== 私有方法 ====================

    /**
     * 确保线程池已初始化
     */
    private static void ensureInitialized() {
        if (scheduledExecutor == null || scheduledExecutor.isShutdown()) {
            init();
        }
    }

    /**
     * 生成任务ID
     * 
     * @return 任务ID
     */
    private static String generateTaskId() {
        return "task_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }

    /**
     * 创建包装的任务
     * 
     * @param config   任务配置
     * @param executor 任务执行器
     * @return 包装的任务
     */
    private static Runnable createWrappedTask(TaskConfig config, TaskExecutor executor) {
        return () -> {
            ScheduledTask scheduledTask = taskRegistry.get(config.getTaskId());
            if (scheduledTask == null || !config.isEnabled()) {
                return;
            }

            // 检查并发控制
            if (!config.isAllowConcurrent() && scheduledTask.isRunning()) {
                log.warn("任务正在运行，跳过本次执行: taskId={}", config.getTaskId());
                return;
            }

            TaskExecution execution = new TaskExecution(config.getTaskId());
            execution.setStatus(STATUS_RUNNING);
            
            try {
                scheduledTask.setRunning(true);
                scheduledTask.setStatus(STATUS_RUNNING);
                scheduledTask.setLastExecuteTime(LocalDateTime.now());
                scheduledTask.incrementExecuteCount();

                // 执行任务（带超时控制）
                if (config.getTimeout() > 0) {
                    executeWithTimeout(config, executor, execution);
                } else {
                    executor.execute(config);
                }

                // 执行成功
                execution.complete(STATUS_COMPLETED, "执行成功", null);
                scheduledTask.setStatus(STATUS_COMPLETED);
                scheduledTask.incrementSuccessCount();
                scheduledTask.setLastError(null);

            } catch (Exception e) {
                // 执行失败
                String errorMsg = e.getMessage();
                execution.complete(STATUS_FAILED, null, errorMsg);
                scheduledTask.setStatus(STATUS_FAILED);
                scheduledTask.incrementFailureCount();
                scheduledTask.setLastError(errorMsg);
                
                log.error("任务执行失败: taskId={}, error={}", config.getTaskId(), errorMsg, e);
                
                // 重试逻辑
                if (config.getMaxRetries() > 0) {
                    retryTask(config, executor, 1);
                }
            } finally {
                scheduledTask.setRunning(false);
                
                // 记录执行历史
                recordExecution(config.getTaskId(), execution);
            }
        };
    }

    /**
     * 带超时的任务执行
     * 
     * @param config    任务配置
     * @param executor  任务执行器
     * @param execution 执行记录
     * @throws Exception 执行异常
     */
    private static void executeWithTimeout(TaskConfig config, TaskExecutor executor, TaskExecution execution) throws Exception {
        Future<Void> future = scheduledExecutor.submit(() -> {
            try {
                executor.execute(config);
                return null;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        
        try {
            future.get(config.getTimeout(), TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new RuntimeException("任务执行超时: " + config.getTimeout() + "秒");
        }
    }

    /**
     * 重试任务
     * 
     * @param config      任务配置
     * @param executor    任务执行器
     * @param retryCount  重试次数
     */
    private static void retryTask(TaskConfig config, TaskExecutor executor, int retryCount) {
        if (retryCount > config.getMaxRetries()) {
            log.error("任务重试次数已达上限: taskId={}, maxRetries={}", config.getTaskId(), config.getMaxRetries());
            return;
        }
        
        scheduledExecutor.schedule(() -> {
            try {
                log.info("重试任务: taskId={}, retryCount={}", config.getTaskId(), retryCount);
                executor.execute(config);
                
                // 重试成功
                ScheduledTask scheduledTask = taskRegistry.get(config.getTaskId());
                if (scheduledTask != null) {
                    scheduledTask.incrementSuccessCount();
                    scheduledTask.setLastError(null);
                }
                
            } catch (Exception e) {
                log.error("任务重试失败: taskId={}, retryCount={}", config.getTaskId(), retryCount, e);
                
                // 继续重试
                retryTask(config, executor, retryCount + 1);
            }
        }, config.getRetryDelay(), TimeUnit.MILLISECONDS);
    }

    /**
     * 调度任务
     * 
     * @param scheduledTask 定时任务
     * @return 任务Future
     */
    private static ScheduledFuture<?> scheduleTask(ScheduledTask scheduledTask) {
        TaskConfig config = scheduledTask.getConfig();
        
        if (StrUtil.isNotBlank(config.getCronExpression())) {
            // Cron表达式调度
            return scheduleCronTask(scheduledTask);
        } else if (config.getPeriod() > 0) {
            // 周期性调度
            return scheduledExecutor.scheduleAtFixedRate(
                    scheduledTask.getTask(),
                    config.getDelay(),
                    config.getPeriod(),
                    config.getTimeUnit()
            );
        } else {
            // 一次性调度
            return scheduledExecutor.schedule(
                    scheduledTask.getTask(),
                    config.getDelay(),
                    config.getTimeUnit()
            );
        }
    }

    /**
     * 调度Cron任务
     * 
     * @param scheduledTask 定时任务
     * @return 任务Future
     */
    private static ScheduledFuture<?> scheduleCronTask(ScheduledTask scheduledTask) {
        TaskConfig config = scheduledTask.getConfig();
        
        // 计算下次执行时间
        Date nextTime = getNextExecutionTime(config.getCronExpression());
        if (nextTime == null) {
            throw new IllegalArgumentException("无效的Cron表达式: " + config.getCronExpression());
        }
        
        long delay = nextTime.getTime() - System.currentTimeMillis();
        scheduledTask.setNextExecuteTime(DateUtil.toLocalDateTime(nextTime));
        
        // 创建递归调度的任务
        Runnable cronTask = new Runnable() {
            @Override
            public void run() {
                // 执行原任务
                scheduledTask.getTask().run();
                
                // 计算下次执行时间并重新调度
                Date next = getNextExecutionTime(config.getCronExpression());
                if (next != null) {
                    long nextDelay = next.getTime() - System.currentTimeMillis();
                    scheduledTask.setNextExecuteTime(DateUtil.toLocalDateTime(next));
                    ScheduledFuture<?> future = scheduledExecutor.schedule(this, nextDelay, TimeUnit.MILLISECONDS);
                    scheduledTask.setFuture(future);
                }
            }
        };
        
        return scheduledExecutor.schedule(cronTask, delay, TimeUnit.MILLISECONDS);
    }

    /**
     * 记录执行历史
     * 
     * @param taskId    任务ID
     * @param execution 执行记录
     */
    private static void recordExecution(String taskId, TaskExecution execution) {
        List<TaskExecution> history = executionHistory.computeIfAbsent(taskId, k -> new ArrayList<>());
        history.add(execution);
        
        // 限制历史记录数量（保留最近100条）
        if (history.size() > 100) {
            history.remove(0);
        }
    }

    // ==================== 业务相关方法 ====================

    /**
     * 添加数据清理任务
     * 
     * @param tableName 表名
     * @param days      保留天数
     * @return 任务ID
     */
    public static String addDataCleanupTask(String tableName, int days) {
        String taskId = "cleanup_" + tableName;
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setTaskName("数据清理-" + tableName)
                .setDescription("清理" + days + "天前的" + tableName + "表数据")
                .setCronExpression(CRON_EVERY_DAY) // 每天执行
                .addParameter("tableName", tableName)
                .addParameter("days", days);
        
        return addTask(config, cfg -> {
            String table = (String) cfg.getParameters().get("tableName");
            Integer retainDays = (Integer) cfg.getParameters().get("days");
            log.info("执行数据清理任务: table={}, days={}", table, retainDays);
            // 这里应该调用具体的数据清理逻辑
        });
    }

    /**
     * 添加缓存刷新任务
     * 
     * @param cacheKey 缓存键
     * @param interval 刷新间隔（分钟）
     * @return 任务ID
     */
    public static String addCacheRefreshTask(String cacheKey, int interval) {
        String taskId = "cache_refresh_" + cacheKey;
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setTaskName("缓存刷新-" + cacheKey)
                .setDescription("每" + interval + "分钟刷新" + cacheKey + "缓存")
                .setDelay(0)
                .setPeriod(interval)
                .setTimeUnit(TimeUnit.MINUTES)
                .addParameter("cacheKey", cacheKey);
        
        return addTask(config, cfg -> {
            String key = (String) cfg.getParameters().get("cacheKey");
            log.info("执行缓存刷新任务: cacheKey={}", key);
            // 这里应该调用具体的缓存刷新逻辑
        });
    }

    /**
     * 添加报表生成任务
     * 
     * @param reportType 报表类型
     * @param cronExpr   Cron表达式
     * @return 任务ID
     */
    public static String addReportGenerationTask(String reportType, String cronExpr) {
        String taskId = "report_" + reportType;
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setTaskName("报表生成-" + reportType)
                .setDescription("定时生成" + reportType + "报表")
                .setCronExpression(cronExpr)
                .addParameter("reportType", reportType);
        
        return addTask(config, cfg -> {
            String type = (String) cfg.getParameters().get("reportType");
            log.info("执行报表生成任务: reportType={}", type);
            // 这里应该调用具体的报表生成逻辑
        });
    }

    /**
     * 添加订单状态检查任务
     * 
     * @return 任务ID
     */
    public static String addOrderStatusCheckTask() {
        String taskId = "order_status_check";
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setTaskName("订单状态检查")
                .setDescription("检查超时未支付的订单并自动取消")
                .setCronExpression("0 */5 * * * ?"); // 每5分钟执行一次
        
        return addTask(config, cfg -> {
            log.info("执行订单状态检查任务");
            // 这里应该调用具体的订单状态检查逻辑
        });
    }

    /**
     * 添加库存预警任务
     * 
     * @return 任务ID
     */
    public static String addInventoryAlertTask() {
        String taskId = "inventory_alert";
        TaskConfig config = new TaskConfig()
                .setTaskId(taskId)
                .setTaskName("库存预警")
                .setDescription("检查库存不足的商品并发送预警")
                .setCronExpression("0 0 9,18 * * ?"); // 每天9点和18点执行
        
        return addTask(config, cfg -> {
            log.info("执行库存预警任务");
            // 这里应该调用具体的库存预警逻辑
        });
    }

    /**
     * 获取任务统计信息
     * 
     * @return 统计信息
     */
    public static Map<String, Object> getTaskStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        int totalTasks = taskRegistry.size();
        long runningTasks = taskRegistry.values().stream().mapToLong(task -> task.isRunning() ? 1 : 0).sum();
        long enabledTasks = taskRegistry.values().stream().mapToLong(task -> task.getConfig().isEnabled() ? 1 : 0).sum();
        
        stats.put("totalTasks", totalTasks);
        stats.put("runningTasks", runningTasks);
        stats.put("enabledTasks", enabledTasks);
        stats.put("disabledTasks", totalTasks - enabledTasks);
        
        // 按组统计
        Map<String, Long> groupStats = taskRegistry.values().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        task -> task.getConfig().getGroup(),
                        java.util.stream.Collectors.counting()
                ));
        stats.put("groupStats", groupStats);
        
        // 线程池状态
        if (scheduledExecutor instanceof ScheduledThreadPoolExecutor) {
            ScheduledThreadPoolExecutor executor = (ScheduledThreadPoolExecutor) scheduledExecutor;
            Map<String, Object> poolStats = new HashMap<>();
            poolStats.put("corePoolSize", executor.getCorePoolSize());
            poolStats.put("activeCount", executor.getActiveCount());
            poolStats.put("taskCount", executor.getTaskCount());
            poolStats.put("completedTaskCount", executor.getCompletedTaskCount());
            poolStats.put("queueSize", executor.getQueue().size());
            stats.put("threadPoolStats", poolStats);
        }
        
        return stats;
    }
}