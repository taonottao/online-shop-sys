package com.ecommerce.review.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 评价状态枚举
 * 定义评价的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum ReviewStatus {

    /**
     * 待评价
     */
    PENDING(1, "待评价"),

    /**
     * 已评价
     */
    REVIEWED(2, "已评价"),

    /**
     * 待审核
     */
    PENDING_AUDIT(3, "待审核"),

    /**
     * 审核通过
     */
    APPROVED(4, "审核通过"),

    /**
     * 审核拒绝
     */
    REJECTED(5, "审核拒绝"),

    /**
     * 已删除
     */
    DELETED(6, "已删除"),

    /**
     * 已隐藏
     */
    HIDDEN(7, "已隐藏"),

    /**
     * 已举报
     */
    REPORTED(8, "已举报");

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
    public static ReviewStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ReviewStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为待评价状态
     * 
     * @return 是否为待评价状态
     */
    public boolean isPending() {
        return this == PENDING;
    }

    /**
     * 判断是否为已评价状态
     * 
     * @return 是否为已评价状态
     */
    public boolean isReviewed() {
        return this == REVIEWED;
    }

    /**
     * 判断是否为待审核状态
     * 
     * @return 是否为待审核状态
     */
    public boolean isPendingAudit() {
        return this == PENDING_AUDIT;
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
     * 判断是否为已隐藏状态
     * 
     * @return 是否为已隐藏状态
     */
    public boolean isHidden() {
        return this == HIDDEN;
    }

    /**
     * 判断是否为已举报状态
     * 
     * @return 是否为已举报状态
     */
    public boolean isReported() {
        return this == REPORTED;
    }

    /**
     * 判断是否可以显示
     * 只有审核通过的评价才能显示
     * 
     * @return 是否可以显示
     */
    public boolean canDisplay() {
        return this == APPROVED;
    }

    /**
     * 判断是否可以编辑
     * 待评价和已评价状态可以编辑
     * 
     * @return 是否可以编辑
     */
    public boolean canEdit() {
        return this == PENDING || this == REVIEWED;
    }

    /**
     * 判断是否可以删除
     * 除了已删除状态，其他状态都可以删除
     * 
     * @return 是否可以删除
     */
    public boolean canDelete() {
        return this != DELETED;
    }

    /**
     * 判断是否需要审核
     * 已评价状态需要审核
     * 
     * @return 是否需要审核
     */
    public boolean needsAudit() {
        return this == REVIEWED;
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        ReviewStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }

    /**
     * 获取所有可显示的状态
     * 
     * @return 可显示的状态数组
     */
    public static ReviewStatus[] getDisplayableStatuses() {
        return new ReviewStatus[]{APPROVED};
    }

    /**
     * 获取所有需要审核的状态
     * 
     * @return 需要审核的状态数组
     */
    public static ReviewStatus[] getAuditableStatuses() {
        return new ReviewStatus[]{REVIEWED, PENDING_AUDIT};
    }
}