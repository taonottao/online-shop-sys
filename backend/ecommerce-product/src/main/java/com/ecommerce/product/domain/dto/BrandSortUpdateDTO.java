package com.ecommerce.product.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 品牌排序更新DTO
 * 用于接收品牌排序更新的请求参数
 * 
 * @author ecommerce-system
 * @since 2024-01-01
 */
@Data
public class BrandSortUpdateDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 排序值
     */
    @NotNull(message = "排序值不能为空")
    private Integer sort;
    
    /**
     * 更新原因（可选）
     */
    private String reason;
}