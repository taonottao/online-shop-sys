package com.ecommerce.product.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 批量删除DTO
 * 用于接收批量删除操作的请求参数
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
@Data
public class BatchDeleteDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 要删除的ID列表
     */
    @NotEmpty(message = "删除ID列表不能为空")
    private List<Long> ids;
    
    /**
     * 删除原因（可选）
     */
    private String reason;
}