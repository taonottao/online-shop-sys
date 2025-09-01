package com.ecommerce.review.domain.entity;

import com.ecommerce.common.domain.entity.BaseEntity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品评价实体类
 * 对应数据库表：reviews
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reviews")
public class Review extends BaseEntity {

    /**
     * 用户ID
     * 关联用户表
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 商品ID
     * 关联商品表
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKU ID
     * 关联商品SKU表
     */
    @TableField("sku_id")
    private Long skuId;

    /**
     * 订单ID
     * 关联订单表
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 订单商品ID
     * 关联订单商品表
     */
    @TableField("order_item_id")
    private Long orderItemId;

    /**
     * 评价等级
     * 1-非常不满意，2-不满意，3-一般，4-满意，5-非常满意
     */
    @TableField("rating")
    private Integer rating;

    /**
     * 评价内容
     */
    @TableField("content")
    private String content;

    /**
     * 评价图片
     * 多张图片URL，用逗号分隔
     */
    @TableField("images")
    private String images;

    /**
     * 评价类型
     * 1-好评，2-中评，3-差评
     */
    @TableField("review_type")
    private Integer reviewType;

    /**
     * 是否匿名评价
     * true-匿名，false-实名
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous;

    /**
     * 评价状态
     * 0-待审核，1-已通过，2-已拒绝
     */
    @TableField("status")
    private Integer status;

    /**
     * 点赞数
     */
    @TableField("like_count")
    private Integer likeCount;

    /**
     * 商家回复
     */
    @TableField("merchant_reply")
    private String merchantReply;

    /**
     * 商家回复时间
     */
    @TableField("reply_time")
    private String replyTime;

    /**
     * 是否置顶
     * true-置顶显示，false-正常显示
     */
    @TableField("is_top")
    private Boolean isTop;

    /**
     * 审核备注
     */
    @TableField("audit_remark")
    private String auditRemark;

    /**
     * 规格属性
     * JSON格式存储购买时的商品规格
     */
    @TableField("attributes")
    private String attributes;
}