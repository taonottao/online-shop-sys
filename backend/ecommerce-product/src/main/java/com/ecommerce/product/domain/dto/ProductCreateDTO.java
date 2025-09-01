package com.ecommerce.product.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品创建DTO
 * 用于接收创建商品的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "商品名称长度不能超过200个字符")
    private String name;

    /**
     * 商品副标题
     */
    @Size(max = 300, message = "商品副标题长度不能超过300个字符")
    private String subtitle;

    /**
     * 商品编码
     */
    @NotBlank(message = "商品编码不能为空")
    @Size(max = 50, message = "商品编码长度不能超过50个字符")
    private String code;

    /**
     * 品牌ID
     */
    @NotNull(message = "品牌ID不能为空")
    private Long brandId;

    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    /**
     * 商品价格
     */
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    private BigDecimal price;

    /**
     * 市场价格
     */
    @DecimalMin(value = "0.01", message = "市场价格必须大于0")
    private BigDecimal marketPrice;

    /**
     * 成本价格
     */
    @DecimalMin(value = "0.01", message = "成本价格必须大于0")
    private BigDecimal costPrice;

    /**
     * 库存数量
     */
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    private Integer stock;

    /**
     * 预警库存
     */
    @Min(value = 0, message = "预警库存不能小于0")
    private Integer lowStock;

    /**
     * 商品重量（克）
     */
    @Min(value = 0, message = "商品重量不能小于0")
    private Integer weight;

    /**
     * 商品体积（立方厘米）
     */
    @Min(value = 0, message = "商品体积不能小于0")
    private Integer volume;

    /**
     * 商品主图
     */
    @NotBlank(message = "商品主图不能为空")
    @Size(max = 500, message = "商品主图URL长度不能超过500个字符")
    private String mainImage;

    /**
     * 商品图片列表
     */
    private List<String> images;

    /**
     * 商品详情
     */
    @Size(max = 10000, message = "商品详情长度不能超过10000个字符")
    private String detail;

    /**
     * 商品描述
     */
    @Size(max = 1000, message = "商品描述长度不能超过1000个字符")
    private String description;

    /**
     * 商品关键词
     */
    @Size(max = 200, message = "商品关键词长度不能超过200个字符")
    private String keywords;

    /**
     * 商品状态（1-上架，0-下架）
     */
    private Integer status;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否推荐
     */
    private Boolean recommended;

    /**
     * 是否新品
     */
    private Boolean isNew;

    /**
     * 是否热销
     */
    private Boolean isHot;

    /**
     * 商品属性列表
     */
    private List<ProductAttributeDTO> attributes;

    /**
     * 商品参数列表
     */
    private List<ProductParameterDTO> parameters;

    /**
     * 商品SKU列表
     */
    private List<ProductSkuDTO> skus;

    /**
     * 商品属性DTO
     */
    @Data
    public static class ProductAttributeDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        /**
         * 属性名称
         */
        @NotBlank(message = "属性名称不能为空")
        private String name;
        
        /**
         * 属性值
         */
        @NotBlank(message = "属性值不能为空")
        private String value;
        
        /**
         * 排序值
         */
        private Integer sortOrder;
    }

    /**
     * 商品参数DTO
     */
    @Data
    public static class ProductParameterDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        /**
         * 参数名称
         */
        @NotBlank(message = "参数名称不能为空")
        private String name;
        
        /**
         * 参数值
         */
        @NotBlank(message = "参数值不能为空")
        private String value;
        
        /**
         * 排序值
         */
        private Integer sortOrder;
    }

    /**
     * 商品SKU DTO
     */
    @Data
    public static class ProductSkuDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        /**
         * SKU编码
         */
        @NotBlank(message = "SKU编码不能为空")
        private String skuCode;
        
        /**
         * SKU名称
         */
        @NotBlank(message = "SKU名称不能为空")
        private String skuName;
        
        /**
         * SKU价格
         */
        @NotNull(message = "SKU价格不能为空")
        @DecimalMin(value = "0.01", message = "SKU价格必须大于0")
        private BigDecimal price;
        
        /**
         * SKU库存
         */
        @NotNull(message = "SKU库存不能为空")
        @Min(value = 0, message = "SKU库存不能小于0")
        private Integer stock;
        
        /**
         * SKU图片
         */
        private String image;
        
        /**
         * 规格属性值
         */
        private String specValues;
    }
}