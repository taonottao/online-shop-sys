package com.ecommerce.payment.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 退款创建请求DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "退款创建请求DTO")
public class RefundCreateDTO {
    
    /**
     * 支付ID
     */
    @NotNull(message = "支付ID不能为空")
    @Schema(description = "支付ID", example = "1")
    private Long paymentId;
    
    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    @Schema(description = "订单号", example = "ORD20240101001")
    private String orderNo;
    
    /**
     * 退款金额
     */
    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额必须大于0")
    @Schema(description = "退款金额", example = "99.99")
    private BigDecimal refundAmount;
    
    /**
     * 退款原因
     */
    @NotBlank(message = "退款原因不能为空")
    @Schema(description = "退款原因", example = "商品质量问题")
    private String refundReason;
    
    /**
     * 退款说明
     */
    @Schema(description = "退款说明", example = "商品存在质量缺陷，申请全额退款")
    private String refundDescription;
    
    /**
     * 退款方式
     */
    @Schema(description = "退款方式", example = "ORIGINAL", allowableValues = {"ORIGINAL", "BALANCE", "BANK_CARD"})
    private String refundMethod = "ORIGINAL";
    
    /**
     * 操作员ID
     */
    @Schema(description = "操作员ID", example = "1")
    private Long operatorId;
    
    /**
     * 操作员姓名
     */
    @Schema(description = "操作员姓名", example = "管理员")
    private String operatorName;
    
    /**
     * 备注
     */
    @Schema(description = "备注", example = "客服处理")
    private String remark;
}