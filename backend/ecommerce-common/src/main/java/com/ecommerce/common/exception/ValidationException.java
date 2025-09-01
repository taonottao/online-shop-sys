package com.ecommerce.common.exception;

import com.ecommerce.common.result.ResultCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 参数校验异常类
 * 专门用于处理参数校验失败的情况
 * 提供详细的校验错误信息，便于前端展示
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ValidationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * 校验错误详情
     * key: 字段名，value: 错误消息列表
     */
    private Map<String, List<String>> fieldErrors;

    /**
     * 全局校验错误
     */
    private List<String> globalErrors;

    /**
     * 默认构造方法
     */
    public ValidationException() {
        super(ResultCode.VALIDATION_ERROR);
    }

    /**
     * 构造方法
     * 
     * @param message 错误消息
     */
    public ValidationException(String message) {
        super(ResultCode.VALIDATION_ERROR.getCode(), message);
    }

    /**
     * 构造方法
     * 
     * @param message 错误消息
     * @param fieldErrors 字段错误详情
     */
    public ValidationException(String message, Map<String, List<String>> fieldErrors) {
        super(ResultCode.VALIDATION_ERROR.getCode(), message);
        this.fieldErrors = fieldErrors;
    }

    /**
     * 构造方法
     * 
     * @param message 错误消息
     * @param fieldErrors 字段错误详情
     * @param globalErrors 全局错误
     */
    public ValidationException(String message, Map<String, List<String>> fieldErrors, List<String> globalErrors) {
        super(ResultCode.VALIDATION_ERROR.getCode(), message);
        this.fieldErrors = fieldErrors;
        this.globalErrors = globalErrors;
    }

    /**
     * 构造方法
     * 
     * @param fieldErrors 字段错误详情
     */
    public ValidationException(Map<String, List<String>> fieldErrors) {
        super(ResultCode.VALIDATION_ERROR);
        this.fieldErrors = fieldErrors;
    }

    /**
     * 构造方法
     * 
     * @param fieldErrors 字段错误详情
     * @param globalErrors 全局错误
     */
    public ValidationException(Map<String, List<String>> fieldErrors, List<String> globalErrors) {
        super(ResultCode.VALIDATION_ERROR);
        this.fieldErrors = fieldErrors;
        this.globalErrors = globalErrors;
    }

    /**
     * 静态工厂方法 - 创建参数校验异常
     * 
     * @param message 错误消息
     * @return 参数校验异常
     */
    public static ValidationException of(String message) {
        return new ValidationException(message);
    }

    /**
     * 静态工厂方法 - 创建参数校验异常
     * 
     * @param fieldErrors 字段错误详情
     * @return 参数校验异常
     */
    public static ValidationException of(Map<String, List<String>> fieldErrors) {
        return new ValidationException(fieldErrors);
    }

    /**
     * 静态工厂方法 - 创建参数校验异常
     * 
     * @param message 错误消息
     * @param fieldErrors 字段错误详情
     * @return 参数校验异常
     */
    public static ValidationException of(String message, Map<String, List<String>> fieldErrors) {
        return new ValidationException(message, fieldErrors);
    }

    /**
     * 静态工厂方法 - 创建参数校验异常
     * 
     * @param fieldErrors 字段错误详情
     * @param globalErrors 全局错误
     * @return 参数校验异常
     */
    public static ValidationException of(Map<String, List<String>> fieldErrors, List<String> globalErrors) {
        return new ValidationException(fieldErrors, globalErrors);
    }

    /**
     * 静态工厂方法 - 创建参数校验异常
     * 
     * @param message 错误消息
     * @param fieldErrors 字段错误详情
     * @param globalErrors 全局错误
     * @return 参数校验异常
     */
    public static ValidationException of(String message, Map<String, List<String>> fieldErrors, List<String> globalErrors) {
        return new ValidationException(message, fieldErrors, globalErrors);
    }

    /**
     * 设置字段错误详情
     * 
     * @param fieldErrors 字段错误详情
     * @return 当前异常对象
     */
    public ValidationException fieldErrors(Map<String, List<String>> fieldErrors) {
        this.fieldErrors = fieldErrors;
        return this;
    }

    /**
     * 设置全局错误
     * 
     * @param globalErrors 全局错误
     * @return 当前异常对象
     */
    public ValidationException globalErrors(List<String> globalErrors) {
        this.globalErrors = globalErrors;
        return this;
    }

    /**
     * 是否有字段错误
     * 
     * @return 是否有字段错误
     */
    public boolean hasFieldErrors() {
        return fieldErrors != null && !fieldErrors.isEmpty();
    }

    /**
     * 是否有全局错误
     * 
     * @return 是否有全局错误
     */
    public boolean hasGlobalErrors() {
        return globalErrors != null && !globalErrors.isEmpty();
    }

    /**
     * 获取字段错误数量
     * 
     * @return 字段错误数量
     */
    public int getFieldErrorCount() {
        if (fieldErrors == null) {
            return 0;
        }
        return fieldErrors.values().stream()
                .mapToInt(List::size)
                .sum();
    }

    /**
     * 获取全局错误数量
     * 
     * @return 全局错误数量
     */
    public int getGlobalErrorCount() {
        return globalErrors == null ? 0 : globalErrors.size();
    }

    /**
     * 获取总错误数量
     * 
     * @return 总错误数量
     */
    public int getTotalErrorCount() {
        return getFieldErrorCount() + getGlobalErrorCount();
    }

    /**
     * 获取第一个字段错误消息
     * 
     * @return 第一个字段错误消息，如果没有则返回null
     */
    public String getFirstFieldError() {
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return null;
        }
        
        return fieldErrors.values().stream()
                .filter(errors -> errors != null && !errors.isEmpty())
                .findFirst()
                .map(errors -> errors.get(0))
                .orElse(null);
    }

    /**
     * 获取第一个全局错误消息
     * 
     * @return 第一个全局错误消息，如果没有则返回null
     */
    public String getFirstGlobalError() {
        if (globalErrors == null || globalErrors.isEmpty()) {
            return null;
        }
        return globalErrors.get(0);
    }

    /**
     * 获取第一个错误消息
     * 优先返回字段错误，如果没有则返回全局错误
     * 
     * @return 第一个错误消息
     */
    public String getFirstError() {
        String fieldError = getFirstFieldError();
        if (fieldError != null) {
            return fieldError;
        }
        return getFirstGlobalError();
    }

    @Override
    public String toString() {
        return "ValidationException{" +
                "code=" + getCode() +
                ", message='" + getMessage() + '\'' +
                ", fieldErrors=" + fieldErrors +
                ", globalErrors=" + globalErrors +
                ", totalErrors=" + getTotalErrorCount() +
                '}';
    }
}