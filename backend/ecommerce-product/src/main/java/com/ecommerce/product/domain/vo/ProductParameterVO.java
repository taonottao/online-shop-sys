package com.ecommerce.product.domain.vo;

import lombok.Data;

/**
 * 商品参数视图对象
 * 用于返回商品详细参数信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductParameterVO {

    /**
     * 参数组名称
     * 如：基本信息、规格参数、包装信息等
     */
    private String groupName;

    /**
     * 参数名称
     * 如：品牌、型号、尺寸、重量等
     */
    private String paramName;

    /**
     * 参数值
     * 如：Apple、iPhone 15、6.1英寸、171g等
     */
    private String paramValue;

    /**
     * 参数单位
     * 如：英寸、克、毫米等
     */
    private String unit;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否重要参数
     * 重要参数会在商品详情页突出显示
     */
    private Boolean isImportant;

    /**
     * 参数类型
     * 1-文本，2-数字，3-日期，4-链接
     */
    private Integer type;

    /**
     * 参数类型描述
     */
    private String typeDesc;

    /**
     * 参数描述
     * 对该参数的详细说明
     */
    private String description;
}