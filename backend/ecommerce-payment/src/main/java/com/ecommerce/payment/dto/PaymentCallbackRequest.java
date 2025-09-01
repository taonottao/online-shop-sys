package com.ecommerce.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 支付回调请求DTO
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "支付回调请求")
public class PaymentCallbackRequest {
    
    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;
    
    @Schema(description = "回调参数")
    private Map<String, String> params;
    
    @Schema(description = "请求体内容")
    private String body;
    
    @Schema(description = "请求头信息")
    private Map<String, String> headers;
    
    @Schema(description = "签名")
    private String signature;
    
    @Schema(description = "时间戳")
    private String timestamp;
    
    @Schema(description = "随机数")
    private String nonce;
    
    @Schema(description = "证书序列号（微信支付）")
    private String serialNo;
    
    @Schema(description = "回调类型", example = "PAYMENT")
    private String callbackType;
}