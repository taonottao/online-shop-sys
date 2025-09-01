package com.ecommerce.common.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.cglib.beans.BeanCopier;
import org.springframework.cglib.core.Converter;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Bean工具类
 * 提供对象属性复制、Bean操作等功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
public class BeanUtils {
    
    private static final Logger log = LoggerFactory.getLogger(BeanUtils.class);
    
    // ==================== 常量定义 ====================
    
    /** BeanCopier缓存 */
    private static final Map<String, BeanCopier> BEAN_COPIER_CACHE = new ConcurrentHashMap<>();
    
    /** 空属性数组 */
    private static final String[] EMPTY_PROPERTIES = new String[0];
    
    // ==================== 内部类 ====================
    
    /**
     * 复制配置
     */
    public static class CopyConfig {
        /** 是否忽略null值 */
        private boolean ignoreNull = false;
        /** 是否忽略空字符串 */
        private boolean ignoreEmpty = false;
        /** 忽略的属性名 */
        private Set<String> ignoreProperties = new HashSet<>();
        /** 只复制的属性名 */
        private Set<String> includeProperties = new HashSet<>();
        /** 属性名映射 */
        private Map<String, String> propertyMapping = new HashMap<>();
        /** 自定义转换器 */
        private Map<String, Function<Object, Object>> converters = new HashMap<>();
        
        // getter和setter方法
        public boolean isIgnoreNull() { return ignoreNull; }
        public CopyConfig setIgnoreNull(boolean ignoreNull) { this.ignoreNull = ignoreNull; return this; }
        public boolean isIgnoreEmpty() { return ignoreEmpty; }
        public CopyConfig setIgnoreEmpty(boolean ignoreEmpty) { this.ignoreEmpty = ignoreEmpty; return this; }
        public Set<String> getIgnoreProperties() { return ignoreProperties; }
        public CopyConfig setIgnoreProperties(Set<String> ignoreProperties) { this.ignoreProperties = ignoreProperties; return this; }
        public CopyConfig addIgnoreProperty(String property) { this.ignoreProperties.add(property); return this; }
        public Set<String> getIncludeProperties() { return includeProperties; }
        public CopyConfig setIncludeProperties(Set<String> includeProperties) { this.includeProperties = includeProperties; return this; }
        public CopyConfig addIncludeProperty(String property) { this.includeProperties.add(property); return this; }
        public Map<String, String> getPropertyMapping() { return propertyMapping; }
        public CopyConfig setPropertyMapping(Map<String, String> propertyMapping) { this.propertyMapping = propertyMapping; return this; }
        public CopyConfig addPropertyMapping(String source, String target) { this.propertyMapping.put(source, target); return this; }
        public Map<String, Function<Object, Object>> getConverters() { return converters; }
        public CopyConfig setConverters(Map<String, Function<Object, Object>> converters) { this.converters = converters; return this; }
        public CopyConfig addConverter(String property, Function<Object, Object> converter) { this.converters.put(property, converter); return this; }
    }
    
    /**
     * Bean信息
     */
    public static class BeanInfo {
        /** 类名 */
        private final String className;
        /** 属性信息 */
        private final Map<String, PropertyInfo> properties;
        
        public BeanInfo(String className, Map<String, PropertyInfo> properties) {
            this.className = className;
            this.properties = properties;
        }
        
        public String getClassName() { return className; }
        public Map<String, PropertyInfo> getProperties() { return properties; }
        public PropertyInfo getProperty(String name) { return properties.get(name); }
        public Set<String> getPropertyNames() { return properties.keySet(); }
    }
    
    /**
     * 属性信息
     */
    public static class PropertyInfo {
        /** 属性名 */
        private final String name;
        /** 属性类型 */
        private final Class<?> type;
        /** 是否可读 */
        private final boolean readable;
        /** 是否可写 */
        private final boolean writable;
        /** getter方法 */
        private final Method readMethod;
        /** setter方法 */
        private final Method writeMethod;
        
