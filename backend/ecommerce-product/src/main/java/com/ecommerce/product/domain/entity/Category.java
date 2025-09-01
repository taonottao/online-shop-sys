package com.ecommerce.product.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;

/**
 * 商品分类实体类
 * 对应数据库表：categories
 * 支持多级分类结构
 * 
 * @author ecommerce-system
 * @since 2024
 */
@TableName("categories")
public class Category extends BaseEntity {

    /**
     * 分类名称
     */
    @TableField("name")
    private String name;

    /**
     * 父分类ID
     * 0表示顶级分类
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 分类层级
     * 1-一级分类，2-二级分类，3-三级分类
     */
    @TableField("level")
    private Integer level;

    /**
     * 排序号
     * 数值越小排序越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 分类图标
     * 图标URL或图标类名
     */
    @TableField("icon")
    private String icon;

    /**
     * 分类图片
     * 分类展示图片URL
     */
    @TableField("image")
    private String image;

    /**
     * 分类描述
     */
    @TableField("description")
    private String description;

    /**
     * 分类状态
     * 0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * SEO关键词
     * 用于搜索引擎优化
     */
    @TableField("seo_keywords")
    private String seoKeywords;

    /**
     * SEO描述
     * 用于搜索引擎优化
     */
    @TableField("seo_description")
    private String seoDescription;

    // Getter and Setter methods
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public void setSeoDescription(String seoDescription) {
        this.seoDescription = seoDescription;
    }
}