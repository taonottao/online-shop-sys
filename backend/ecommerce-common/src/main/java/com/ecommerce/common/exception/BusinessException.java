package com.ecommerce.common.exception;

import com.ecommerce.common.result.ResultCode;
import com.ecommerce.common.enums.ErrorCode;

/**
 * 业务异常类
 * 用于处理业务逻辑中的异常情况，提供统一的异常处理机制
 * 继承自RuntimeException，无需强制捕获
 * 
 * @author ecommerce-system
 * @since 2024
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 详细错误信息
     */
    private String detailMessage;

    /**
     * 错误数据
     */
    private Object data;

    /**
     * 默认构造方法
     */
    public BusinessException() {
        super();
        this.code = ResultCode.INTERNAL_SERVER_ERROR.getCode();
        this.message = ResultCode.INTERNAL_SERVER_ERROR.getMessage();
    }

    /**
     * 构造方法
     * 
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.INTERNAL_SERVER_ERROR.getCode();
        this.message = message;
    }

    /**
     * 构造方法
     * 
     * @param code 错误码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造方法
     * 
     * @param resultCode 结果码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 构造方法
     * 
     * @param resultCode 结果码枚举
     * @param detailMessage 详细错误信息
     */
    public BusinessException(ResultCode resultCode, String detailMessage) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
        this.detailMessage = detailMessage;
    }

    /**
     * 构造方法
     * 
     * @param resultCode 结果码枚举
     * @param data 错误数据
     */
    public BusinessException(ResultCode resultCode, Object data) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
        this.data = data;
    }

    /**
     * 构造方法
     * 
     * @param code 错误码
     * @param message 错误消息
     * @param detailMessage 详细错误信息
     */
    public BusinessException(Integer code, String message, String detailMessage) {
        super(message);
        this.code = code;
        this.message = message;
        this.detailMessage = detailMessage;
    }

    /**
     * 构造方法
     * 
     * @param code 错误码
     * @param message 错误消息
     * @param data 错误数据
     */
    public BusinessException(Integer code, String message, Object data) {
        super(message);
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 构造方法
     * 
     * @param message 错误消息
     * @param cause 原因异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.INTERNAL_SERVER_ERROR.getCode();
        this.message = message;
    }

    /**
     * 构造方法
     * 
     * @param code 错误码
     * @param message 错误消息
     * @param cause 原因异常
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造方法
     * 
     * @param resultCode 结果码枚举
     * @param cause 原因异常
     */
    public BusinessException(ResultCode resultCode, Throwable cause) {
        super(resultCode.getMessage(), cause);
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 构造方法
     * 
     * @param errorCode 错误码枚举
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }

    /**
     * 构造方法
     * 
     * @param errorCode 错误码枚举
     * @param detailMessage 详细错误信息
     */
    public BusinessException(ErrorCode errorCode, String detailMessage) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
        this.detailMessage = detailMessage;
    }

    /**
     * 构造方法
     * 
     * @param errorCode 错误码枚举
     * @param cause 原因异常
     */
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }

    /**
     * 静态工厂方法 - 创建业务异常
     * 
     * @param message 错误消息
     * @return 业务异常
     */
    public static BusinessException of(String message) {
        return new BusinessException(message);
    }

    /**
     * 静态工厂方法 - 创建业务异常
     * 
     * @param code 错误码
     * @param message 错误消息
     * @return 业务异常
     */
    public static BusinessException of(Integer code, String message) {
        return new BusinessException(code, message);
    }

    /**
     * 静态工厂方法 - 创建业务异常
     * 
     * @param resultCode 结果码枚举
     * @return 业务异常
     */
    public static BusinessException of(ResultCode resultCode) {
        return new BusinessException(resultCode);
    }

    /**
     * 静态工厂方法 - 创建业务异常
     * 
     * @param resultCode 结果码枚举
     * @param detailMessage 详细错误信息
     * @return 业务异常
     */
    public static BusinessException of(ResultCode resultCode, String detailMessage) {
        return new BusinessException(resultCode, detailMessage);
    }

    /**
     * 静态工厂方法 - 创建业务异常
     * 
     * @param resultCode 结果码枚举
     * @param data 错误数据
     * @return 业务异常
     */
    public static BusinessException of(ResultCode resultCode, Object data) {
        return new BusinessException(resultCode, data);
    }

    /**
     * 获取错误码
     * 
     * @return 错误码
     */
    public Integer getCode() {
        return code;
    }
    
    /**
     * 设置错误码
     * 
     * @param code 错误码
     */
    public void setCode(Integer code) {
        this.code = code;
    }
    
    /**
     * 获取错误消息
     * 
     * @return 错误消息
     */
    @Override
    public String getMessage() {
        return message;
    }
    
    /**
     * 设置错误消息
     * 
     * @param message 错误消息
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * 获取详细错误信息
     * 
     * @return 详细错误信息
     */
    public String getDetailMessage() {
        return detailMessage;
    }
    
    /**
     * 设置详细错误信息
     * 
     * @param detailMessage 详细错误信息
     */
    public void setDetailMessage(String detailMessage) {
        this.detailMessage = detailMessage;
    }
    
    /**
     * 获取错误数据
     * 
     * @return 错误数据
     */
    public Object getData() {
        return data;
    }
    
    /**
     * 设置错误数据
     * 
     * @param data 错误数据
     */
    public void setData(Object data) {
        this.data = data;
    }
    
    /**
     * 设置详细错误信息
     * 
     * @param detailMessage 详细错误信息
     * @return 当前异常对象
     */
    public BusinessException detail(String detailMessage) {
        this.detailMessage = detailMessage;
        return this;
    }

    /**
     * 设置错误数据
     * 
     * @param data 错误数据
     * @return 当前异常对象
     */
    public BusinessException data(Object data) {
        this.data = data;
        return this;
    }

    /**
     * 获取完整的错误消息
     * 包含基本消息和详细消息
     * 
     * @return 完整错误消息
     */
    public String getFullMessage() {
        if (detailMessage != null && !detailMessage.trim().isEmpty()) {
            return message + ": " + detailMessage;
        }
        return message;
    }

    @Override
    public String toString() {
        return "BusinessException{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", detailMessage='" + detailMessage + '\'' +
                ", data=" + data +
                '}';
    }
}