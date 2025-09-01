package com.ecommerce.product.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量查询DTO
 * 用于批量查询操作的通用DTO
 */
@Data
@Schema(description = "批量查询DTO")
public class BatchQueryDTO {
    
    /**
     * ID列表
     */
    @NotEmpty(message = "ID列表不能为空")
    @Size(max = 100, message = "批量查询数量不能超过100个")
    @Schema(description = "ID列表", example = "[1, 2, 3]")
    private List<Long> ids;
}