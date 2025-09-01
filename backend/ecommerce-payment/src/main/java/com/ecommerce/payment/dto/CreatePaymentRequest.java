package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 创建支付请求DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "创建支付请求")
public class CreatePaymentRequest {
    
    @NotBlank(message = "订单号不能为空")
    @Size(max = 64, message = "订单号长度不能超过64个字符")
    @Schema(description = "订单号", example = "ORD202401010001")
    private String orderNo;
    
    @NotNull(message = "支付金额不能为空")
    @DecimalMin(value = "0.01", message = "支付金额必须大于0.01")
    @DecimalMax(value = "999999.99", message = "支付金额不能超过999999.99")
    @Digits(integer = 6, fraction = 2, message = "支付金额格式不正确")
    @Schema(description = "支付金额", example = "99.99")
    private BigDecimal amount;
    
    @NotBlank(message = "支付方式不能为空")
    @Pattern(regexp = "^(ALIPAY|WECHAT|UNION|BALANCE|POINTS)$", message = "支付方式不正确")
    @Schema(description = "支付方式", example = "ALIPAY", allowableValues = {"ALIPAY", "WECHAT", "UNION", "BALANCE", "POINTS"})
    private String paymentMethod;
    
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Size(max = 200, message = "商品描述长度不能超过200个字符")
    @Schema(description = "商品描述", example = "iPhone 15 Pro Max 256GB")
    private String subject;
    
    @Size(max = 500, message = "商品详情长度不能超过500个字符")
    @Schema(description = "商品详情", example = "Apple iPhone 15 Pro Max 256GB 深空黑色")
    private String body;
    
    @Pattern(regexp = "^(APP|WAP|WEB|SCAN)$", message = "支付场景不正确")
    @Schema(description = "支付场景", example = "APP", allowableValues = {"APP", "WAP", "WEB", "SCAN"})
    private String paymentScene;
    
    @Size(max = 200, message = "回调地址长度不能超过200个字符")
    @Schema(description = "支付成功回调地址", example = "https://api.example.com/payment/callback")
    private String notifyUrl;
    
    @Size(max = 200, message = "返回地址长度不能超过200个字符")
    @Schema(description = "支付完成返回地址", example = "https://www.example.com/payment/result")
    private String returnUrl;
    
    @Size(max = 32, message = "客户端IP长度不能超过32个字符")
    @Schema(description = "客户端IP地址", example = "192.168.1.100")
    private String clientIp;
    
    @Size(max = 500, message = "扩展参数长度不能超过500个字符")
    @Schema(description = "扩展参数（JSON格式）", example = "{\"couponId\":123}")
    private String extendParams;
    
    @Min(value = 1, message = "超时时间必须大于0")
    @Max(value = 1440, message = "超时时间不能超过1440分钟")
    @Schema(description = "支付超时时间（分钟）", example = "30")
    private Integer timeoutMinutes;
}