package com.ecommerce.payment.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付查询DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "支付查询DTO")
public class PaymentQueryDTO {
    
    @Schema(description = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @Schema(description = "订单号")
    private String orderNo;
    
    @Schema(description = "支付流水号")
    private String paymentNo;
    
    @Schema(description = "支付方式")
    private String paymentMethod;
    
    @Schema(description = "支付状态")
    private String paymentStatus;
    
    @Schema(description = "最小支付金额")
    private BigDecimal minAmount;
    
    @Schema(description = "最大支付金额")
    private BigDecimal maxAmount;
    
    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    
    @Schema(description = "结束时间")
    private LocalDateTime endTime;
    
    @Schema(description = "页码")
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;
    
    @Schema(description = "每页数量")
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer pageSize = 10;
}