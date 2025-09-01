package com.ecommerce.product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 商品库存VO
 * 用于返回商品库存信息
 */
@Data
@Schema(description = "商品库存VO")
public class ProductStockVO {
    
    /**
     * 商品ID
     */
    @Schema(description = "商品ID", example = "1")
    private Long productId;
    
    /**
     * 商品名称
     */
    @Schema(description = "商品名称", example = "iPhone 14 Pro")
    private String productName;
    
    /**
     * 库存数量
     */
    @Schema(description = "库存数量", example = "100")
    private Integer stock;
    
    /**
     * 可用库存（扣除锁定库存）
     */
    @Schema(description = "可用库存", example = "95")
    private Integer availableStock;
    
    /**
     * 锁定库存
     */
    @Schema(description = "锁定库存", example = "5")
    private Integer lockedStock;
    
    /**
     * 库存状态：0-缺货，1-有库存，2-库存不足
     */
    @Schema(description = "库存状态", example = "1")
    private Integer stockStatus;
    
    /**
     * 库存状态描述
     */
    @Schema(description = "库存状态描述", example = "有库存")
    private String stockStatusDesc;
    
    public ProductStockVO() {}
    
    public ProductStockVO(Long productId, String productName, Integer stock) {
        this.productId = productId;
        this.productName = productName;
        this.stock = stock;
        this.availableStock = stock;
        this.lockedStock = 0;
        this.stockStatus = stock > 0 ? 1 : 0;
        this.stockStatusDesc = stock > 0 ? "有库存" : "缺货";
    }
}