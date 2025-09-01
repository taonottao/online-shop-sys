package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 商品销量更新DTO
 * 用于更新商品销量信息
 */
@Data
@Schema(description = "商品销量更新DTO")
public class ProductSalesUpdateDTO {
    
    /**
     * 销量
     */
    @NotNull(message = "销量不能为空")
    @Min(value = 0, message = "销量不能小于0")
    @Schema(description = "销量", example = "100")
    private Integer sales;
    
    /**
     * 更新类型：INCREMENT-增加，DECREMENT-减少，SET-设置
     */
    @Schema(description = "更新类型", example = "INCREMENT")
    private String updateType = "SET";
}