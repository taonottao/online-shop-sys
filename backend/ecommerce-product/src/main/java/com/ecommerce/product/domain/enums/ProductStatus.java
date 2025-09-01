package com.ecommerce.product.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商品状态枚举
 * 定义商品的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum ProductStatus {

    /**
     * 草稿状态
     */
    DRAFT(1, "草稿"),

    /**
     * 待审核状态
     */
    PENDING_REVIEW(2, "待审核"),

    /**
     * 审核通过，待上架
     */
    APPROVED(3, "审核通过"),

    /**
     * 已上架，正常销售
     */
    ON_SALE(4, "在售"),

    /**
     * 已下架
     */
    OFF_SALE(5, "下架"),

    /**
     * 售罄
     */
    SOLD_OUT(6, "售罄"),

    /**
     * 审核拒绝
     */
    REJECTED(7, "审核拒绝"),

    /**
     * 已删除
     */
    DELETED(8, "已删除"),

    /**
     * 违规下架
     */
    VIOLATION_OFF_SALE(9, "违规下架");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static ProductStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为草稿状态
     * 
     * @return 是否为草稿状态
     */
    public boolean isDraft() {
        return this == DRAFT;
    }

    /**
     * 判断是否为待审核状态
     * 
     * @return 是否为待审核状态
     */
    public boolean isPendingReview() {
        return this == PENDING_REVIEW;
    }

    /**
     * 判断是否为审核通过状态
     * 
     * @return 是否为审核通过状态
     */
    public boolean isApproved() {
        return this == APPROVED;
    }

    /**
     * 判断是否为在售状态
     * 
     * @return 是否为在售状态
     */
    public boolean isOnSale() {
        return this == ON_SALE;
    }

    /**
     * 判断是否为下架状态
     * 
     * @return 是否为下架状态
     */
    public boolean isOffSale() {
        return this == OFF_SALE;
    }

    /**
     * 判断是否为售罄状态
     * 
     * @return 是否为售罄状态
     */
    public boolean isSoldOut() {
        return this == SOLD_OUT;
    }

    /**
     * 判断是否为审核拒绝状态
     * 
     * @return 是否为审核拒绝状态
     */
    public boolean isRejected() {
        return this == REJECTED;
    }

    /**
     * 判断是否为已删除状态
     * 
     * @return 是否为已删除状态
     */
    public boolean isDeleted() {
        return this == DELETED;
    }

    /**
     * 判断是否为违规下架状态
     * 
     * @return 是否为违规下架状态
     */
    public boolean isViolationOffSale() {
        return this == VIOLATION_OFF_SALE;
    }

    /**
     * 判断是否可以购买
     * 只有在售状态的商品可以购买
     * 
     * @return 是否可以购买
     */
    public boolean canPurchase() {
        return this == ON_SALE;
    }

    /**
     * 判断是否可以编辑
     * 草稿、审核拒绝、已下架状态的商品可以编辑
     * 
     * @return 是否可以编辑
     */
    public boolean canEdit() {
        return this == DRAFT || this == REJECTED || this == OFF_SALE;
    }

    /**
     * 判断是否可以上架
     * 审核通过、已下架状态的商品可以上架
     * 
     * @return 是否可以上架
     */
    public boolean canOnSale() {
        return this == APPROVED || this == OFF_SALE;
    }

    /**
     * 判断是否可以下架
     * 在售、售罄状态的商品可以下架
     * 
     * @return 是否可以下架
     */
    public boolean canOffSale() {
        return this == ON_SALE || this == SOLD_OUT;
    }

    /**
     * 判断是否可以删除
     * 草稿、审核拒绝、已下架状态的商品可以删除
     * 
     * @return 是否可以删除
     */
    public boolean canDelete() {
        return this == DRAFT || this == REJECTED || this == OFF_SALE;
    }

    /**
     * 判断是否可以提交审核
     * 草稿、审核拒绝状态的商品可以提交审核
     * 
     * @return 是否可以提交审核
     */
    public boolean canSubmitReview() {
        return this == DRAFT || this == REJECTED;
    }

    /**
     * 判断是否在审核流程中
     * 
     * @return 是否在审核流程中
     */
    public boolean isInReviewProcess() {
        return this == PENDING_REVIEW;
    }

    /**
     * 判断是否为正常销售状态（包括在售和售罄）
     * 
     * @return 是否为正常销售状态
     */
    public boolean isNormalSaleStatus() {
        return this == ON_SALE || this == SOLD_OUT;
    }

    /**
     * 判断是否为异常状态（包括违规下架和已删除）
     * 
     * @return 是否为异常状态
     */
    public boolean isAbnormalStatus() {
        return this == VIOLATION_OFF_SALE || this == DELETED;
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        ProductStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }
}