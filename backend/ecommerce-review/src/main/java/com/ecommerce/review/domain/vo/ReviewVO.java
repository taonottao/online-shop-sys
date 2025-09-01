package com.ecommerce.review.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 评价信息视图对象
 * 用于返回商品评价信息给前端
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ReviewVO {

    /**
     * 评价ID
     */
    private Long reviewId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     * 可能经过脱敏处理
     */
    private String username;

    /**
     * 用户昵称
     * 可能经过脱敏处理
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户等级
     */
    private Integer userLevel;

    /**
     * 用户等级名称
     */
    private String userLevelName;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品图片
     */
    private String productImage;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单商品ID
     */
    private Long orderItemId;

    /**
     * 评价等级
     * 1-差评，2-中评，3-好评
     */
    private Integer rating;

    /**
     * 评价等级描述
     */
    private String ratingDesc;

    /**
     * 评价星级
     * 1-5星
     */
    private Integer stars;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片列表
     */
    private List<String> images;

    /**
     * 评价类型
     * 1-文字评价，2-图片评价，3-视频评价
     */
    private Integer reviewType;

    /**
     * 评价类型描述
     */
    private String reviewTypeDesc;

    /**
     * 是否匿名评价
     */
    private Boolean isAnonymous;

    /**
     * 评价状态
     * 1-待审核，2-已通过，3-已拒绝
     */
    private Integer status;

    /**
     * 评价状态描述
     */
    private String statusDesc;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 商家回复
     */
    private String merchantReply;

    /**
     * 商家回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime merchantReplyTime;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 审核备注
     */
    private String auditRemark;

    /**
     * 规格属性
     * 解析后的规格属性Map，如：{"颜色": "红色", "尺寸": "L"}
     */
    private Map<String, String> attributes;

    /**
     * 规格属性描述
     * 格式化后的规格描述，如：红色/L
     */
    private String attributesDesc;

    /**
     * 评价时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 购买时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime purchaseTime;

    /**
     * 是否已点赞
     * 当前用户是否已对该评价点赞
     */
    private Boolean isLiked;

    /**
     * 是否有用
     * 该评价是否对其他用户有用
     */
    private Boolean isHelpful;

    /**
     * 有用数
     * 认为该评价有用的用户数量
     */
    private Integer helpfulCount;

    /**
     * 评价标签
     * 如：物流快、质量好、性价比高等
     */
    private List<String> tags;

    /**
     * 购买次数
     * 该用户购买该商品的次数
     */
    private Integer purchaseCount;

    /**
     * 是否认证用户
     * 用户是否已实名认证
     */
    private Boolean isVerifiedUser;

    /**
     * 评价来源
     * 1-PC端，2-移动端，3-小程序，4-APP
     */
    private Integer source;

    /**
     * 评价来源描述
     */
    private String sourceDesc;

    /**
     * 评价详细信息
     * 包含物流、服务、商品质量等细分评分
     */
    private ReviewDetailVO detail;

    /**
     * 评价详细信息内部类
     */
    @Data
    public static class ReviewDetailVO {
        
        /**
         * 商品质量评分
         * 1-5分
         */
        private Integer qualityRating;
        
        /**
         * 物流服务评分
         * 1-5分
         */
        private Integer logisticsRating;
        
        /**
         * 客服服务评分
         * 1-5分
         */
        private Integer serviceRating;
        
        /**
         * 性价比评分
         * 1-5分
         */
        private Integer valueRating;
        
        /**
         * 描述相符评分
         * 1-5分
         */
        private Integer descriptionRating;
    }
}