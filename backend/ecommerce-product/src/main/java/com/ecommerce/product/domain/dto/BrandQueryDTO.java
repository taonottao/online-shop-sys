package com.ecommerce.product.domain.dto;

import com.ecommerce.common.domain.dto.BasePageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 品牌查询DTO
 * 用于接收品牌分页查询的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BrandQueryDTO extends BasePageDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 品牌名称（模糊查询）
     */
    private String name;

    /**
     * 品牌英文名称（模糊查询）
     */
    private String englishName;

    /**
     * 品牌首字母
     */
    private String firstLetter;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;

    /**
     * 关键词搜索（品牌名称或英文名称）
     */
    private String keyword;
}