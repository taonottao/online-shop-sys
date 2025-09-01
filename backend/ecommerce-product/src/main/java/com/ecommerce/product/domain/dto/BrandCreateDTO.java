package com.ecommerce.product.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 品牌创建DTO
 * 用于接收创建品牌的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class BrandCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 品牌名称
     */
    @NotBlank(message = "品牌名称不能为空")
    @Size(max = 50, message = "品牌名称长度不能超过50个字符")
    private String name;

    /**
     * 品牌英文名称
     */
    @Size(max = 100, message = "品牌英文名称长度不能超过100个字符")
    private String englishName;

    /**
     * 品牌Logo URL
     */
    @Size(max = 500, message = "品牌Logo URL长度不能超过500个字符")
    private String logoUrl;

    /**
     * 品牌描述
     */
    @Size(max = 1000, message = "品牌描述长度不能超过1000个字符")
    private String description;

    /**
     * 品牌首字母
     */
    @Size(max = 1, message = "品牌首字母长度不能超过1个字符")
    private String firstLetter;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;
}