package com.ecommerce.product.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品查询数据传输对象
 * 用于接收商品查询时的条件参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ProductQueryDTO {

    /**
     * 页码
     * 默认第1页
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    /**
     * 每页数量
     * 默认20条，最大100条
     */
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer pageSize = 20;

    /**
     * 关键词
     * 可选，搜索商品名称、编码等
     */
    @Size(max = 100, message = "关键词长度不能超过100位")
    private String keyword;

    /**
     * 分类ID
     * 可选，按分类筛选
     */
    private Long categoryId;

    /**
     * 分类ID列表
     * 可选，按多个分类筛选
     */
    private List<Long> categoryIds;

    /**
     * 品牌ID
     * 可选，按品牌筛选
     */
    private Long brandId;

    /**
     * 品牌ID列表
     * 可选，按多个品牌筛选
     */
    private List<Long> brandIds;

    /**
     * 最低价格
     * 可选，价格区间筛选
     */
    @Min(value = 0, message = "最低价格不能小于0")
    private BigDecimal minPrice;

    /**
     * 最高价格
     * 可选，价格区间筛选
     */
    @Min(value = 0, message = "最高价格不能小于0")
    private BigDecimal maxPrice;

    /**
     * 商品状态
     * 可选，0-下架，1-上架
     */
    private Integer status;

    /**
     * 是否有库存
     * 可选，true-有库存，false-无库存
     */
    private Boolean hasStock;

    /**
     * 是否推荐
     * 可选，true-推荐商品，false-普通商品
     */
    private Boolean isRecommend;

    /**
     * 是否新品
     * 可选，true-新品，false-非新品
     */
    private Boolean isNew;

    /**
     * 是否热销
     * 可选，true-热销，false-非热销
     */
    private Boolean isHot;

    /**
     * 排序字段
     * 可选，支持：price（价格）、sales（销量）、views（浏览量）、
     * favorites（收藏量）、rating（评分）、createTime（创建时间）、sortOrder（排序号）
     */
    @Size(max = 20, message = "排序字段长度不能超过20位")
    private String sortField;

    /**
     * 排序方向
     * 可选，asc-升序，desc-降序，默认desc
     */
    @Size(max = 10, message = "排序方向长度不能超过10位")
    private String sortOrder = "desc";

    /**
     * 创建时间开始
     * 可选，按创建时间筛选
     */
    private String createTimeStart;

    /**
     * 创建时间结束
     * 可选，按创建时间筛选
     */
    private String createTimeEnd;

    /**
     * 商品标签
     * 可选，按标签筛选
     */
    private List<String> tags;

    /**
     * 是否包含SKU信息
     * 默认false，如果为true则返回商品的SKU信息
     */
    private Boolean includeSku = false;

    /**
     * 是否包含分类信息
     * 默认false，如果为true则返回商品的分类信息
     */
    private Boolean includeCategory = false;

    /**
     * 是否包含品牌信息
     * 默认false，如果为true则返回商品的品牌信息
     */
    private Boolean includeBrand = false;
}