        public PropertyInfo(String name, Class<?> type, boolean readable, boolean writable, 
                          Method readMethod, Method writeMethod) {
            this.name = name;
            this.type = type;
            this.readable = readable;
            this.writable = writable;
            this.readMethod = readMethod;
            this.writeMethod = writeMethod;
        }
        
        // getter方法
        public String getName() { return name; }
        public Class<?> getType() { return type; }
        public boolean isReadable() { return readable; }
        public boolean isWritable() { return writable; }
        public Method getReadMethod() { return readMethod; }
        public Method getWriteMethod() { return writeMethod; }
    }
    
    // ==================== 基础复制方法 ====================
    
    /**
     * 复制对象属性（使用Spring BeanUtils）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        
        try {
            org.springframework.beans.BeanUtils.copyProperties(source, target);
        } catch (Exception e) {
            log.error("复制对象属性失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 复制对象属性（忽略指定属性）
     * 
     * @param source           源对象
     * @param target           目标对象
     * @param ignoreProperties 忽略的属性名
     */
    public static void copyProperties(Object source, Object target, String... ignoreProperties) {
        if (source == null || target == null) {
            return;
        }
        
        try {
            org.springframework.beans.BeanUtils.copyProperties(source, target, ignoreProperties);
        } catch (Exception e) {
            log.error("复制对象属性失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 复制对象属性（忽略null值）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyPropertiesIgnoreNull(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        
        String[] nullPropertyNames = getNullPropertyNames(source);
        copyProperties(source, target, nullPropertyNames);
    }
    
    /**
     * 复制对象属性（自定义配置）
     * 
     * @param source 源对象
     * @param target 目标对象
     * @param config 复制配置
     */
    public static void copyProperties(Object source, Object target, CopyConfig config) {
        if (source == null || target == null || config == null) {
            return;
        }
        
        try {
            BeanWrapper sourceWrapper = new BeanWrapperImpl(source);
            BeanWrapper targetWrapper = new BeanWrapperImpl(target);
            
            PropertyDescriptor[] sourceProperties = sourceWrapper.getPropertyDescriptors();
            
            for (PropertyDescriptor sourceProperty : sourceProperties) {
                String propertyName = sourceProperty.getName();
                
                // 跳过class属性
                if ("class".equals(propertyName)) {
                    continue;
                }
                
                // 检查是否应该忽略
                if (shouldIgnoreProperty(propertyName, config)) {
                    continue;
                }
                
                // 检查是否在包含列表中
                if (!config.getIncludeProperties().isEmpty() && 
                    !config.getIncludeProperties().contains(propertyName)) {
                    continue;
                }
                
                // 获取源属性值
                if (!sourceWrapper.isReadableProperty(propertyName)) {
                    continue;
                }
                
                Object value = sourceWrapper.getPropertyValue(propertyName);
                
                // 检查是否忽略null值
                if (config.isIgnoreNull() && value == null) {
                    continue;
                }
                
                // 检查是否忽略空字符串
                if (config.isIgnoreEmpty() && value instanceof String && 
                    StringUtils.isEmpty((String) value)) {
                    continue;
                }
                
                // 获取目标属性名
                String targetPropertyName = config.getPropertyMapping().getOrDefault(propertyName, propertyName);
                
                // 检查目标属性是否可写
                if (!targetWrapper.isWritableProperty(targetPropertyName)) {
                    continue;
                }
                
                // 应用自定义转换器
                if (config.getConverters().containsKey(propertyName)) {
                    value = config.getConverters().get(propertyName).apply(value);
                }
                
                // 设置目标属性值
                targetWrapper.setPropertyValue(targetPropertyName, value);
            }
        } catch (Exception e) {
            log.error("复制对象属性失败: {}", e.getMessage(), e);
        }
    }
    
    // ==================== 对象创建和复制 ====================
    
    /**
     * 复制对象并创建新实例
     * 
     * @param source      源对象
     * @param targetClass 目标类型
     * @param <T>         泛型类型
     * @return 新对象
     */
    public static <T> T copyToNewInstance(Object source, Class<T> targetClass) {
        if (source == null || targetClass == null) {
            return null;
        }
        
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            copyProperties(source, target);
            return target;
        } catch (Exception e) {
            log.error("复制到新实例失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 复制对象并创建新实例（忽略null值）
     * 
     * @param source      源对象
     * @param targetClass 目标类型
     * @param <T>         泛型类型
     * @return 新对象
     */
    public static <T> T copyToNewInstanceIgnoreNull(Object source, Class<T> targetClass) {
        if (source == null || targetClass == null) {
            return null;
        }
        
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            copyPropertiesIgnoreNull(source, target);
            return target;
        } catch (Exception e) {
            log.error("复制到新实例失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 复制对象并创建新实例（自定义配置）
     * 
     * @param source      源对象
     * @param targetClass 目标类型
     * @param config      复制配置
     * @param <T>         泛型类型
     * @return 新对象
     */
    public static <T> T copyToNewInstance(Object source, Class<T> targetClass, CopyConfig config) {
        if (source == null || targetClass == null) {
            return null;
        }
        
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            copyProperties(source, target, config);
            return target;
        } catch (Exception e) {
            log.error("复制到新实例失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 复制对象并创建新实例（使用供应商）
     * 
     * @param source   源对象
     * @param supplier 目标对象供应商
     * @param <T>      泛型类型
     * @return 新对象
     */
    public static <T> T copyToNewInstance(Object source, Supplier<T> supplier) {
        if (source == null || supplier == null) {
            return null;
        }
        
        try {
            T target = supplier.get();
            copyProperties(source, target);
            return target;
        } catch (Exception e) {
            log.error("复制到新实例失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    // ==================== 集合复制 ====================
    
    /**
     * 复制对象列表
     * 
     * @param sourceList  源对象列表
     * @param targetClass 目标类型
     * @param <S>         源泛型类型
     * @param <T>         目标泛型类型
     * @return 目标对象列表
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }
        
        return sourceList.stream()
            .filter(Objects::nonNull)
            .map(source -> copyToNewInstance(source, targetClass))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * 复制对象列表（自定义配置）
     * 
     * @param sourceList  源对象列表
     * @param targetClass 目标类型
     * @param config      复制配置
     * @param <S>         源泛型类型
     * @param <T>         目标泛型类型
     * @return 目标对象列表
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Class<T> targetClass, CopyConfig config) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }
        
        return sourceList.stream()
            .filter(Objects::nonNull)
            .map(source -> copyToNewInstance(source, targetClass, config))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * 复制对象列表（使用供应商）
     * 
     * @param sourceList 源对象列表
     * @param supplier   目标对象供应商
     * @param <S>        源泛型类型
     * @param <T>        目标泛型类型
     * @return 目标对象列表
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Supplier<T> supplier) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }
        
        return sourceList.stream()
            .filter(Objects::nonNull)
            .map(source -> copyToNewInstance(source, supplier))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    // ==================== CGLIB复制 ====================
    
    /**
     * 使用CGLIB复制对象属性
     * 
     * @param source      源对象
     * @param targetClass 目标类型
     * @param <T>         泛型类型
     * @return 新对象
     */
    public static <T> T copyByCglib(Object source, Class<T> targetClass) {
        if (source == null || targetClass == null) {
            return null;
        }
        
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            copyByCglib(source, target);
            return target;
        } catch (Exception e) {
            log.error("CGLIB复制对象失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 使用CGLIB复制对象属性
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyByCglib(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        
        try {
            BeanCopier copier = getBeanCopier(source.getClass(), target.getClass());
            copier.copy(source, target, null);
        } catch (Exception e) {
            log.error("CGLIB复制对象失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 使用CGLIB复制对象属性（带转换器）
     * 
     * @param source    源对象
     * @param target    目标对象
     * @param converter 转换器
     */
    public static void copyByCglib(Object source, Object target, Converter converter) {
        if (source == null || target == null) {
            return;
        }
        
        try {
            BeanCopier copier = getBeanCopier(source.getClass(), target.getClass(), true);
            copier.copy(source, target, converter);
        } catch (Exception e) {
            log.error("CGLIB复制对象失败: {}", e.getMessage(), e);
        }
    }
    
    // ==================== Bean信息获取 ====================
    
    /**
     * 获取Bean信息
     * 
     * @param clazz 类型
     * @return Bean信息
     */
    public static BeanInfo getBeanInfo(Class<?> clazz) {
        if (clazz == null) {
            return null;
        }
        
        try {
            BeanWrapper wrapper = new BeanWrapperImpl(clazz);
            PropertyDescriptor[] descriptors = wrapper.getPropertyDescriptors();
            
            Map<String, PropertyInfo> properties = new HashMap<>();
            for (PropertyDescriptor descriptor : descriptors) {
                String name = descriptor.getName();
                if ("class".equals(name)) {
                    continue;
                }
                
                PropertyInfo propertyInfo = new PropertyInfo(
                    name,
                    descriptor.getPropertyType(),
                    descriptor.getReadMethod() != null,
                    descriptor.getWriteMethod() != null,
                    descriptor.getReadMethod(),
                    descriptor.getWriteMethod()
                );
                
                properties.put(name, propertyInfo);
            }
            
            return new BeanInfo(clazz.getSimpleName(), properties);
        } catch (Exception e) {
            log.error("获取Bean信息失败: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取对象的所有属性名
     * 
     * @param obj 对象
     * @return 属性名集合
     */
    public static Set<String> getPropertyNames(Object obj) {
        if (obj == null) {
            return new HashSet<>();
        }
        
        BeanInfo beanInfo = getBeanInfo(obj.getClass());
        return beanInfo != null ? beanInfo.getPropertyNames() : new HashSet<>();
    }
    
    /**
     * 获取对象的属性值
     * 
     * @param obj          对象
     * @param propertyName 属性名
     * @return 属性值
     */
    public static Object getPropertyValue(Object obj, String propertyName) {
        if (obj == null || StringUtils.isEmpty(propertyName)) {
            return null;
        }
        
        try {
            BeanWrapper wrapper = new BeanWrapperImpl(obj);
            if (wrapper.isReadableProperty(propertyName)) {
                return wrapper.getPropertyValue(propertyName);
            }
        } catch (Exception e) {
            log.error("获取属性值失败: {}", e.getMessage(), e);
        }
        
        return null;
    }
    
    /**
     * 设置对象的属性值
     * 
     * @param obj          对象
     * @param propertyName 属性名
     * @param value        属性值
     * @return 是否成功
     */
    public static boolean setPropertyValue(Object obj, String propertyName, Object value) {
        if (obj == null || StringUtils.isEmpty(propertyName)) {
            return false;
        }
        
        try {
            BeanWrapper wrapper = new BeanWrapperImpl(obj);
            if (wrapper.isWritableProperty(propertyName)) {
                wrapper.setPropertyValue(propertyName, value);
                return true;
            }
        } catch (Exception e) {
            log.error("设置属性值失败: {}", e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * 获取对象的所有属性值
     * 
     * @param obj 对象
     * @return 属性值映射
     */
    public static Map<String, Object> getPropertyValues(Object obj) {
        if (obj == null) {
            return new HashMap<>();
        }
        
        Map<String, Object> result = new HashMap<>();
        Set<String> propertyNames = getPropertyNames(obj);
        
        for (String propertyName : propertyNames) {
            Object value = getPropertyValue(obj, propertyName);
            result.put(propertyName, value);
        }
        
        return result;
    }
    
    // ==================== 对象比较 ====================
    
    /**
     * 比较两个对象的属性差异
     * 
     * @param obj1 对象1
     * @param obj2 对象2
     * @return 差异属性映射（属性名 -> [值1, 值2]）
     */
    public static Map<String, Object[]> compareProperties(Object obj1, Object obj2) {
        if (obj1 == null || obj2 == null) {
            return new HashMap<>();
        }
        
        Map<String, Object[]> differences = new HashMap<>();
        Set<String> propertyNames = getPropertyNames(obj1);
        
        for (String propertyName : propertyNames) {
            Object value1 = getPropertyValue(obj1, propertyName);
            Object value2 = getPropertyValue(obj2, propertyName);
            
            if (!Objects.equals(value1, value2)) {
                differences.put(propertyName, new Object[]{value1, value2});
            }
        }
        
        return differences;
    }
    
    /**
     * 检查对象是否有空属性
     * 
     * @param obj 对象
     * @return 是否有空属性
     */
    public static boolean hasNullProperties(Object obj) {
        if (obj == null) {
            return true;
        }
        
        Set<String> propertyNames = getPropertyNames(obj);
        for (String propertyName : propertyNames) {
            Object value = getPropertyValue(obj, propertyName);
            if (value == null) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 获取对象的空属性名
     * 
     * @param obj 对象
     * @return 空属性名数组
     */
    public static String[] getNullPropertyNames(Object obj) {
        if (obj == null) {
            return EMPTY_PROPERTIES;
        }
        
        List<String> nullProperties = new ArrayList<>();
        Set<String> propertyNames = getPropertyNames(obj);
        
        for (String propertyName : propertyNames) {
            Object value = getPropertyValue(obj, propertyName);
            if (value == null) {
                nullProperties.add(propertyName);
            }
        }
        
        return nullProperties.toArray(new String[0]);
    }
    
    // ==================== 类型转换 ====================
    
    /**
     * 转换属性值类型
     * 
     * @param value      原值
     * @param targetType 目标类型
     * @return 转换后的值
     */
    public static Object convertValue(Object value, Class<?> targetType) {
        if (value == null || targetType == null) {
            return value;
        }
        
        // 如果类型相同，直接返回
        if (targetType.isAssignableFrom(value.getClass())) {
            return value;
        }
        
        try {
            // 字符串转换
            if (targetType == String.class) {
                return value.toString();
            }
            
            // 数字类型转换
            if (value instanceof Number) {
                Number number = (Number) value;
                if (targetType == Integer.class || targetType == int.class) {
                    return number.intValue();
                } else if (targetType == Long.class || targetType == long.class) {
                    return number.longValue();
                } else if (targetType == Double.class || targetType == double.class) {
                    return number.doubleValue();
                } else if (targetType == Float.class || targetType == float.class) {
                    return number.floatValue();
                } else if (targetType == BigDecimal.class) {
                    return BigDecimal.valueOf(number.doubleValue());
                }
            }
            
            // 字符串转数字
            if (value instanceof String) {
                String str = (String) value;
                if (StringUtils.isEmpty(str)) {
                    return null;
                }
                
                if (targetType == Integer.class || targetType == int.class) {
                    return Integer.valueOf(str);
                } else if (targetType == Long.class || targetType == long.class) {
                    return Long.valueOf(str);
                } else if (targetType == Double.class || targetType == double.class) {
                    return Double.valueOf(str);
                } else if (targetType == Float.class || targetType == float.class) {
                    return Float.valueOf(str);
                } else if (targetType == BigDecimal.class) {
                    return new BigDecimal(str);
                } else if (targetType == Boolean.class || targetType == boolean.class) {
                    return Boolean.valueOf(str);
                }
            }
            
            // 布尔类型转换
            if (targetType == Boolean.class || targetType == boolean.class) {
                if (value instanceof Number) {
                    return ((Number) value).intValue() != 0;
                }
                return Boolean.valueOf(value.toString());
            }
            
        } catch (Exception e) {
            log.warn("类型转换失败: {} -> {}, 值: {}", value.getClass(), targetType, value);
        }
        
        return value;
    }
    
    // ==================== 工具方法 ====================
    
    /**
     * 获取BeanCopier
     * 
     * @param sourceClass 源类型
     * @param targetClass 目标类型
     * @return BeanCopier
     */
    private static BeanCopier getBeanCopier(Class<?> sourceClass, Class<?> targetClass) {
        return getBeanCopier(sourceClass, targetClass, false);
    }
    
    /**
     * 获取BeanCopier
     * 
     * @param sourceClass   源类型
     * @param targetClass   目标类型
     * @param useConverter  是否使用转换器
     * @return BeanCopier
     */
    private static BeanCopier getBeanCopier(Class<?> sourceClass, Class<?> targetClass, boolean useConverter) {
        String key = generateCopierKey(sourceClass, targetClass, useConverter);
        return BEAN_COPIER_CACHE.computeIfAbsent(key, k -> 
            BeanCopier.create(sourceClass, targetClass, useConverter));
    }
    
    /**
     * 生成BeanCopier缓存键
     * 
     * @param sourceClass  源类型
     * @param targetClass  目标类型
     * @param useConverter 是否使用转换器
     * @return 缓存键
     */
    private static String generateCopierKey(Class<?> sourceClass, Class<?> targetClass, boolean useConverter) {
        return sourceClass.getName() + "_" + targetClass.getName() + "_" + useConverter;
    }
    
    /**
     * 检查是否应该忽略属性
     * 
     * @param propertyName 属性名
     * @param config       配置
     * @return 是否忽略
     */
    private static boolean shouldIgnoreProperty(String propertyName, CopyConfig config) {
        return config.getIgnoreProperties().contains(propertyName);
    }
    
    /**
     * 清理缓存
     */
    public static void clearCache() {
        BEAN_COPIER_CACHE.clear();
        log.info("BeanUtils缓存已清理");
    }
    
    /**
     * 获取缓存统计信息
     * 
     * @return 缓存统计信息
     */
    public static String getCacheInfo() {
        return String.format("BeanCopier缓存: %d个实例", BEAN_COPIER_CACHE.size());
    }
    
    // ==================== 业务相关方法 ====================
    
    /**
     * Entity转DTO
     * 
     * @param entity   实体对象
     * @param dtoClass DTO类型
     * @param <T>      泛型类型
     * @return DTO对象
     */
    public static <T> T entityToDto(Object entity, Class<T> dtoClass) {
        return copyToNewInstance(entity, dtoClass);
    }
    
    /**
     * DTO转Entity
     * 
     * @param dto         DTO对象
     * @param entityClass 实体类型
     * @param <T>         泛型类型
     * @return 实体对象
     */
    public static <T> T dtoToEntity(Object dto, Class<T> entityClass) {
        CopyConfig config = new CopyConfig().setIgnoreNull(true);
        return copyToNewInstance(dto, entityClass, config);
    }
    
    /**
     * Entity列表转DTO列表
     * 
     * @param entityList 实体列表
     * @param dtoClass   DTO类型
     * @param <T>        泛型类型
     * @return DTO列表
     */
    public static <T> List<T> entityListToDtoList(List<?> entityList, Class<T> dtoClass) {
        return copyList(entityList, dtoClass);
    }
    
    /**
     * DTO列表转Entity列表
     * 
     * @param dtoList     DTO列表
     * @param entityClass 实体类型
     * @param <T>         泛型类型
     * @return 实体列表
     */
    public static <T> List<T> dtoListToEntityList(List<?> dtoList, Class<T> entityClass) {
        CopyConfig config = new CopyConfig().setIgnoreNull(true);
        return copyList(dtoList, entityClass, config);
    }
    
    /**
     * 更新实体对象（只更新非null字段）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void updateEntity(Object source, Object target) {
        copyPropertiesIgnoreNull(source, target);
    }
    
    /**
     * 创建对象的浅拷贝
     * 
     * @param source 源对象
     * @param <T>    泛型类型
     * @return 拷贝对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T shallowCopy(T source) {
        if (source == null) {
            return null;
        }
        
        return (T) copyToNewInstance(source, source.getClass());
    }
    
    // ==================== 静态初始化 ====================
    
    static {
        log.info("BeanUtils工具类初始化完成");
    }
    
    // ==================== 私有构造方法 ====================
    
    /**
     * 私有构造方法，防止实例化
     */
    private BeanUtils() {
        throw new UnsupportedOperationException("BeanUtils是工具类，不能被实例化");
    }
}