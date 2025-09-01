package com.ecommerce.product.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 商品SKU视图对象
 * 用于返回商品规格信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductSkuVO {

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 规格属性
     * 解析后的规格属性Map，如：{"颜色": "红色", "尺寸": "L"}
     */
    private Map<String, String> attributes;

    /**
     * 规格属性（原始JSON）
     * 原始的JSON格式规格属性
     */
    private String attributesJson;

    /**
     * 规格属性描述
     * 格式化后的规格描述，如：红色/L
     */
    private String attributesDesc;

    /**
     * SKU图片
     */
    private String image;

    /**
     * SKU价格
     */
    private BigDecimal price;

    /**
     * SKU价格（格式化）
     */
    private String priceFormatted;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 原价（格式化）
     */
    private String originalPriceFormatted;

    /**
     * SKU库存
     */
    private Integer stock;

    /**
     * SKU重量（克）
     */
    private Integer weight;

    /**
     * SKU体积（立方厘米）
     */
    private Integer volume;

    /**
     * SKU状态
     * 0-禁用，1-启用
     */
    private Integer status;

    /**
     * SKU状态描述
     */
    private String statusDesc;

    /**
     * 销量
     */
    private Integer sales;

    /**
     * 条形码
     */
    private String barcode;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否有库存
     */
    private Boolean hasStock;

    /**
     * 是否默认选中
     * 用于前端默认选中某个SKU
     */
    private Boolean isDefault;

    /**
     * 库存状态描述
     * 如：现货、预售、缺货等
     */
    private String stockStatusDesc;

    /**
     * 预计发货时间
     * 当库存不足时的预计发货时间
     */
    private String estimatedShipTime;
}