package com.ecommerce.product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分类树形结构VO
 * 
 * @author system
 * @since 2024-01-01
 */
@Data
@Schema(description = "分类树形结构VO")
public class CategoryTreeVO {
    
    @Schema(description = "分类ID")
    private Long id;
    
    @Schema(description = "分类名称")
    private String name;
    
    @Schema(description = "分类编码")
    private String code;
    
    @Schema(description = "父分类ID")
    private Long parentId;
    
    @Schema(description = "分类层级")
    private Integer level;
    
    @Schema(description = "排序值")
    private Integer sortOrder;
    
    @Schema(description = "分类图标")
    private String icon;
    
    @Schema(description = "分类图片")
    private String image;
    
    @Schema(description = "分类描述")
    private String description;
    
    @Schema(description = "分类状态（1-启用，0-禁用）")
    private Integer status;
    
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;
    
    @Schema(description = "子分类列表")
    private List<CategoryTreeVO> children;
}