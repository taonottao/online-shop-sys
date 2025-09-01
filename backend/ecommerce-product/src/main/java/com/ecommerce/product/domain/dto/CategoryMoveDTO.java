package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 分类移动DTO
 * 用于移动分类到其他父分类下
 */
@Data
@Schema(description = "分类移动DTO")
public class CategoryMoveDTO {
    
    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;
    
    /**
     * 目标父分类ID，为null表示移动到根级别
     */
    @Schema(description = "目标父分类ID", example = "2")
    private Long targetParentId;
    
    /**
     * 目标位置索引
     */
    @Schema(description = "目标位置索引", example = "0")
    private Integer targetIndex;
}