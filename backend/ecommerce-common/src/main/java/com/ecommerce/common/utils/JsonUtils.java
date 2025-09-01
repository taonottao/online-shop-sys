package com.ecommerce.common.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JSON工具类
 * 提供JSON序列化和反序列化功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class JsonUtils {
    
    private static final Logger log = LoggerFactory.getLogger(JsonUtils.class);
    
    // ==================== 常量定义 ====================
    
    /** 默认日期格式 */
    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    /** 空JSON对象 */
    public static final String EMPTY_JSON_OBJECT = "{}";
    
    /** 空JSON数组 */
    public static final String EMPTY_JSON_ARRAY = "[]";
    
    // ==================== 静态变量 ====================
    
    /** 默认ObjectMapper实例 */
    private static final ObjectMapper DEFAULT_MAPPER;
    
    /** 忽略null值的ObjectMapper实例 */
    private static final ObjectMapper IGNORE_NULL_MAPPER;
    
    /** 美化输出的ObjectMapper实例 */
    private static final ObjectMapper PRETTY_MAPPER;
    
    /** ObjectMapper缓存 */
    private static final Map<String, ObjectMapper> MAPPER_CACHE = new ConcurrentHashMap<>();
    
    // ==================== 内部类 ====================
    
    /**
     * JSON配置
     */
    public static class JsonConfig {
        /** 是否忽略null值 */
        private boolean ignoreNull = false;
        /** 是否美化输出 */
        private boolean prettyPrint = false;
        /** 日期格式 */
        private String dateFormat = DEFAULT_DATE_FORMAT;
        /** 是否忽略未知属性 */
        private boolean ignoreUnknownProperties = true;
        /** 是否允许空Bean */
        private boolean allowEmptyBeans = true;
        
        // getter和setter方法
        public boolean isIgnoreNull() { return ignoreNull; }
        public JsonConfig setIgnoreNull(boolean ignoreNull) { this.ignoreNull = ignoreNull; return this; }
        public boolean isPrettyPrint() { return prettyPrint; }
        public JsonConfig setPrettyPrint(boolean prettyPrint) { this.prettyPrint = prettyPrint; return this; }
        public String getDateFormat() { return dateFormat; }
        public JsonConfig setDateFormat(String dateFormat) { this.dateFormat = dateFormat; return this; }
        public boolean isIgnoreUnknownProperties() { return ignoreUnknownProperties; }
        public JsonConfig setIgnoreUnknownProperties(boolean ignoreUnknownProperties) { this.ignoreUnknownProperties = ignoreUnknownProperties; return this; }
        public boolean isAllowEmptyBeans() { return allowEmptyBeans; }
        public JsonConfig setAllowEmptyBeans(boolean allowEmptyBeans) { this.allowEmptyBeans = allowEmptyBeans; return this; }
    }
    
    /**
     * JSON处理结果
     */
    public static class JsonResult<T> {
        /** 是否成功 */
        private final boolean success;
        /** 结果数据 */
        private final T data;
        /** 错误信息 */
        private final String error;
        
        private JsonResult(boolean success, T data, String error) {
            this.success = success;
            this.data = data;
            this.error = error;
        }
        
        public static <T> JsonResult<T> success(T data) {
            return new JsonResult<>(true, data, null);
        }
        
        public static <T> JsonResult<T> failure(String error) {
            return new JsonResult<>(false, null, error);
        }
        
        // getter方法
        public boolean isSuccess() { return success; }
        public T getData() { return data; }
        public String getError() { return error; }
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        // 初始化默认ObjectMapper
        DEFAULT_MAPPER = createObjectMapper(new JsonConfig());
        
        // 初始化忽略null值的ObjectMapper
        JsonConfig ignoreNullConfig = new JsonConfig().setIgnoreNull(true);
        IGNORE_NULL_MAPPER = createObjectMapper(ignoreNullConfig);
        
        // 初始化美化输出的ObjectMapper
        JsonConfig prettyConfig = new JsonConfig().setPrettyPrint(true);
        PRETTY_MAPPER = createObjectMapper(prettyConfig);
        
        log.info("JsonUtils工具类初始化完成");
    }
    
    // ==================== 基础序列化方法 ====================
    
    /**
     * 对象转JSON字符串
     * 
     * @param obj 对象
     * @return JSON字符串
     */
    public static String toJson(Object obj) {
        return toJson(obj, DEFAULT_MAPPER);
    }
    
    /**
     * 对象转JSON字符串（忽略null值）
     * 
     * @param obj 对象
     * @return JSON字符串
     */
    public static String toJsonIgnoreNull(Object obj) {
        return toJson(obj, IGNORE_NULL_MAPPER);
    }
    
    /**
     * 对象转JSON字符串（美化输出）
     * 
     * @param obj 对象
     * @return JSON字符串
     */
    public static String toJsonPretty(Object obj) {
        return toJson(obj, PRETTY_MAPPER);
    }
    
    /**
     * 对象转JSON字符串（自定义配置）
     * 
     * @param obj    对象
     * @param config 配置
     * @return JSON字符串
     */
    public static String toJson(Object obj, JsonConfig config) {
        ObjectMapper mapper = getOrCreateMapper(config);
        return toJson(obj, mapper);
    }
    
    /**
     * 对象转JSON字符串（指定ObjectMapper）
     * 
     * @param obj    对象
     * @param mapper ObjectMapper
     * @return JSON字符串
     */
    public static String toJson(Object obj, ObjectMapper mapper) {
        if (obj == null) {
            return null;
        }
        
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("对象转JSON失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    // ==================== 安全序列化方法 ====================
    
    /**
     * 对象转JSON字符串（安全版本）
     * 
     * @param obj 对象
     * @return JSON处理结果
     */
    public static JsonResult<String> toJsonSafe(Object obj) {
        return toJsonSafe(obj, DEFAULT_MAPPER);
    }
    
    /**
     * 对象转JSON字符串（安全版本，自定义配置）
     * 
     * @param obj    对象
     * @param config 配置
     * @return JSON处理结果
     */
    public static JsonResult<String> toJsonSafe(Object obj, JsonConfig config) {
        ObjectMapper mapper = getOrCreateMapper(config);
        return toJsonSafe(obj, mapper);
    }
    
    /**
     * 对象转JSON字符串（安全版本，指定ObjectMapper）
     * 
     * @param obj    对象
     * @param mapper ObjectMapper
     * @return JSON处理结果
     */
    public static JsonResult<String> toJsonSafe(Object obj, ObjectMapper mapper) {
        if (obj == null) {
            return JsonResult.success(null);
        }
        
        try {
            String json = mapper.writeValueAsString(obj);
            return JsonResult.success(json);
        } catch (JsonProcessingException e) {
            log.error("对象转JSON失败: {}", e.getMessage(), e);
            return JsonResult.failure(e.getMessage());
        }
    }
    
    // ==================== 基础反序列化方法 ====================
    
    /**
     * JSON字符串转对象
     * 
     * @param json  JSON字符串
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        return fromJson(json, clazz, DEFAULT_MAPPER);
    }
    
    /**
     * JSON字符串转对象（TypeReference）
     * 
     * @param json          JSON字符串
     * @param typeReference 类型引用
     * @param <T>           泛型类型
     * @return 对象
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        return fromJson(json, typeReference, DEFAULT_MAPPER);
    }
    
    /**
     * JSON字符串转对象（自定义配置）
     * 
     * @param json   JSON字符串
     * @param clazz  目标类型
     * @param config 配置
     * @param <T>    泛型类型
     * @return 对象
     */
    public static <T> T fromJson(String json, Class<T> clazz, JsonConfig config) {
        ObjectMapper mapper = getOrCreateMapper(config);
        return fromJson(json, clazz, mapper);
    }
    
    /**
     * JSON字符串转对象（指定ObjectMapper）
     * 
     * @param json   JSON字符串
     * @param clazz  目标类型
     * @param mapper ObjectMapper
     * @param <T>    泛型类型
     * @return 对象
     */
    public static <T> T fromJson(String json, Class<T> clazz, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json) || clazz == null) {
            return null;
        }
        
        try {
            return mapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("JSON转对象失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * JSON字符串转对象（TypeReference，指定ObjectMapper）
     * 
     * @param json          JSON字符串
     * @param typeReference 类型引用
     * @param mapper        ObjectMapper
     * @param <T>           泛型类型
     * @return 对象
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json) || typeReference == null) {
            return null;
        }
        
        try {
            return mapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            log.error("JSON转对象失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    // ==================== 安全反序列化方法 ====================
    
    /**
     * JSON字符串转对象（安全版本）
     * 
     * @param json  JSON字符串
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return JSON处理结果
     */
    public static <T> JsonResult<T> fromJsonSafe(String json, Class<T> clazz) {
        return fromJsonSafe(json, clazz, DEFAULT_MAPPER);
    }
    
    /**
     * JSON字符串转对象（安全版本，TypeReference）
     * 
     * @param json          JSON字符串
     * @param typeReference 类型引用
     * @param <T>           泛型类型
     * @return JSON处理结果
     */
    public static <T> JsonResult<T> fromJsonSafe(String json, TypeReference<T> typeReference) {
        return fromJsonSafe(json, typeReference, DEFAULT_MAPPER);
    }
    
    /**
     * JSON字符串转对象（安全版本，自定义配置）
     * 
     * @param json   JSON字符串
     * @param clazz  目标类型
     * @param config 配置
     * @param <T>    泛型类型
     * @return JSON处理结果
     */
    public static <T> JsonResult<T> fromJsonSafe(String json, Class<T> clazz, JsonConfig config) {
        ObjectMapper mapper = getOrCreateMapper(config);
        return fromJsonSafe(json, clazz, mapper);
    }
    
    /**
     * JSON字符串转对象（安全版本，指定ObjectMapper）
     * 
     * @param json   JSON字符串
     * @param clazz  目标类型
     * @param mapper ObjectMapper
     * @param <T>    泛型类型
     * @return JSON处理结果
     */
    public static <T> JsonResult<T> fromJsonSafe(String json, Class<T> clazz, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json) || clazz == null) {
            return JsonResult.success(null);
        }
        
        try {
            T result = mapper.readValue(json, clazz);
            return JsonResult.success(result);
        } catch (JsonProcessingException e) {
            log.error("JSON转对象失败: {}", e.getMessage(), e);
            return JsonResult.failure(e.getMessage());
        }
    }
    
    /**
     * JSON字符串转对象（安全版本，TypeReference，指定ObjectMapper）
     * 
     * @param json          JSON字符串
     * @param typeReference 类型引用
     * @param mapper        ObjectMapper
     * @param <T>           泛型类型
     * @return JSON处理结果
     */
    public static <T> JsonResult<T> fromJsonSafe(String json, TypeReference<T> typeReference, ObjectMapper mapper) {
        if (StringUtils.isEmpty(json) || typeReference == null) {
            return JsonResult.success(null);
        }
        
        try {
            T result = mapper.readValue(json, typeReference);
            return JsonResult.success(result);
        } catch (JsonProcessingException e) {
            log.error("JSON转对象失败: {}", e.getMessage(), e);
            return JsonResult.failure(e.getMessage());
        }
    }
    
    // ==================== 集合类型转换 ====================
    
    /**
     * JSON字符串转List
     * 
     * @param json        JSON字符串
     * @param elementType 元素类型
     * @param <T>         泛型类型
     * @return List对象
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> elementType) {
        if (StringUtils.isEmpty(json)) {
            return new ArrayList<>();
        }
        
        try {
            JavaType javaType = DEFAULT_MAPPER.getTypeFactory().constructCollectionType(List.class, elementType);
            return DEFAULT_MAPPER.readValue(json, javaType);
        } catch (JsonProcessingException e) {
            log.error("JSON转List失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * JSON字符串转Map
     * 
     * @param json      JSON字符串
     * @param keyType   键类型
     * @param valueType 值类型
     * @param <K>       键泛型类型
     * @param <V>       值泛型类型
     * @return Map对象
     */
    public static <K, V> Map<K, V> fromJsonToMap(String json, Class<K> keyType, Class<V> valueType) {
        if (StringUtils.isEmpty(json)) {
            return new HashMap<>();
        }
        
        try {
            JavaType javaType = DEFAULT_MAPPER.getTypeFactory().constructMapType(Map.class, keyType, valueType);
            return DEFAULT_MAPPER.readValue(json, javaType);
        } catch (JsonProcessingException e) {
            log.error("JSON转Map失败: {}", e.getMessage(), e);
            return new HashMap<>();
        }
    }
    
    /**
     * JSON字符串转Map（String键）
     * 
     * @param json JSON字符串
     * @return Map对象
     */
    public static Map<String, Object> fromJsonToMap(String json) {
        return fromJsonToMap(json, String.class, Object.class);
    }
    
    // ==================== 文件操作 ====================
    
    /**
     * 从文件读取JSON并转换为对象
     * 
     * @param file  文件
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 对象
     */
    public static <T> T fromJsonFile(File file, Class<T> clazz) {
        if (file == null || !file.exists() || clazz == null) {
            return null;
        }
        
        try {
            return DEFAULT_MAPPER.readValue(file, clazz);
        } catch (IOException e) {
            log.error("从文件读取JSON失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 从输入流读取JSON并转换为对象
     * 
     * @param inputStream 输入流
     * @param clazz       目标类型
     * @param <T>         泛型类型
     * @return 对象
     */
    public static <T> T fromJsonStream(InputStream inputStream, Class<T> clazz) {
        if (inputStream == null || clazz == null) {
            return null;
        }
        
        try {
            return DEFAULT_MAPPER.readValue(inputStream, clazz);
        } catch (IOException e) {
            log.error("从输入流读取JSON失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 将对象写入JSON文件
     * 
     * @param obj  对象
     * @param file 文件
     * @return 是否成功
     */
    public static boolean toJsonFile(Object obj, File file) {
        if (obj == null || file == null) {
            return false;
        }
        
        try {
            // 确保父目录存在
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            PRETTY_MAPPER.writeValue(file, obj);
            return true;
        } catch (IOException e) {
            log.error("写入JSON文件失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    // ==================== JSON节点操作 ====================
    
    /**
     * 创建空的ObjectNode
     * 
     * @return ObjectNode
     */
    public static ObjectNode createObjectNode() {
        return DEFAULT_MAPPER.createObjectNode();
    }
    
    /**
     * 创建空的ArrayNode
     * 
     * @return ArrayNode
     */
    public static ArrayNode createArrayNode() {
        return DEFAULT_MAPPER.createArrayNode();
    }
    
    /**
     * 解析JSON字符串为JsonNode
     * 
     * @param json JSON字符串
     * @return JsonNode
     */
    public static JsonNode parseToNode(String json) {
        if (StringUtils.isEmpty(json)) {
            return null;
        }
        
        try {
            return DEFAULT_MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            log.error("解析JSON为节点失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取JSON节点的值
     * 
     * @param node JsonNode
     * @param path 路径（支持点分隔）
     * @return 值
     */
    public static String getNodeValue(JsonNode node, String path) {
        if (node == null || StringUtils.isEmpty(path)) {
            return null;
        }
        
        String[] pathParts = path.split("\\.");
        JsonNode current = node;
        
        for (String part : pathParts) {
            if (current == null || !current.has(part)) {
                return null;
            }
            current = current.get(part);
        }
        
        return current != null ? current.asText() : null;
    }
    
    /**
     * 设置JSON节点的值
     * 
     * @param node  ObjectNode
     * @param path  路径（支持点分隔）
     * @param value 值
     */
    public static void setNodeValue(ObjectNode node, String path, Object value) {
        if (node == null || StringUtils.isEmpty(path)) {
            return;
        }
        
        String[] pathParts = path.split("\\.");
        ObjectNode current = node;
        
        // 创建中间节点
        for (int i = 0; i < pathParts.length - 1; i++) {
            String part = pathParts[i];
            if (!current.has(part)) {
                current.set(part, createObjectNode());
            }
            current = (ObjectNode) current.get(part);
        }
        
        // 设置最终值
        String finalKey = pathParts[pathParts.length - 1];
        if (value == null) {
            current.putNull(finalKey);
        } else if (value instanceof String) {
            current.put(finalKey, (String) value);
        } else if (value instanceof Integer) {
            current.put(finalKey, (Integer) value);
        } else if (value instanceof Long) {
            current.put(finalKey, (Long) value);
        } else if (value instanceof Double) {
            current.put(finalKey, (Double) value);
        } else if (value instanceof Boolean) {
            current.put(finalKey, (Boolean) value);
        } else {
            current.set(finalKey, DEFAULT_MAPPER.valueToTree(value));
        }
    }
    
    // ==================== JSON验证 ====================
    
    /**
     * 验证JSON字符串格式是否正确
     * 
     * @param json JSON字符串
     * @return 是否有效
     */
    public static boolean isValidJson(String json) {
        if (StringUtils.isEmpty(json)) {
            return false;
        }
        
        try {
            DEFAULT_MAPPER.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }
    
    /**
     * 验证JSON对象格式是否正确
     * 
     * @param json JSON字符串
     * @return 是否为有效的JSON对象
     */
    public static boolean isValidJsonObject(String json) {
        if (!isValidJson(json)) {
            return false;
        }
        
        try {
            JsonNode node = DEFAULT_MAPPER.readTree(json);
            return node.isObject();
        } catch (JsonProcessingException e) {
            return false;
        }
    }
    
    /**
     * 验证JSON数组格式是否正确
     * 
     * @param json JSON字符串
     * @return 是否为有效的JSON数组
     */
    public static boolean isValidJsonArray(String json) {
        if (!isValidJson(json)) {
            return false;
        }
        
        try {
            JsonNode node = DEFAULT_MAPPER.readTree(json);
            return node.isArray();
        } catch (JsonProcessingException e) {
            return false;
        }
    }
    
    // ==================== 对象转换 ====================
    
    /**
     * 对象转换（通过JSON）
     * 
     * @param source 源对象
     * @param target 目标类型
     * @param <T>    泛型类型
     * @return 转换后的对象
     */
    public static <T> T convertValue(Object source, Class<T> target) {
        if (source == null || target == null) {
            return null;
        }
        
        try {
            return DEFAULT_MAPPER.convertValue(source, target);
        } catch (IllegalArgumentException e) {
            log.error("对象转换失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 对象转换（通过JSON，TypeReference）
     * 
     * @param source        源对象
     * @param typeReference 类型引用
     * @param <T>           泛型类型
     * @return 转换后的对象
     */
    public static <T> T convertValue(Object source, TypeReference<T> typeReference) {
        if (source == null || typeReference == null) {
            return null;
        }
        
        try {
            return DEFAULT_MAPPER.convertValue(source, typeReference);
        } catch (IllegalArgumentException e) {
            log.error("对象转换失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 深度复制对象（通过JSON）
     * 
     * @param source 源对象
     * @param clazz  目标类型
     * @param <T>    泛型类型
     * @return 复制后的对象
     */
    public static <T> T deepCopy(T source, Class<T> clazz) {
        if (source == null) {
            return null;
        }
        
        String json = toJson(source);
        return fromJson(json, clazz);
    }
    
    // ==================== 工具方法 ====================
    
    /**
     * 创建ObjectMapper
     * 
     * @param config 配置
     * @return ObjectMapper
     */
    private static ObjectMapper createObjectMapper(JsonConfig config) {
        ObjectMapper mapper = new ObjectMapper();
        
        // 注册Java时间模块
        mapper.registerModule(new JavaTimeModule());
        
        // 设置日期格式
        mapper.setDateFormat(new SimpleDateFormat(config.getDateFormat()));
        
        // 配置序列化选项
        if (config.isIgnoreNull()) {
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        }
        
        if (config.isPrettyPrint()) {
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
        }
        
        if (config.isAllowEmptyBeans()) {
            mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        }
        
        // 配置反序列化选项
        if (config.isIgnoreUnknownProperties()) {
            mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        }
        
        return mapper;
    }
    
    /**
     * 获取或创建ObjectMapper
     * 
     * @param config 配置
     * @return ObjectMapper
     */
    private static ObjectMapper getOrCreateMapper(JsonConfig config) {
        if (config == null) {
            return DEFAULT_MAPPER;
        }
        
        String key = generateConfigKey(config);
        return MAPPER_CACHE.computeIfAbsent(key, k -> createObjectMapper(config));
    }
    
    /**
     * 生成配置键
     * 
     * @param config 配置
     * @return 配置键
     */
    private static String generateConfigKey(JsonConfig config) {
        return String.format("%s_%s_%s_%s_%s",
            config.isIgnoreNull(),
            config.isPrettyPrint(),
            config.getDateFormat(),
            config.isIgnoreUnknownProperties(),
            config.isAllowEmptyBeans());
    }
    
    /**
     * 获取默认ObjectMapper
     * 
     * @return ObjectMapper
     */
    public static ObjectMapper getDefaultMapper() {
        return DEFAULT_MAPPER;
    }
    
    /**
     * 清理缓存
     */
    public static void clearCache() {
        MAPPER_CACHE.clear();
        log.info("JsonUtils缓存已清理");
    }
    
    /**
     * 获取缓存统计信息
     * 
     * @return 缓存统计信息
     */
    public static String getCacheInfo() {
        return String.format("ObjectMapper缓存: %d个实例", MAPPER_CACHE.size());
    }
    
    // ==================== 业务相关方法 ====================
    
    /**
     * 格式化API响应
     * 
     * @param data 响应数据
     * @return 格式化后的JSON字符串
     */
    public static String formatApiResponse(Object data) {
        return toJsonIgnoreNull(data);
    }
    
    /**
     * 解析API请求
     * 
     * @param json  JSON字符串
     * @param clazz 目标类型
     * @param <T>   泛型类型
     * @return 解析后的对象
     */
    public static <T> T parseApiRequest(String json, Class<T> clazz) {
        JsonResult<T> result = fromJsonSafe(json, clazz);
        if (result.isSuccess()) {
            return result.getData();
        } else {
            log.warn("API请求解析失败: {}", result.getError());
            return null;
        }
    }
    
    /**
     * 序列化日志对象
     * 
     * @param obj 对象
     * @return JSON字符串
     */
    public static String serializeForLog(Object obj) {
        if (obj == null) {
            return "null";
        }
        
        // 对于日志，使用忽略null值的配置
        String json = toJsonIgnoreNull(obj);
        
        // 限制日志长度
        if (json != null && json.length() > 1000) {
            return json.substring(0, 1000) + "...";
        }
        
        return json;
    }
    
    /**
     * 合并JSON对象
     * 
     * @param json1 JSON字符串1
     * @param json2 JSON字符串2
     * @return 合并后的JSON字符串
     */
    public static String mergeJson(String json1, String json2) {
        if (StringUtils.isEmpty(json1)) {
            return json2;
        }
        if (StringUtils.isEmpty(json2)) {
            return json1;
        }
        
        try {
            ObjectNode node1 = (ObjectNode) DEFAULT_MAPPER.readTree(json1);
            ObjectNode node2 = (ObjectNode) DEFAULT_MAPPER.readTree(json2);
            
            // 将node2的字段合并到node1
            node2.fields().forEachRemaining(entry -> {
                node1.set(entry.getKey(), entry.getValue());
            });
            
            return DEFAULT_MAPPER.writeValueAsString(node1);
        } catch (JsonProcessingException e) {
            log.error("合并JSON失败: {}", e.getMessage(), e);
            return json1;
        }
    }
    
    // ==================== 私有构造方法 ====================
    
    /**
     * 私有构造方法，防止实例化
     */
    private JsonUtils() {
        throw new UnsupportedOperationException("JsonUtils是工具类，不能被实例化");
    }
}