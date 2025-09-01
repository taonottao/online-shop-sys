package com.ecommerce.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 商品库存视图对象
 * 用于返回商品库存信息
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
@Data
@Schema(description = "商品库存视图对象")
public class ProductStockVO {
    
    @Schema(description = "商品ID")
    private Long productId;
    
    @Schema(description = "商品名称")
    private String productName;
    
    @Schema(description = "商品编码")
    private String productCode;
    
    @Schema(description = "总库存")
    private Integer stock;
    
    @Schema(description = "锁定库存")
    private Integer lockedStock;
    
    @Schema(description = "可用库存")
    private Integer availableStock;
    
    @Schema(description = "预警库存")
    private Integer warningStock;
    
    @Schema(description = "是否库存不足")
    private Boolean lowStock;
    
    @Schema(description = "是否缺货")
    private Boolean outOfStock;
    
    /**
     * 计算可用库存
     */
    public Integer getAvailableStock() {
        if (stock == null || lockedStock == null) {
            return 0;
        }
        return stock - lockedStock;
    }
    
    /**
     * 判断是否库存不足
     */
    public Boolean getLowStock() {
        if (warningStock == null || getAvailableStock() == null) {
            return false;
        }
        return getAvailableStock() <= warningStock;
    }
    
    /**
     * 判断是否缺货
     */
    public Boolean getOutOfStock() {
        return getAvailableStock() <= 0;
    }
    
    /**
     * 检查库存是否充足
     * 
     * @param quantity 需要的数量
     * @return 是否充足
     */
    public Boolean isSufficient(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            return true;
        }
        return getAvailableStock() >= quantity;
    }
    
    /**
     * 获取库存状态描述
     */
    public String getStockStatus() {
        if (getOutOfStock()) {
            return "缺货";
        } else if (getLowStock()) {
            return "库存不足";
        } else {
            return "库存充足";
        }
    }
}