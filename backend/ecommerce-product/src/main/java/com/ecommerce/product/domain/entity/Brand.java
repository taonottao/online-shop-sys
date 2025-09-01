package com.ecommerce.product.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 品牌实体类
 * 对应数据库表：brands
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("brands")
public class Brand extends BaseEntity {

    /**
     * 品牌名称
     */
    @TableField("name")
    private String name;

    /**
     * 品牌英文名称
     */
    @TableField("english_name")
    private String englishName;

    /**
     * 品牌LOGO
     * 品牌标志图片URL
     */
    @TableField("logo")
    private String logo;

    /**
     * 品牌描述
     */
    @TableField("description")
    private String description;

    /**
     * 品牌故事
     * 详细的品牌介绍
     */
    @TableField("story")
    private String story;

    /**
     * 品牌官网
     */
    @TableField("website")
    private String website;

    /**
     * 排序号
     * 数值越小排序越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 品牌状态
     * 0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否推荐
     * true-推荐品牌，false-普通品牌
     */
    @TableField("is_recommended")
    private Boolean isRecommended;

    /**
     * 品牌首字母
     * 用于按字母排序和检索
     */
    @TableField("first_letter")
    private String firstLetter;
}