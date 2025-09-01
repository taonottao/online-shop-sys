package com.ecommerce.common.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 短信工具类
 * 提供短信发送、验证码生成、短信模板管理等功能
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class SmsUtils {

    private static final Logger log = LoggerFactory.getLogger(SmsUtils.class);

    // ==================== 常量定义 ====================

    /**
     * 手机号正则表达式
     */
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);

    /**
     * 验证码长度
     */
    public static final int DEFAULT_CODE_LENGTH = 6;
    public static final int MIN_CODE_LENGTH = 4;
    public static final int MAX_CODE_LENGTH = 8;

    /**
     * 验证码有效期（分钟）
     */
    public static final int DEFAULT_CODE_EXPIRE_MINUTES = 5;
    public static final int MAX_CODE_EXPIRE_MINUTES = 30;

    /**
     * 短信发送限制
     */
    public static final int MAX_SEND_COUNT_PER_DAY = 10;
    public static final int MIN_SEND_INTERVAL_SECONDS = 60;

    /**
     * 短信模板类型
     */
    public static final String TEMPLATE_VERIFY_CODE = "VERIFY_CODE";
    public static final String TEMPLATE_LOGIN_NOTICE = "LOGIN_NOTICE";
    public static final String TEMPLATE_ORDER_NOTICE = "ORDER_NOTICE";
    public static final String TEMPLATE_PAYMENT_NOTICE = "PAYMENT_NOTICE";
    public static final String TEMPLATE_SHIPPING_NOTICE = "SHIPPING_NOTICE";
    public static final String TEMPLATE_MARKETING = "MARKETING";

    /**
     * 短信服务商类型
     */
    public enum SmsProvider {
        ALIYUN("阿里云"),
        TENCENT("腾讯云"),
        HUAWEI("华为云"),
        MOCK("模拟发送");

        private final String name;

        SmsProvider(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * 短信发送状态
     */
    public enum SmsStatus {
        SUCCESS("发送成功"),
        FAILED("发送失败"),
        PENDING("发送中"),
        INVALID_PHONE("手机号无效"),
        RATE_LIMITED("发送频率限制"),
        TEMPLATE_ERROR("模板错误"),
        BALANCE_INSUFFICIENT("余额不足");

        private final String description;

        SmsStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== 内部类定义 ====================

    /**
     * 短信配置
     */
    public static class SmsConfig {
        private SmsProvider provider;
        private String accessKeyId;
        private String accessKeySecret;
        private String signName;
        private String endpoint;
        private String region;
        private boolean enabled;
        private int maxRetryCount;
        private int timeoutSeconds;

        // 构造方法
        public SmsConfig() {
            this.enabled = true;
            this.maxRetryCount = 3;
            this.timeoutSeconds = 30;
        }

        // Getters and Setters
        public SmsProvider getProvider() { return provider; }
        public SmsConfig setProvider(SmsProvider provider) { this.provider = provider; return this; }
        public String getAccessKeyId() { return accessKeyId; }
        public SmsConfig setAccessKeyId(String accessKeyId) { this.accessKeyId = accessKeyId; return this; }
        public String getAccessKeySecret() { return accessKeySecret; }
        public SmsConfig setAccessKeySecret(String accessKeySecret) { this.accessKeySecret = accessKeySecret; return this; }
        public String getSignName() { return signName; }
        public SmsConfig setSignName(String signName) { this.signName = signName; return this; }
        public String getEndpoint() { return endpoint; }
        public SmsConfig setEndpoint(String endpoint) { this.endpoint = endpoint; return this; }
        public String getRegion() { return region; }
        public SmsConfig setRegion(String region) { this.region = region; return this; }
        public boolean isEnabled() { return enabled; }
        public SmsConfig setEnabled(boolean enabled) { this.enabled = enabled; return this; }
        public int getMaxRetryCount() { return maxRetryCount; }
        public SmsConfig setMaxRetryCount(int maxRetryCount) { this.maxRetryCount = maxRetryCount; return this; }
        public int getTimeoutSeconds() { return timeoutSeconds; }
        public SmsConfig setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; return this; }
    }

    /**
     * 短信模板
     */
    public static class SmsTemplate {
        private String templateId;
        private String templateCode;
        private String templateType;
        private String content;
        private List<String> parameters;
        private boolean enabled;
        private String description;

        // 构造方法
        public SmsTemplate() {
            this.parameters = new ArrayList<>();
            this.enabled = true;
        }

        public SmsTemplate(String templateId, String templateCode, String templateType) {
            this();
            this.templateId = templateId;
            this.templateCode = templateCode;
            this.templateType = templateType;
        }

        // Getters and Setters
        public String getTemplateId() { return templateId; }
        public SmsTemplate setTemplateId(String templateId) { this.templateId = templateId; return this; }
        public String getTemplateCode() { return templateCode; }
        public SmsTemplate setTemplateCode(String templateCode) { this.templateCode = templateCode; return this; }
        public String getTemplateType() { return templateType; }
        public SmsTemplate setTemplateType(String templateType) { this.templateType = templateType; return this; }
        public String getContent() { return content; }
        public SmsTemplate setContent(String content) { this.content = content; return this; }
        public List<String> getParameters() { return parameters; }
        public SmsTemplate setParameters(List<String> parameters) { this.parameters = parameters; return this; }
        public boolean isEnabled() { return enabled; }
        public SmsTemplate setEnabled(boolean enabled) { this.enabled = enabled; return this; }
        public String getDescription() { return description; }
        public SmsTemplate setDescription(String description) { this.description = description; return this; }
    }

    /**
     * 短信发送请求
     */
    public static class SmsRequest {
        private String phone;
        private String templateCode;
        private Map<String, Object> parameters;
        private String signName;
        private String content;
        private boolean urgent;
        private LocalDateTime scheduledTime;

        // 构造方法
        public SmsRequest() {
            this.parameters = new HashMap<>();
            this.urgent = false;
        }

        public SmsRequest(String phone, String templateCode) {
            this();
            this.phone = phone;
            this.templateCode = templateCode;
        }

        // Getters and Setters
        public String getPhone() { return phone; }
        public SmsRequest setPhone(String phone) { this.phone = phone; return this; }
        public String getTemplateCode() { return templateCode; }
        public SmsRequest setTemplateCode(String templateCode) { this.templateCode = templateCode; return this; }
        public Map<String, Object> getParameters() { return parameters; }
        public SmsRequest setParameters(Map<String, Object> parameters) { this.parameters = parameters; return this; }
        public SmsRequest addParameter(String key, Object value) { this.parameters.put(key, value); return this; }
        public String getSignName() { return signName; }
        public SmsRequest setSignName(String signName) { this.signName = signName; return this; }
        public String getContent() { return content; }
        public SmsRequest setContent(String content) { this.content = content; return this; }
        public boolean isUrgent() { return urgent; }
        public SmsRequest setUrgent(boolean urgent) { this.urgent = urgent; return this; }
        public LocalDateTime getScheduledTime() { return scheduledTime; }
        public SmsRequest setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; return this; }
    }

    /**
     * 短信发送结果
     */
    public static class SmsResult {
        private boolean success;
        private SmsStatus status;
        private String message;
        private String requestId;
        private String bizId;
        private String phone;
        private String templateCode;
        private LocalDateTime sendTime;
        private int retryCount;
        private String errorCode;
        private String errorMessage;

        // 构造方法
        public SmsResult() {
            this.sendTime = LocalDateTime.now();
            this.retryCount = 0;
        }

        // 静态工厂方法
        public static SmsResult success(String phone, String templateCode) {
            SmsResult result = new SmsResult();
            result.success = true;
            result.status = SmsStatus.SUCCESS;
            result.phone = phone;
            result.templateCode = templateCode;
            result.message = "发送成功";
            return result;
        }

        public static SmsResult failed(String phone, String templateCode, String errorMessage) {
            SmsResult result = new SmsResult();
            result.success = false;
            result.status = SmsStatus.FAILED;
            result.phone = phone;
            result.templateCode = templateCode;
            result.message = "发送失败";
            result.errorMessage = errorMessage;
            return result;
        }

        // Getters and Setters
        public boolean isSuccess() { return success; }
        public SmsResult setSuccess(boolean success) { this.success = success; return this; }
        public SmsStatus getStatus() { return status; }
        public SmsResult setStatus(SmsStatus status) { this.status = status; return this; }
        public String getMessage() { return message; }
        public SmsResult setMessage(String message) { this.message = message; return this; }
        public String getRequestId() { return requestId; }
        public SmsResult setRequestId(String requestId) { this.requestId = requestId; return this; }
        public String getBizId() { return bizId; }
        public SmsResult setBizId(String bizId) { this.bizId = bizId; return this; }
        public String getPhone() { return phone; }
        public SmsResult setPhone(String phone) { this.phone = phone; return this; }
        public String getTemplateCode() { return templateCode; }
        public SmsResult setTemplateCode(String templateCode) { this.templateCode = templateCode; return this; }
        public LocalDateTime getSendTime() { return sendTime; }
        public SmsResult setSendTime(LocalDateTime sendTime) { this.sendTime = sendTime; return this; }
        public int getRetryCount() { return retryCount; }
        public SmsResult setRetryCount(int retryCount) { this.retryCount = retryCount; return this; }
        public String getErrorCode() { return errorCode; }
        public SmsResult setErrorCode(String errorCode) { this.errorCode = errorCode; return this; }
        public String getErrorMessage() { return errorMessage; }
        public SmsResult setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
    }

    /**
     * 验证码信息
     */
    public static class VerifyCode {
        private String phone;
        private String code;
        private String type;
        private LocalDateTime createTime;
        private LocalDateTime expireTime;
        private boolean used;
        private int sendCount;

        // 构造方法
        public VerifyCode() {
            this.createTime = LocalDateTime.now();
            this.used = false;
            this.sendCount = 1;
        }

        public VerifyCode(String phone, String code, String type, int expireMinutes) {
            this();
            this.phone = phone;
            this.code = code;
            this.type = type;
            this.expireTime = LocalDateTime.now().plusMinutes(expireMinutes);
        }

        // Getters and Setters
        public String getPhone() { return phone; }
        public VerifyCode setPhone(String phone) { this.phone = phone; return this; }
        public String getCode() { return code; }
        public VerifyCode setCode(String code) { this.code = code; return this; }
        public String getType() { return type; }
        public VerifyCode setType(String type) { this.type = type; return this; }
        public LocalDateTime getCreateTime() { return createTime; }
        public VerifyCode setCreateTime(LocalDateTime createTime) { this.createTime = createTime; return this; }
        public LocalDateTime getExpireTime() { return expireTime; }
        public VerifyCode setExpireTime(LocalDateTime expireTime) { this.expireTime = expireTime; return this; }
        public boolean isUsed() { return used; }
        public VerifyCode setUsed(boolean used) { this.used = used; return this; }
        public int getSendCount() { return sendCount; }
        public VerifyCode setSendCount(int sendCount) { this.sendCount = sendCount; return this; }

        /**
         * 是否已过期
         */
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expireTime);
        }

        /**
         * 是否有效（未使用且未过期）
         */
        public boolean isValid() {
            return !used && !isExpired();
        }
    }

    // ==================== 静态变量 ====================

    /**
     * 默认短信配置
     */
    private static SmsConfig defaultConfig;

    /**
     * 短信模板缓存
     */
    private static final Map<String, SmsTemplate> templateCache = new ConcurrentHashMap<>();

    /**
     * 验证码缓存
     */
    private static final Map<String, VerifyCode> verifyCodeCache = new ConcurrentHashMap<>();

    /**
     * 发送记录缓存（用于频率限制）
     */
    private static final Map<String, List<LocalDateTime>> sendRecordCache = new ConcurrentHashMap<>();

    // ==================== 配置管理 ====================

    /**
     * 设置默认短信配置
     * 
     * @param config 短信配置
     */
    public static void setDefaultConfig(SmsConfig config) {
        defaultConfig = config;
    }

    /**
     * 获取默认短信配置
     * 
     * @return 短信配置
     */
    public static SmsConfig getDefaultConfig() {
        if (defaultConfig == null) {
            defaultConfig = new SmsConfig()
                    .setProvider(SmsProvider.MOCK)
                    .setSignName("电商系统")
                    .setEnabled(true);
        }
        return defaultConfig;
    }

    /**
     * 添加短信模板
     * 
     * @param template 短信模板
     */
    public static void addTemplate(SmsTemplate template) {
        templateCache.put(template.getTemplateCode(), template);
    }

    /**
     * 获取短信模板
     * 
     * @param templateCode 模板编码
     * @return 短信模板
     */
    public static SmsTemplate getTemplate(String templateCode) {
        return templateCache.get(templateCode);
    }

    /**
     * 初始化默认模板
     */
    public static void initDefaultTemplates() {
        // 验证码模板
        addTemplate(new SmsTemplate("SMS_001", TEMPLATE_VERIFY_CODE, "验证码")
                .setContent("您的验证码是：${code}，${expire}分钟内有效，请勿泄露给他人。")
                .setParameters(Arrays.asList("code", "expire"))
                .setDescription("通用验证码模板"));

        // 登录通知模板
        addTemplate(new SmsTemplate("SMS_002", TEMPLATE_LOGIN_NOTICE, "登录通知")
                .setContent("您的账号于${time}在${location}登录，如非本人操作请及时修改密码。")
                .setParameters(Arrays.asList("time", "location"))
                .setDescription("登录通知模板"));

        // 订单通知模板
        addTemplate(new SmsTemplate("SMS_003", TEMPLATE_ORDER_NOTICE, "订单通知")
                .setContent("您的订单${orderNo}已确认，金额${amount}元，预计${deliveryTime}送达。")
                .setParameters(Arrays.asList("orderNo", "amount", "deliveryTime"))
                .setDescription("订单确认通知模板"));

        // 支付通知模板
        addTemplate(new SmsTemplate("SMS_004", TEMPLATE_PAYMENT_NOTICE, "支付通知")
                .setContent("您的订单${orderNo}支付成功，金额${amount}元，感谢您的购买。")
                .setParameters(Arrays.asList("orderNo", "amount"))
                .setDescription("支付成功通知模板"));

        // 发货通知模板
        addTemplate(new SmsTemplate("SMS_005", TEMPLATE_SHIPPING_NOTICE, "发货通知")
                .setContent("您的订单${orderNo}已发货，快递单号${trackingNo}，请注意查收。")
                .setParameters(Arrays.asList("orderNo", "trackingNo"))
                .setDescription("发货通知模板"));
    }

    // ==================== 验证码相关 ====================

    /**
     * 生成验证码
     * 
     * @param length 验证码长度
     * @return 验证码
     */
    public static String generateVerifyCode(int length) {
        if (length < MIN_CODE_LENGTH || length > MAX_CODE_LENGTH) {
            length = DEFAULT_CODE_LENGTH;
        }
        return RandomUtil.randomNumbers(length);
    }

    /**
     * 生成默认长度验证码
     * 
     * @return 验证码
     */
    public static String generateVerifyCode() {
        return generateVerifyCode(DEFAULT_CODE_LENGTH);
    }

    /**
     * 发送验证码
     * 
     * @param phone 手机号
     * @param type  验证码类型
     * @return 发送结果
     */
    public static SmsResult sendVerifyCode(String phone, String type) {
        return sendVerifyCode(phone, type, DEFAULT_CODE_EXPIRE_MINUTES);
    }

    /**
     * 发送验证码
     * 
     * @param phone         手机号
     * @param type          验证码类型
     * @param expireMinutes 过期时间（分钟）
     * @return 发送结果
     */
    public static SmsResult sendVerifyCode(String phone, String type, int expireMinutes) {
        // 验证手机号
        if (!isValidPhone(phone)) {
            return SmsResult.failed(phone, TEMPLATE_VERIFY_CODE, "手机号格式不正确");
        }

        // 检查发送频率
        if (!checkSendFrequency(phone)) {
            return SmsResult.failed(phone, TEMPLATE_VERIFY_CODE, "发送过于频繁，请稍后再试");
        }

        // 生成验证码
        String code = generateVerifyCode();

        // 创建验证码记录
        String cacheKey = buildVerifyCodeKey(phone, type);
        VerifyCode verifyCode = new VerifyCode(phone, code, type, expireMinutes);
        verifyCodeCache.put(cacheKey, verifyCode);

        // 发送短信
        SmsRequest request = new SmsRequest(phone, TEMPLATE_VERIFY_CODE)
                .addParameter("code", code)
                .addParameter("expire", String.valueOf(expireMinutes));

        SmsResult result = sendSms(request);

        // 记录发送时间
        if (result.isSuccess()) {
            recordSendTime(phone);
            log.info("验证码发送成功: phone={}, type={}, code={}", phone, type, code);
        } else {
            // 发送失败时移除验证码记录
            verifyCodeCache.remove(cacheKey);
            log.error("验证码发送失败: phone={}, type={}, error={}", phone, type, result.getErrorMessage());
        }

        return result;
    }

    /**
     * 验证验证码
     * 
     * @param phone 手机号
     * @param code  验证码
     * @param type  验证码类型
     * @return 验证结果
     */
    public static boolean verifyCode(String phone, String code, String type) {
        if (StrUtil.isBlank(phone) || StrUtil.isBlank(code) || StrUtil.isBlank(type)) {
            return false;
        }

        String cacheKey = buildVerifyCodeKey(phone, type);
        VerifyCode verifyCode = verifyCodeCache.get(cacheKey);

        if (verifyCode == null) {
            log.warn("验证码不存在: phone={}, type={}", phone, type);
            return false;
        }

        if (!verifyCode.isValid()) {
            log.warn("验证码已失效: phone={}, type={}, expired={}, used={}", 
                    phone, type, verifyCode.isExpired(), verifyCode.isUsed());
            verifyCodeCache.remove(cacheKey);
            return false;
        }

        if (!code.equals(verifyCode.getCode())) {
            log.warn("验证码不匹配: phone={}, type={}, input={}, expected={}", 
                    phone, type, code, verifyCode.getCode());
            return false;
        }

        // 标记为已使用
        verifyCode.setUsed(true);
        verifyCodeCache.put(cacheKey, verifyCode);

        log.info("验证码验证成功: phone={}, type={}", phone, type);
        return true;
    }

    /**
     * 清理过期验证码
     */
    public static void cleanExpiredVerifyCodes() {
        verifyCodeCache.entrySet().removeIf(entry -> {
            VerifyCode verifyCode = entry.getValue();
            return verifyCode.isExpired() || verifyCode.isUsed();
        });
    }

    // ==================== 短信发送 ====================

    /**
     * 发送短信
     * 
     * @param request 发送请求
     * @return 发送结果
     */
    public static SmsResult sendSms(SmsRequest request) {
        return sendSms(request, getDefaultConfig());
    }

    /**
     * 发送短信
     * 
     * @param request 发送请求
     * @param config  短信配置
     * @return 发送结果
     */
    public static SmsResult sendSms(SmsRequest request, SmsConfig config) {
        // 验证参数
        if (request == null || config == null) {
            return SmsResult.failed("", "", "参数不能为空");
        }

        if (!config.isEnabled()) {
            return SmsResult.failed(request.getPhone(), request.getTemplateCode(), "短信服务未启用");
        }

        if (!isValidPhone(request.getPhone())) {
            return SmsResult.failed(request.getPhone(), request.getTemplateCode(), "手机号格式不正确");
        }

        // 根据服务商发送
        switch (config.getProvider()) {
            case ALIYUN:
                return sendByAliyun(request, config);
            case TENCENT:
                return sendByTencent(request, config);
            case HUAWEI:
                return sendByHuawei(request, config);
            case MOCK:
            default:
                return sendByMock(request, config);
        }
    }

    /**
     * 批量发送短信
     * 
     * @param requests 发送请求列表
     * @return 发送结果列表
     */
    public static List<SmsResult> batchSendSms(List<SmsRequest> requests) {
        List<SmsResult> results = new ArrayList<>();

        if (CollUtil.isEmpty(requests)) {
            return results;
        }

        for (SmsRequest request : requests) {
            try {
                SmsResult result = sendSms(request);
                results.add(result);

                // 批量发送时添加延迟，避免频率限制
                if (!request.isUrgent()) {
                    Thread.sleep(100);
                }
            } catch (Exception e) {
                log.error("批量发送短信异常: phone={}", request.getPhone(), e);
                results.add(SmsResult.failed(request.getPhone(), request.getTemplateCode(), e.getMessage()));
            }
        }

        return results;
    }

    // ==================== 服务商实现 ====================

    /**
     * 阿里云短信发送
     */
    private static SmsResult sendByAliyun(SmsRequest request, SmsConfig config) {
        try {
            // 这里应该集成阿里云SMS SDK
            // 由于依赖问题，这里只是示例实现
            log.info("阿里云短信发送: phone={}, template={}, params={}", 
                    request.getPhone(), request.getTemplateCode(), request.getParameters());

            // 模拟发送成功
            return SmsResult.success(request.getPhone(), request.getTemplateCode())
                    .setRequestId("aliyun-" + System.currentTimeMillis())
                    .setBizId("biz-" + System.currentTimeMillis());

        } catch (Exception e) {
            log.error("阿里云短信发送失败", e);
            return SmsResult.failed(request.getPhone(), request.getTemplateCode(), e.getMessage());
        }
    }

    /**
     * 腾讯云短信发送
     */
    private static SmsResult sendByTencent(SmsRequest request, SmsConfig config) {
        try {
            // 这里应该集成腾讯云SMS SDK
            log.info("腾讯云短信发送: phone={}, template={}, params={}", 
                    request.getPhone(), request.getTemplateCode(), request.getParameters());

            // 模拟发送成功
            return SmsResult.success(request.getPhone(), request.getTemplateCode())
                    .setRequestId("tencent-" + System.currentTimeMillis())
                    .setBizId("biz-" + System.currentTimeMillis());

        } catch (Exception e) {
            log.error("腾讯云短信发送失败", e);
            return SmsResult.failed(request.getPhone(), request.getTemplateCode(), e.getMessage());
        }
    }

    /**
     * 华为云短信发送
     */
    private static SmsResult sendByHuawei(SmsRequest request, SmsConfig config) {
        try {
            // 这里应该集成华为云SMS SDK
            log.info("华为云短信发送: phone={}, template={}, params={}", 
                    request.getPhone(), request.getTemplateCode(), request.getParameters());

            // 模拟发送成功
            return SmsResult.success(request.getPhone(), request.getTemplateCode())
                    .setRequestId("huawei-" + System.currentTimeMillis())
                    .setBizId("biz-" + System.currentTimeMillis());

        } catch (Exception e) {
            log.error("华为云短信发送失败", e);
            return SmsResult.failed(request.getPhone(), request.getTemplateCode(), e.getMessage());
        }
    }

    /**
     * 模拟短信发送
     */
    private static SmsResult sendByMock(SmsRequest request, SmsConfig config) {
        try {
            log.info("模拟短信发送: phone={}, template={}, params={}", 
                    request.getPhone(), request.getTemplateCode(), request.getParameters());

            // 模拟发送延迟
            Thread.sleep(100);

            // 模拟发送成功
            return SmsResult.success(request.getPhone(), request.getTemplateCode())
                    .setRequestId("mock-" + System.currentTimeMillis())
                    .setBizId("mock-biz-" + System.currentTimeMillis())
                    .setMessage("模拟发送成功");

        } catch (Exception e) {
            log.error("模拟短信发送失败", e);
            return SmsResult.failed(request.getPhone(), request.getTemplateCode(), e.getMessage());
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 验证手机号格式
     * 
     * @param phone 手机号
     * @return 是否有效
     */
    public static boolean isValidPhone(String phone) {
        return StrUtil.isNotBlank(phone) && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 检查发送频率
     * 
     * @param phone 手机号
     * @return 是否允许发送
     */
    public static boolean checkSendFrequency(String phone) {
        List<LocalDateTime> sendTimes = sendRecordCache.computeIfAbsent(phone, k -> new ArrayList<>());
        LocalDateTime now = LocalDateTime.now();

        // 清理过期记录（超过1天的记录）
        sendTimes.removeIf(time -> time.isBefore(now.minusDays(1)));

        // 检查今日发送次数
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        long todayCount = sendTimes.stream()
                .filter(time -> time.isAfter(todayStart))
                .count();

        if (todayCount >= MAX_SEND_COUNT_PER_DAY) {
            log.warn("手机号今日发送次数超限: phone={}, count={}", phone, todayCount);
            return false;
        }

        // 检查发送间隔
        if (!sendTimes.isEmpty()) {
            LocalDateTime lastSendTime = sendTimes.get(sendTimes.size() - 1);
            if (lastSendTime.isAfter(now.minusSeconds(MIN_SEND_INTERVAL_SECONDS))) {
                log.warn("手机号发送间隔过短: phone={}, lastSendTime={}", phone, lastSendTime);
                return false;
            }
        }

        return true;
    }

    /**
     * 记录发送时间
     * 
     * @param phone 手机号
     */
    private static void recordSendTime(String phone) {
        List<LocalDateTime> sendTimes = sendRecordCache.computeIfAbsent(phone, k -> new ArrayList<>());
        sendTimes.add(LocalDateTime.now());
    }

    /**
     * 构建验证码缓存键
     * 
     * @param phone 手机号
     * @param type  验证码类型
     * @return 缓存键
     */
    private static String buildVerifyCodeKey(String phone, String type) {
        return phone + ":" + type;
    }

    /**
     * 掩码手机号
     * 
     * @param phone 手机号
     * @return 掩码后的手机号
     */
    public static String maskPhone(String phone) {
        if (!isValidPhone(phone)) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 获取手机号归属地
     * 
     * @param phone 手机号
     * @return 归属地信息
     */
    public static String getPhoneLocation(String phone) {
        if (!isValidPhone(phone)) {
            return "未知";
        }

        // 这里可以集成手机号归属地查询API
        // 简单示例：根据前缀判断运营商
        String prefix = phone.substring(0, 3);
        switch (prefix) {
            case "130":
            case "131":
            case "132":
            case "155":
            case "156":
            case "185":
            case "186":
                return "中国联通";
            case "133":
            case "153":
            case "180":
            case "181":
            case "189":
                return "中国电信";
            case "134":
            case "135":
            case "136":
            case "137":
            case "138":
            case "139":
            case "150":
            case "151":
            case "152":
            case "157":
            case "158":
            case "159":
            case "182":
            case "183":
            case "184":
            case "187":
            case "188":
                return "中国移动";
            default:
                return "未知运营商";
        }
    }

    /**
     * 清理缓存
     */
    public static void clearCache() {
        verifyCodeCache.clear();
        sendRecordCache.clear();
        templateCache.clear();
    }

    /**
     * 获取发送统计信息
     * 
     * @param phone 手机号
     * @return 统计信息
     */
    public static Map<String, Object> getSendStatistics(String phone) {
        Map<String, Object> statistics = new HashMap<>();
        
        List<LocalDateTime> sendTimes = sendRecordCache.get(phone);
        if (sendTimes != null) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
            
            long todayCount = sendTimes.stream()
                    .filter(time -> time.isAfter(todayStart))
                    .count();
            
            statistics.put("todayCount", todayCount);
            statistics.put("totalCount", sendTimes.size());
            statistics.put("remainingCount", Math.max(0, MAX_SEND_COUNT_PER_DAY - todayCount));
            
            if (!sendTimes.isEmpty()) {
                LocalDateTime lastSendTime = sendTimes.get(sendTimes.size() - 1);
                statistics.put("lastSendTime", lastSendTime);
                
                long secondsSinceLastSend = java.time.Duration.between(lastSendTime, now).getSeconds();
                long remainingSeconds = Math.max(0, MIN_SEND_INTERVAL_SECONDS - secondsSinceLastSend);
                statistics.put("remainingSeconds", remainingSeconds);
            }
        } else {
            statistics.put("todayCount", 0);
            statistics.put("totalCount", 0);
            statistics.put("remainingCount", MAX_SEND_COUNT_PER_DAY);
            statistics.put("remainingSeconds", 0);
        }
        
        return statistics;
    }

    // ==================== 业务相关方法 ====================

    /**
     * 发送注册验证码
     * 
     * @param phone 手机号
     * @return 发送结果
     */
    public static SmsResult sendRegisterCode(String phone) {
        return sendVerifyCode(phone, "register");
    }

    /**
     * 发送登录验证码
     * 
     * @param phone 手机号
     * @return 发送结果
     */
    public static SmsResult sendLoginCode(String phone) {
        return sendVerifyCode(phone, "login");
    }

    /**
     * 发送找回密码验证码
     * 
     * @param phone 手机号
     * @return 发送结果
     */
    public static SmsResult sendResetPasswordCode(String phone) {
        return sendVerifyCode(phone, "reset_password");
    }

    /**
     * 发送绑定手机验证码
     * 
     * @param phone 手机号
     * @return 发送结果
     */
    public static SmsResult sendBindPhoneCode(String phone) {
        return sendVerifyCode(phone, "bind_phone");
    }

    /**
     * 发送订单通知
     * 
     * @param phone       手机号
     * @param orderNo     订单号
     * @param amount      金额
     * @param deliveryTime 预计送达时间
     * @return 发送结果
     */
    public static SmsResult sendOrderNotice(String phone, String orderNo, String amount, String deliveryTime) {
        SmsRequest request = new SmsRequest(phone, TEMPLATE_ORDER_NOTICE)
                .addParameter("orderNo", orderNo)
                .addParameter("amount", amount)
                .addParameter("deliveryTime", deliveryTime);
        
        return sendSms(request);
    }

    /**
     * 发送支付通知
     * 
     * @param phone   手机号
     * @param orderNo 订单号
     * @param amount  金额
     * @return 发送结果
     */
    public static SmsResult sendPaymentNotice(String phone, String orderNo, String amount) {
        SmsRequest request = new SmsRequest(phone, TEMPLATE_PAYMENT_NOTICE)
                .addParameter("orderNo", orderNo)
                .addParameter("amount", amount);
        
        return sendSms(request);
    }

    /**
     * 发送发货通知
     * 
     * @param phone      手机号
     * @param orderNo    订单号
     * @param trackingNo 快递单号
     * @return 发送结果
     */
    public static SmsResult sendShippingNotice(String phone, String orderNo, String trackingNo) {
        SmsRequest request = new SmsRequest(phone, TEMPLATE_SHIPPING_NOTICE)
                .addParameter("orderNo", orderNo)
                .addParameter("trackingNo", trackingNo);
        
        return sendSms(request);
    }

    /**
     * 发送登录通知
     * 
     * @param phone    手机号
     * @param time     登录时间
     * @param location 登录地点
     * @return 发送结果
     */
    public static SmsResult sendLoginNotice(String phone, String time, String location) {
        SmsRequest request = new SmsRequest(phone, TEMPLATE_LOGIN_NOTICE)
                .addParameter("time", time)
                .addParameter("location", location);
        
        return sendSms(request);
    }

    static {
        // 初始化默认模板
        initDefaultTemplates();
        
        // 启动定时清理任务（这里简化处理，实际应该使用定时任务框架）
        Timer timer = new Timer("SmsUtils-Cleaner", true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    cleanExpiredVerifyCodes();
                } catch (Exception e) {
                    log.error("清理过期验证码失败", e);
                }
            }
        }, TimeUnit.MINUTES.toMillis(5), TimeUnit.MINUTES.toMillis(5));
    }
}