package com.ecommerce.product.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 分类创建DTO
 * 用于接收创建分类的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class CategoryCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;

    /**
     * 父分类ID（0表示顶级分类）
     */
    private Long parentId;

    /**
     * 分类图标URL
     */
    @Size(max = 500, message = "分类图标URL长度不能超过500个字符")
    private String iconUrl;

    /**
     * 分类图片URL
     */
    @Size(max = 500, message = "分类图片URL长度不能超过500个字符")
    private String imageUrl;

    /**
     * 分类描述
     */
    @Size(max = 1000, message = "分类描述长度不能超过1000个字符")
    private String description;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;

    /**
     * 是否显示在导航栏
     */
    private Boolean showInNav;
}