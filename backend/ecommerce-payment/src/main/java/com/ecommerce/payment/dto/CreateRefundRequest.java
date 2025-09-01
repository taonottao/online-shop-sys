package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 创建退款请求DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "创建退款请求")
public class CreateRefundRequest {
    
    @NotNull(message = "支付ID不能为空")
    @Min(value = 1, message = "支付ID必须大于0")
    @Schema(description = "支付ID", example = "1")
    private Long paymentId;
    
    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额必须大于0.01")
    @DecimalMax(value = "999999.99", message = "退款金额不能超过999999.99")
    @Digits(integer = 6, fraction = 2, message = "退款金额格式不正确")
    @Schema(description = "退款金额", example = "50.00")
    private BigDecimal refundAmount;
    
    @NotBlank(message = "退款原因不能为空")
    @Size(max = 200, message = "退款原因长度不能超过200个字符")
    @Schema(description = "退款原因", example = "商品质量问题")
    private String refundReason;
    
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Size(max = 500, message = "退款描述长度不能超过500个字符")
    @Schema(description = "退款描述", example = "用户申请退款，商品存在质量问题")
    private String description;
    
    @Size(max = 200, message = "回调地址长度不能超过200个字符")
    @Schema(description = "退款结果回调地址", example = "https://api.example.com/refund/callback")
    private String notifyUrl;
    
    @Size(max = 500, message = "扩展参数长度不能超过500个字符")
    @Schema(description = "扩展参数（JSON格式）", example = "{\"orderId\":123}")
    private String extendParams;
}