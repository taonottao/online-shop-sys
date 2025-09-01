package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 支付查询请求DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "支付查询请求")
public class PaymentQueryRequest {
    
    @NotNull(message = "用户ID不能为空")
    @Min(value = 1, message = "用户ID必须大于0")
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Size(max = 64, message = "订单号长度不能超过64个字符")
    @Schema(description = "订单号", example = "ORD202401010001")
    private String orderNo;
    
    @Size(max = 64, message = "支付单号长度不能超过64个字符")
    @Schema(description = "支付单号", example = "PAY202401010001")
    private String paymentNo;
    
    @Pattern(regexp = "^(ALIPAY|WECHAT|UNION|BALANCE|POINTS)$", message = "支付方式不正确")
    @Schema(description = "支付方式", example = "ALIPAY", allowableValues = {"ALIPAY", "WECHAT", "UNION", "BALANCE", "POINTS"})
    private String paymentMethod;
    
    @Pattern(regexp = "^(PENDING|PAYING|SUCCESS|FAILED|CANCELLED|REFUNDED|PARTIAL_REFUNDED)$", message = "支付状态不正确")
    @Schema(description = "支付状态", example = "SUCCESS", allowableValues = {"PENDING", "PAYING", "SUCCESS", "FAILED", "CANCELLED", "REFUNDED", "PARTIAL_REFUNDED"})
    private String status;
    
    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    
    @Schema(description = "结束时间")
    private LocalDateTime endTime;
    
    @Min(value = 1, message = "页码必须大于0")
    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;
    
    @Min(value = 1, message = "每页数量必须大于0")
    @Schema(description = "每页数量", example = "10")
    private Integer pageSize = 10;
    
    @Pattern(regexp = "^(createTime|updateTime|amount)$", message = "排序字段不正确")
    @Schema(description = "排序字段", example = "createTime", allowableValues = {"createTime", "updateTime", "amount"})
    private String sortField = "createTime";
    
    @Pattern(regexp = "^(ASC|DESC)$", message = "排序方向不正确")
    @Schema(description = "排序方向", example = "DESC", allowableValues = {"ASC", "DESC"})
    private String sortOrder = "DESC";
}