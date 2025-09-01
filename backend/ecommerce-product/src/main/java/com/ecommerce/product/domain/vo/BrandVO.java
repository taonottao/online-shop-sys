package com.ecommerce.product.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 品牌VO
 * 用于返回品牌信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class BrandVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 品牌ID
     */
    private Long id;

    /**
     * 品牌名称
     */
    private String name;

    /**
     * 品牌英文名称
     */
    private String englishName;

    /**
     * 品牌Logo URL
     */
    private String logoUrl;

    /**
     * 品牌描述
     */
    private String description;

    /**
     * 品牌首字母
     */
    private String firstLetter;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 商品数量
     */
    private Integer productCount;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;
}