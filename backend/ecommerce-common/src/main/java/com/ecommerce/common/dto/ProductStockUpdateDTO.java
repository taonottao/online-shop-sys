package com.ecommerce.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 商品库存更新DTO
 * 用于批量更新商品库存
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
@Data
@Schema(description = "商品库存更新DTO")
public class ProductStockUpdateDTO {
    
    @Schema(description = "商品ID", required = true)
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    @Schema(description = "库存数量", required = true)
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    private Integer stock;
    
    @Schema(description = "更新类型：1-设置库存，2-增加库存，3-减少库存")
    private Integer updateType;
    
    @Schema(description = "更新原因")
    private String reason;
    
    /**
     * 更新类型枚举
     */
    public static class UpdateType {
        /** 设置库存 */
        public static final int SET = 1;
        /** 增加库存 */
        public static final int ADD = 2;
        /** 减少库存 */
        public static final int SUBTRACT = 3;
    }
}