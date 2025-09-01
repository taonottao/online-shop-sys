package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 支付统计响应DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "支付统计响应")
public class PaymentStatisticsResponse {
    
    @Schema(description = "总支付金额", example = "10000.00")
    private BigDecimal totalAmount;
    
    @Schema(description = "总支付笔数", example = "100")
    private Long totalCount;
    
    @Schema(description = "成功支付金额", example = "9500.00")
    private BigDecimal successAmount;
    
    @Schema(description = "成功支付笔数", example = "95")
    private Long successCount;
    
    @Schema(description = "失败支付金额", example = "300.00")
    private BigDecimal failedAmount;
    
    @Schema(description = "失败支付笔数", example = "3")
    private Long failedCount;
    
    @Schema(description = "退款金额", example = "200.00")
    private BigDecimal refundAmount;
    
    @Schema(description = "退款笔数", example = "2")
    private Long refundCount;
    
    @Schema(description = "支付成功率", example = "95.0")
    private Double successRate;
    
    @Schema(description = "平均支付金额", example = "100.00")
    private BigDecimal avgAmount;
    
    @Schema(description = "支付方式统计")
    private List<PaymentMethodStatistics> paymentMethodStats;
    
    @Schema(description = "每日支付统计")
    private List<DailyPaymentStatistics> dailyStats;
    
    @Schema(description = "每小时支付统计")
    private List<HourlyPaymentStatistics> hourlyStats;
    
    /**
     * 支付方式统计
     */
    @Data
    @Schema(description = "支付方式统计")
    public static class PaymentMethodStatistics {
        
        @Schema(description = "支付方式", example = "ALIPAY")
        private String paymentMethod;
        
        @Schema(description = "支付方式名称", example = "支付宝")
        private String paymentMethodName;
        
        @Schema(description = "支付金额", example = "5000.00")
        private BigDecimal amount;
        
        @Schema(description = "支付笔数", example = "50")
        private Long count;
        
        @Schema(description = "占比", example = "50.0")
        private Double percentage;
    }
    
    /**
     * 每日支付统计
     */
    @Data
    @Schema(description = "每日支付统计")
    public static class DailyPaymentStatistics {
        
        @Schema(description = "日期", example = "2024-01-01")
        private String date;
        
        @Schema(description = "支付金额", example = "1000.00")
        private BigDecimal amount;
        
        @Schema(description = "支付笔数", example = "10")
        private Long count;
        
        @Schema(description = "成功金额", example = "950.00")
        private BigDecimal successAmount;
        
        @Schema(description = "成功笔数", example = "9")
        private Long successCount;
    }
    
    /**
     * 每小时支付统计
     */
    @Data
    @Schema(description = "每小时支付统计")
    public static class HourlyPaymentStatistics {
        
        @Schema(description = "小时", example = "14")
        private Integer hour;
        
        @Schema(description = "支付金额", example = "500.00")
        private BigDecimal amount;
        
        @Schema(description = "支付笔数", example = "5")
        private Long count;
    }
}