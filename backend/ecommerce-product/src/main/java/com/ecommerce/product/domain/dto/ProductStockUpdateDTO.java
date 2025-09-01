package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 商品库存更新DTO
 * 用于更新商品库存信息
 */
@Data
@Schema(description = "商品库存更新DTO")
public class ProductStockUpdateDTO {
    
    /**
     * 商品ID
     */
    @Schema(description = "商品ID", example = "1")
    private Long productId;
    
    /**
     * 库存数量
     */
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    @Schema(description = "库存数量", example = "100")
    private Integer stock;
    
    /**
     * 更新类型：INCREMENT-增加，DECREMENT-减少，SET-设置
     */
    @Schema(description = "更新类型", example = "INCREMENT")
    private String updateType = "SET";
    
    /**
     * 更新数量（当updateType为INCREMENT或DECREMENT时使用）
     */
    @Schema(description = "更新数量", example = "10")
    private Integer quantity;
    
    public ProductStockUpdateDTO() {}
    
    public ProductStockUpdateDTO(Long productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
        this.updateType = "INCREMENT";
    }
    
    /**
     * 更新类型枚举
     */
    public enum UpdateType {
        INCREMENT, DECREMENT, SET
    }
}