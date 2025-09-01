package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付响应DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "支付响应")
public class PaymentResponse {
    
    @Schema(description = "支付ID", example = "1")
    private Long id;
    
    @Schema(description = "支付单号", example = "PAY202401010001")
    private String paymentNo;
    
    @Schema(description = "订单号", example = "ORD202401010001")
    private String orderNo;
    
    @Schema(description = "第三方交易号", example = "2024010122001234567890123456")
    private String thirdPartyTradeNo;
    
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Schema(description = "支付金额", example = "99.99")
    private BigDecimal amount;
    
    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;
    
    @Schema(description = "支付状态", example = "PENDING")
    private String status;
    
    @Schema(description = "支付状态描述", example = "待支付")
    private String statusDesc;
    
    @Schema(description = "商品描述", example = "iPhone 15 Pro Max 256GB")
    private String subject;
    
    @Schema(description = "商品详情", example = "Apple iPhone 15 Pro Max 256GB 深空黑色")
    private String body;
    
    @Schema(description = "支付场景", example = "APP")
    private String paymentScene;
    
    @Schema(description = "支付凭证（用于调起支付）")
    private String paymentCredential;
    
    @Schema(description = "支付二维码（扫码支付）")
    private String qrCode;
    
    @Schema(description = "支付链接（H5支付）")
    private String paymentUrl;
    
    @Schema(description = "客户端IP地址", example = "192.168.1.100")
    private String clientIp;
    
    @Schema(description = "扩展参数", example = "{\"couponId\":123}")
    private String extendParams;
    
    @Schema(description = "支付超时时间")
    private LocalDateTime expireTime;
    
    @Schema(description = "支付完成时间")
    private LocalDateTime paidTime;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    
    /**
     * 获取支付状态描述
     * 
     * @return 状态描述
     */
    public String getStatusDesc() {
        if (status == null) {
            return "未知";
        }
        
        switch (status) {
            case "PENDING":
                return "待支付";
            case "PAYING":
                return "支付中";
            case "SUCCESS":
                return "支付成功";
            case "FAILED":
                return "支付失败";
            case "CANCELLED":
                return "已取消";
            case "REFUNDED":
                return "已退款";
            case "PARTIAL_REFUNDED":
                return "部分退款";
            default:
                return "未知";
        }
    }
}