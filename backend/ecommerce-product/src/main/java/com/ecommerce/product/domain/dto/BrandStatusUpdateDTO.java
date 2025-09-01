package com.ecommerce.product.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 品牌状态更新DTO
 * 用于接收品牌状态更新的请求参数
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
@Data
public class BrandStatusUpdateDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 新状态
     * 0-禁用，1-启用
     */
    @NotNull(message = "状态不能为空")
    private Integer status;
    
    /**
     * 更新原因（可选）
     */
    private String reason;
}