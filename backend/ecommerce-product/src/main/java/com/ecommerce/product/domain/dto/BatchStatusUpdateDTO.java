package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量状态更新DTO
 * 用于批量更新状态
 */
@Data
@Schema(description = "批量状态更新DTO")
public class BatchStatusUpdateDTO {
    
    /**
     * ID列表
     */
    @NotEmpty(message = "ID列表不能为空")
    @Schema(description = "ID列表", example = "[1, 2, 3]")
    private List<Long> ids;
    
    /**
     * 状态：0-禁用，1-启用
     */
    @NotNull(message = "状态不能为空")
    @Schema(description = "状态", example = "1")
    private Integer status;
}