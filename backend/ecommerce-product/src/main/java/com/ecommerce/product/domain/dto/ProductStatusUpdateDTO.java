package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 商品状态更新DTO
 * 用于更新商品状态
 */
@Data
@Schema(description = "商品状态更新DTO")
public class ProductStatusUpdateDTO {
    
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "1")
    private Long productId;
    
    /**
     * 状态：0-下架，1-上架，2-草稿
     */
    @NotNull(message = "状态不能为空")
    @Schema(description = "状态", example = "1")
    private Integer status;
}