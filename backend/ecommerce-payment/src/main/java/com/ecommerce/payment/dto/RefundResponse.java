package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款响应DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "退款响应")
public class RefundResponse {
    
    @Schema(description = "退款ID", example = "1")
    private Long id;
    
    @Schema(description = "退款单号", example = "REF202401010001")
    private String refundNo;
    
    @Schema(description = "支付ID", example = "1")
    private Long paymentId;
    
    @Schema(description = "支付单号", example = "PAY202401010001")
    private String paymentNo;
    
    @Schema(description = "订单号", example = "ORD202401010001")
    private String orderNo;
    
    @Schema(description = "第三方退款号", example = "2024010122001234567890123456")
    private String thirdPartyRefundNo;
    
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Schema(description = "退款金额", example = "50.00")
    private BigDecimal refundAmount;
    
    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;
    
    @Schema(description = "退款状态", example = "PENDING")
    private String status;
    
    @Schema(description = "退款状态描述", example = "退款申请中")
    private String statusDesc;
    
    @Schema(description = "退款原因", example = "商品质量问题")
    private String refundReason;
    
    @Schema(description = "退款描述", example = "用户申请退款，商品存在质量问题")
    private String description;
    
    @Schema(description = "失败原因")
    private String failureReason;
    
    @Schema(description = "扩展参数", example = "{\"orderId\":123}")
    private String extendParams;
    
    @Schema(description = "退款完成时间")
    private LocalDateTime refundTime;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    
    /**
     * 获取退款状态描述
     * 
     * @return 状态描述
     */
    public String getStatusDesc() {
        if (status == null) {
            return "未知";
        }
        
        switch (status) {
            case "PENDING":
                return "退款申请中";
            case "PROCESSING":
                return "退款处理中";
            case "SUCCESS":
                return "退款成功";
            case "FAILED":
                return "退款失败";
            case "CANCELLED":
                return "退款已取消";
            default:
                return "未知";
        }
    }
}