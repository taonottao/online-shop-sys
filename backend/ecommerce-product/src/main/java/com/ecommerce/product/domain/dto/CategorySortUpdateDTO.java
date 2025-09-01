package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 分类排序更新DTO
 * 用于更新分类排序
 */
@Data
@Schema(description = "分类排序更新DTO")
public class CategorySortUpdateDTO {
    
    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;
    
    /**
     * 排序值
     */
    @NotNull(message = "排序值不能为空")
    @Schema(description = "排序值", example = "100")
    private Integer sort;
}