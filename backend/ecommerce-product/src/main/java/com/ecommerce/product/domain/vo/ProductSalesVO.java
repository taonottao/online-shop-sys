package com.ecommerce.product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品销售统计VO
 * 用于返回商品销售相关统计信息
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@Schema(description = "商品销售统计VO")
public class ProductSalesVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String productName;

    /**
     * 销售数量
     */
    @Schema(description = "销售数量")
    private Integer salesCount;

    /**
     * 销售金额
     */
    @Schema(description = "销售金额")
    private BigDecimal salesAmount;

    /**
     * 退款数量
     */
    @Schema(description = "退款数量")
    private Integer refundCount;

    /**
     * 退款金额
     */
    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    /**
     * 净销售数量
     */
    @Schema(description = "净销售数量")
    private Integer netSalesCount;

    /**
     * 净销售金额
     */
    @Schema(description = "净销售金额")
    private BigDecimal netSalesAmount;

    /**
     * 平均单价
     */
    @Schema(description = "平均单价")
    private BigDecimal averagePrice;

    /**
     * 统计时间段开始
     */
    @Schema(description = "统计时间段开始")
    private String startDate;

    /**
     * 统计时间段结束
     */
    @Schema(description = "统计时间段结束")
    private String endDate;
}