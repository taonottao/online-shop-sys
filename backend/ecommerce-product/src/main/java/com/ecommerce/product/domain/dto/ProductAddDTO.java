package com.ecommerce.product.domain.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品添加数据传输对象
 * 用于接收添加商品时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductAddDTO {

    /**
     * 商品名称
     * 必填，长度1-200位
     */
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "商品名称长度不能超过200位")
    private String productName;

    /**
     * 商品编码
     * 可选，如果不填则系统自动生成
     */
    @Size(max = 50, message = "商品编码长度不能超过50位")
    private String productCode;

    /**
     * 分类ID
     * 必填，关联商品分类表
     */
    @NotNull(message = "商品分类不能为空")
    private Long categoryId;

    /**
     * 品牌ID
     * 可选，关联品牌表
     */
    private Long brandId;

    /**
     * 商品主图
     * 必填，商品的主要展示图片
     */
    @NotBlank(message = "商品主图不能为空")
    @Size(max = 500, message = "商品主图URL长度不能超过500位")
    private String mainImage;

    /**
     * 商品图片集合
     * 可选，多张商品图片，JSON格式存储
     */
    private List<String> images;

    /**
     * 商品详情
     * 可选，富文本格式的商品详细描述
     */
    private String detail;

    /**
     * 商品价格
     * 必填，商品的销售价格
     */
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    @Digits(integer = 10, fraction = 2, message = "商品价格格式不正确")
    private BigDecimal price;

    /**
     * 商品库存
     * 必填，商品的库存数量
     */
    @NotNull(message = "商品库存不能为空")
    @Min(value = 0, message = "商品库存不能小于0")
    private Integer stock;

    /**
     * 商品重量（克）
     * 可选，用于计算运费
     */
    @Min(value = 0, message = "商品重量不能小于0")
    private Integer weight;

    /**
     * 商品体积（立方厘米）
     * 可选，用于计算运费
     */
    @Min(value = 0, message = "商品体积不能小于0")
    private Integer volume;

    /**
     * 排序号
     * 可选，数值越小排序越靠前
     */
    private Integer sortOrder;

    /**
     * SEO关键词
     * 可选，用于搜索引擎优化
     */
    @Size(max = 200, message = "SEO关键词长度不能超过200位")
    private String seoKeywords;

    /**
     * SEO描述
     * 可选，用于搜索引擎优化
     */
    @Size(max = 500, message = "SEO描述长度不能超过500位")
    private String seoDescription;

    /**
     * 备注
     * 可选，商品的备注信息
     */
    @Size(max = 500, message = "备注长度不能超过500位")
    private String remark;

    /**
     * 商品SKU列表
     * 可选，如果商品有多个规格则需要填写
     */
    private List<ProductSkuAddDTO> skuList;

    /**
     * 商品SKU添加DTO
     */
    @Data
    public static class ProductSkuAddDTO {

        /**
         * SKU名称
         * 必填，SKU的显示名称
         */
        @NotBlank(message = "SKU名称不能为空")
        @Size(max = 200, message = "SKU名称长度不能超过200位")
        private String skuName;

        /**
         * 规格属性
         * 必填，JSON格式存储规格信息
         */
        @NotBlank(message = "规格属性不能为空")
        private String attributes;

        /**
         * SKU图片
         * 可选，SKU的展示图片
         */
        @Size(max = 500, message = "SKU图片URL长度不能超过500位")
        private String image;

        /**
         * SKU价格
         * 必填，SKU的销售价格
         */
        @NotNull(message = "SKU价格不能为空")
        @DecimalMin(value = "0.01", message = "SKU价格必须大于0")
        @Digits(integer = 10, fraction = 2, message = "SKU价格格式不正确")
        private BigDecimal price;

        /**
         * SKU库存
         * 必填，SKU的库存数量
         */
        @NotNull(message = "SKU库存不能为空")
        @Min(value = 0, message = "SKU库存不能小于0")
        private Integer stock;

        /**
         * SKU重量（克）
         * 可选，用于计算运费
         */
        @Min(value = 0, message = "SKU重量不能小于0")
        private Integer weight;

        /**
         * SKU体积（立方厘米）
         * 可选，用于计算运费
         */
        @Min(value = 0, message = "SKU体积不能小于0")
        private Integer volume;

        /**
         * 条形码
         * 可选，SKU的条形码
         */
        @Size(max = 50, message = "条形码长度不能超过50位")
        private String barcode;

        /**
         * 排序号
         * 可选，数值越小排序越靠前
         */
        private Integer sortOrder;
    }
}