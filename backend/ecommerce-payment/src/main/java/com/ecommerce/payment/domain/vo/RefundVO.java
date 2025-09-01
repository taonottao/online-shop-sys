package com.ecommerce.payment.domain.vo;

import com.ecommerce.payment.domain.enums.RefundStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款信息视图对象
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@Data
@Schema(description = "退款信息视图对象")
public class RefundVO {
    
    /**
     * 退款ID
     */
    @Schema(description = "退款ID", example = "1")
    private Long id;
    
    /**
     * 支付ID
     */
    @Schema(description = "支付ID", example = "1")
    private Long paymentId;
    
    /**
     * 订单号
     */
    @Schema(description = "订单号", example = "ORD20240101001")
    private String orderNo;
    
    /**
     * 退款流水号
     */
    @Schema(description = "退款流水号", example = "REF20240101001")
    private String refundNo;
    
    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    /**
     * 退款金额
     */
    @Schema(description = "退款金额", example = "99.99")
    private BigDecimal refundAmount;
    
    /**
     * 退款原因
     */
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
    @Schema(description = "退款方式", example = "ORIGINAL")
    private String refundMethod;
    
    /**
     * 退款状态
     */
    @Schema(description = "退款状态", example = "PENDING")
    private String status;
    
    /**
     * 退款状态描述
     */
    @Schema(description = "退款状态描述", example = "待处理")
    private String statusDesc;
    
    /**
     * 第三方退款号
     */
    @Schema(description = "第三方退款号", example = "wx_refund_123456")
    private String thirdPartyRefundNo;
    
    /**
     * 退款时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "退款时间", example = "2024-01-01 12:00:00")
    private LocalDateTime refundTime;
    
    /**
     * 失败原因
     */
    @Schema(description = "失败原因", example = "余额不足")
    private String failureReason;
    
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
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
    
    /**
     * 备注
     */
    @Schema(description = "备注", example = "客服处理")
    private String remark;
    
    /**
     * 获取退款状态名称
     * 
     * @return 退款状态名称
     */
    public String getStatusName() {
        if (status == null) {
            return "未知";
        }
        try {
            return RefundStatus.valueOf(status).getDescription();
        } catch (IllegalArgumentException e) {
            return "未知";
        }
    }
    
    /**
     * 获取退款方式名称
     * 
     * @return 退款方式名称
     */
    public String getRefundMethodName() {
        if (refundMethod == null) {
            return "未知";
        }
        switch (refundMethod) {
            case "ORIGINAL":
                return "原路退回";
            case "BALANCE":
                return "退回余额";
            case "BANK_CARD":
                return "银行卡";
            default:
                return "未知";
        }
    }
}