package com.ecommerce.common.exception;

import com.ecommerce.common.result.Result;
import com.ecommerce.common.result.ResultCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.nio.file.AccessDeniedException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理系统中的各种异常，提供友好的错误响应
 * 使用@RestControllerAdvice注解，自动处理所有Controller抛出的异常
 * 
 * @author ecommerce-system
 * @since 2024
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常
     * 
     * @param e 业务异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Object> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {}, 请求路径: {}", e.getFullMessage(), request.getRequestURI());
        
        return Result.error(ResultCode.BAD_REQUEST.getCode(), e.getMessage())
                .traceId(getTraceId(request));
    }

    /**
     * 处理参数校验异常（@Valid注解）
     * 
     * @param e 参数校验异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("参数校验异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String errorMessage = fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        
        return Result.error(ResultCode.VALIDATION_ERROR.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理参数绑定异常
     * 
     * @param e 参数绑定异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleBindException(BindException e, HttpServletRequest request) {
        log.warn("参数绑定异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String errorMessage = fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        
        return Result.error(ResultCode.VALIDATION_ERROR.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理约束违反异常（@Validated注解）
     * 
     * @param e 约束违反异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        log.warn("约束违反异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        String errorMessage = violations.stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining(", "));
        
        return Result.error(ResultCode.VALIDATION_ERROR.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理缺少请求参数异常
     * 
     * @param e 缺少请求参数异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.warn("缺少请求参数异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        String errorMessage = "缺少必需的请求参数: " + e.getParameterName();
        return Result.error(ResultCode.BAD_REQUEST.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理参数类型不匹配异常
     * 
     * @param e 参数类型不匹配异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.warn("参数类型不匹配异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        String errorMessage = "参数类型不匹配: " + e.getName() + "，期望类型: " + e.getRequiredType().getSimpleName();
        return Result.error(ResultCode.BAD_REQUEST.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理HTTP消息不可读异常
     * 
     * @param e HTTP消息不可读异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.warn("HTTP消息不可读异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        String errorMessage = "请求体格式错误或无法解析";
        return Result.error(ResultCode.BAD_REQUEST.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理HTTP请求方法不支持异常
     * 
     * @param e HTTP请求方法不支持异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Object> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.warn("HTTP请求方法不支持异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        String errorMessage = "不支持的请求方法: " + e.getMethod() + "，支持的方法: " + String.join(", ", e.getSupportedMethods());
        return Result.error(ResultCode.METHOD_NOT_ALLOWED.getCode(), errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理HTTP媒体类型不支持异常
     * 
     * @param e HTTP媒体类型不支持异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<Object> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e, HttpServletRequest request) {
        log.warn("HTTP媒体类型不支持异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        String errorMessage = "不支持的媒体类型: " + e.getContentType();
        return Result.error(415, errorMessage)
                .traceId(getTraceId(request));
    }

    /**
     * 处理404异常
     * 
     * @param e 404异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Object> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.warn("404异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        return Result.error(ResultCode.NOT_FOUND)
                .traceId(getTraceId(request));
    }

    /**
     * 处理文件上传大小超限异常
     * 
     * @param e 文件上传大小超限异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e, HttpServletRequest request) {
        log.warn("文件上传大小超限异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        return Result.error(ResultCode.FILE_SIZE_LIMIT)
                .traceId(getTraceId(request));
    }

    /**
     * 处理访问拒绝异常
     * 
     * @param e 访问拒绝异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Object> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        log.warn("访问拒绝异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        return Result.error(ResultCode.FORBIDDEN)
                .traceId(getTraceId(request));
    }

    /**
     * 处理SQL异常
     * 
     * @param e SQL异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(SQLException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Object> handleSQLException(SQLException e, HttpServletRequest request) {
        log.error("SQL异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "数据库操作异常")
                .traceId(getTraceId(request));
    }

    /**
     * 处理空指针异常
     * 
     * @param e 空指针异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Object> handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        log.error("空指针异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "系统内部错误")
                .traceId(getTraceId(request));
    }

    /**
     * 处理非法参数异常
     * 
     * @param e 非法参数异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Object> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("非法参数异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI());
        
        return Result.error(ResultCode.BAD_REQUEST.getCode(), e.getMessage())
                .traceId(getTraceId(request));
    }

    /**
     * 处理运行时异常
     * 
     * @param e 运行时异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Object> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR)
                .traceId(getTraceId(request));
    }

    /**
     * 处理其他未知异常
     * 
     * @param e 异常
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Object> handleException(Exception e, HttpServletRequest request) {
        log.error("未知异常: {}, 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR)
                .traceId(getTraceId(request));
    }

    /**
     * 获取请求追踪ID
     * 优先从请求头中获取，如果没有则生成一个
     * 
     * @param request HTTP请求
     * @return 追踪ID
     */
    private String getTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        if (traceId == null || traceId.trim().isEmpty()) {
            traceId = java.util.UUID.randomUUID().toString().replace("-", "");
        }
        return traceId;
    }
}