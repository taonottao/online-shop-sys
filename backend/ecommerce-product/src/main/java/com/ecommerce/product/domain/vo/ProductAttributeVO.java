package com.ecommerce.product.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 商品属性视图对象
 * 用于返回商品规格属性信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductAttributeVO {

    /**
     * 属性名称
     * 如：颜色、尺寸、内存等
     */
    private String attributeName;

    /**
     * 属性值列表
     * 该属性的所有可选值
     */
    private List<AttributeValueVO> values;

    /**
     * 是否必选
     * 用户是否必须选择该属性
     */
    private Boolean required;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 属性类型
     * 1-文本，2-图片，3-颜色
     */
    private Integer type;

    /**
     * 属性类型描述
     */
    private String typeDesc;

    /**
     * 属性值视图对象
     */
    @Data
    public static class AttributeValueVO {

        /**
         * 属性值
         * 如：红色、L、128GB等
         */
        private String value;

        /**
         * 属性值显示名称
         * 用于前端显示，可能与value不同
         */
        private String displayName;

        /**
         * 属性值图片
         * 当属性类型为图片时使用
         */
        private String image;

        /**
         * 属性值颜色
         * 当属性类型为颜色时使用，如：#FF0000
         */
        private String color;

        /**
         * 是否可选
         * 该属性值是否可以选择（是否有库存）
         */
        private Boolean available;

        /**
         * 是否默认选中
         */
        private Boolean isDefault;

        /**
         * 排序号
         */
        private Integer sortOrder;

        /**
         * 库存数量
         * 该属性值对应的库存数量
         */
        private Integer stock;

        /**
         * 价格差异
         * 选择该属性值时的价格差异，正数表示加价，负数表示减价
         */
        private String priceDiff;
    }
}