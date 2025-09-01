package com.ecommerce.product.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品SKU实体类
 * 对应数据库表：product_skus
 * SKU（Stock Keeping Unit）库存量单位，用于区分同一商品的不同规格
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_skus")
public class ProductSku extends BaseEntity {

    /**
     * 商品ID
     * 关联商品表
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKU编码
     * SKU的唯一标识码
     */
    @TableField("sku_code")
    private String skuCode;

    /**
     * SKU名称
     * 包含规格信息的名称，如：iPhone 14 Pro 256GB 深空黑色
     */
    @TableField("sku_name")
    private String skuName;

    /**
     * 规格属性
     * JSON格式存储，如：{"颜色":"黑色","内存":"256GB","版本":"Pro"}
     */
    @TableField("attributes")
    private String attributes;

    /**
     * SKU图片
     * 该规格对应的商品图片URL
     */
    @TableField("image")
    private String image;

    /**
     * SKU价格（分）
     * 使用分为单位避免精度问题
     */
    @TableField("price")
    private Long price;

    /**
     * SKU原价（分）
     * 用于显示折扣信息
     */
    @TableField("original_price")
    private Long originalPrice;

    /**
     * SKU成本价（分）
     * 用于利润计算
     */
    @TableField("cost_price")
    private Long costPrice;

    /**
     * 库存数量
     */
    @TableField("stock")
    private Integer stock;

    /**
     * 预警库存
     * 当库存低于此值时发出预警
     */
    @TableField("warning_stock")
    private Integer warningStock;

    /**
     * 重量（克）
     * 该SKU的重量，用于计算运费
     */
    @TableField("weight")
    private Integer weight;

    /**
     * 体积（立方厘米）
     * 该SKU的体积，用于计算运费和仓储
     */
    @TableField("volume")
    private Integer volume;

    /**
     * SKU状态
     * 0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 销量
     * 该SKU的销售数量
     */
    @TableField("sales_count")
    private Integer salesCount;

    /**
     * 排序号
     * 数值越小排序越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 条形码
     * 商品的条形码，用于扫码识别
     */
    @TableField("barcode")
    private String barcode;
}