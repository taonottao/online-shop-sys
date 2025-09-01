package com.ecommerce.review.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 评价等级枚举
 * 定义评价的星级等级
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum ReviewRating {

    /**
     * 一星 - 非常不满意
     */
    ONE_STAR(1, "一星", "非常不满意", "😞"),

    /**
     * 二星 - 不满意
     */
    TWO_STAR(2, "二星", "不满意", "😐"),

    /**
     * 三星 - 一般
     */
    THREE_STAR(3, "三星", "一般", "😊"),

    /**
     * 四星 - 满意
     */
    FOUR_STAR(4, "四星", "满意", "😄"),

    /**
     * 五星 - 非常满意
     */
    FIVE_STAR(5, "五星", "非常满意", "🤩");

    /**
     * 星级数值
     */
    private final Integer rating;

    /**
     * 星级名称
     */
    private final String name;

    /**
     * 星级描述
     */
    private final String description;

    /**
     * 表情符号
     */
    private final String emoji;

    /**
     * 根据星级数值获取枚举
     * 
     * @param rating 星级数值
     * @return 对应的枚举，如果不存在则返回null
     */
    public static ReviewRating getByRating(Integer rating) {
        if (rating == null) {
            return null;
        }
        for (ReviewRating reviewRating : values()) {
            if (reviewRating.getRating().equals(rating)) {
                return reviewRating;
            }
        }
        return null;
    }

    /**
     * 判断是否为好评
     * 四星及以上为好评
     * 
     * @return 是否为好评
     */
    public boolean isPositive() {
        return this.rating >= 4;
    }

    /**
     * 判断是否为中评
     * 三星为中评
     * 
     * @return 是否为中评
     */
    public boolean isNeutral() {
        return this.rating == 3;
    }

    /**
     * 判断是否为差评
     * 二星及以下为差评
     * 
     * @return 是否为差评
     */
    public boolean isNegative() {
        return this.rating <= 2;
    }

    /**
     * 判断是否为一星评价
     * 
     * @return 是否为一星
     */
    public boolean isOneStar() {
        return this == ONE_STAR;
    }

    /**
     * 判断是否为二星评价
     * 
     * @return 是否为二星
     */
    public boolean isTwoStar() {
        return this == TWO_STAR;
    }

    /**
     * 判断是否为三星评价
     * 
     * @return 是否为三星
     */
    public boolean isThreeStar() {
        return this == THREE_STAR;
    }

    /**
     * 判断是否为四星评价
     * 
     * @return 是否为四星
     */
    public boolean isFourStar() {
        return this == FOUR_STAR;
    }

    /**
     * 判断是否为五星评价
     * 
     * @return 是否为五星
     */
    public boolean isFiveStar() {
        return this == FIVE_STAR;
    }

    /**
     * 获取星级的权重
     * 用于计算平均评分
     * 
     * @return 权重值
     */
    public double getWeight() {
        return this.rating.doubleValue();
    }

    /**
     * 获取评价类型
     * 
     * @return 评价类型（好评/中评/差评）
     */
    public String getReviewType() {
        if (isPositive()) {
            return "好评";
        } else if (isNeutral()) {
            return "中评";
        } else {
            return "差评";
        }
    }

    /**
     * 获取星级显示文本
     * 
     * @return 星级显示文本
     */
    public String getDisplayText() {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < this.rating; i++) {
            stars.append("★");
        }
        for (int i = this.rating; i < 5; i++) {
            stars.append("☆");
        }
        return stars.toString();
    }

    /**
     * 根据星级数值获取描述
     * 
     * @param rating 星级数值
     * @return 星级描述，如果不存在则返回"未知评级"
     */
    public static String getDescription(Integer rating) {
        ReviewRating reviewRating = getByRating(rating);
        return reviewRating != null ? reviewRating.getDescription() : "未知评级";
    }

    /**
     * 获取所有好评等级
     * 
     * @return 好评等级数组
     */
    public static ReviewRating[] getPositiveRatings() {
        return new ReviewRating[]{FOUR_STAR, FIVE_STAR};
    }

    /**
     * 获取所有中评等级
     * 
     * @return 中评等级数组
     */
    public static ReviewRating[] getNeutralRatings() {
        return new ReviewRating[]{THREE_STAR};
    }

    /**
     * 获取所有差评等级
     * 
     * @return 差评等级数组
     */
    public static ReviewRating[] getNegativeRatings() {
        return new ReviewRating[]{ONE_STAR, TWO_STAR};
    }

    /**
     * 验证星级数值是否有效
     * 
     * @param rating 星级数值
     * @return 是否有效
     */
    public static boolean isValidRating(Integer rating) {
        return rating != null && rating >= 1 && rating <= 5;
    }
}