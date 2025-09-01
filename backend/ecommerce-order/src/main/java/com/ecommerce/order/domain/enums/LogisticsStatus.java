package com.ecommerce.order.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物流状态枚举
 * 定义物流配送的各种状态
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum LogisticsStatus {

    /**
     * 待发货
     */
    PENDING_SHIPMENT(1, "待发货"),

    /**
     * 已发货
     */
    SHIPPED(2, "已发货"),

    /**
     * 运输中
     */
    IN_TRANSIT(3, "运输中"),

    /**
     * 派送中
     */
    OUT_FOR_DELIVERY(4, "派送中"),

    /**
     * 已送达
     */
    DELIVERED(5, "已送达"),

    /**
     * 签收
     */
    SIGNED(6, "签收"),

    /**
     * 拒收
     */
    REJECTED(7, "拒收"),

    /**
     * 退回中
     */
    RETURNING(8, "退回中"),

    /**
     * 已退回
     */
    RETURNED(9, "已退回"),

    /**
     * 丢失
     */
    LOST(10, "丢失"),

    /**
     * 损坏
     */
    DAMAGED(11, "损坏"),

    /**
     * 异常
     */
    EXCEPTION(12, "异常"),

    /**
     * 取消发货
     */
    CANCELLED(13, "取消发货");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String description;



    /**
     * 获取状态码
     * 
     * @return 状态码
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 获取状态描述
     * 
     * @return 状态描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static LogisticsStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (LogisticsStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为待发货状态
     * 
     * @return 是否为待发货状态
     */
    public boolean isPendingShipment() {
        return this == PENDING_SHIPMENT;
    }

    /**
     * 判断是否为已发货状态
     * 
     * @return 是否为已发货状态
     */
    public boolean isShipped() {
        return this == SHIPPED;
    }

    /**
     * 判断是否为运输中状态
     * 
     * @return 是否为运输中状态
     */
    public boolean isInTransit() {
        return this == IN_TRANSIT;
    }

    /**
     * 判断是否为派送中状态
     * 
     * @return 是否为派送中状态
     */
    public boolean isOutForDelivery() {
        return this == OUT_FOR_DELIVERY;
    }

    /**
     * 判断是否为已送达状态
     * 
     * @return 是否为已送达状态
     */
    public boolean isDelivered() {
        return this == DELIVERED;
    }

    /**
     * 判断是否为签收状态
     * 
     * @return 是否为签收状态
     */
    public boolean isSigned() {
        return this == SIGNED;
    }

    /**
     * 判断是否为拒收状态
     * 
     * @return 是否为拒收状态
     */
    public boolean isRejected() {
        return this == REJECTED;
    }

    /**
     * 判断是否为退回中状态
     * 
     * @return 是否为退回中状态
     */
    public boolean isReturning() {
        return this == RETURNING;
    }

    /**
     * 判断是否为已退回状态
     * 
     * @return 是否为已退回状态
     */
    public boolean isReturned() {
        return this == RETURNED;
    }

    /**
     * 判断是否为异常状态
     * 
     * @return 是否为异常状态
     */
    public boolean isException() {
        return this == EXCEPTION || this == LOST || this == DAMAGED;
    }

    /**
     * 判断是否为取消状态
     * 
     * @return 是否为取消状态
     */
    public boolean isCancelled() {
        return this == CANCELLED;
    }

    /**
     * 判断是否为正在配送状态
     * 包括已发货、运输中、派送中
     * 
     * @return 是否为正在配送状态
     */
    public boolean isInDelivery() {
        return this == SHIPPED || this == IN_TRANSIT || this == OUT_FOR_DELIVERY;
    }

    /**
     * 判断是否为完成状态
     * 包括已送达、签收
     * 
     * @return 是否为完成状态
     */
    public boolean isCompleted() {
        return this == DELIVERED || this == SIGNED;
    }

    /**
     * 判断是否为最终状态
     * 包括签收、拒收、已退回、丢失、损坏、取消发货
     * 
     * @return 是否为最终状态
     */
    public boolean isFinalStatus() {
        return this == SIGNED || this == REJECTED || this == RETURNED || 
               this == LOST || this == DAMAGED || this == CANCELLED;
    }

    /**
     * 判断是否可以取消
     * 只有待发货状态可以取消
     * 
     * @return 是否可以取消
     */
    public boolean canCancel() {
        return this == PENDING_SHIPMENT;
    }

    /**
     * 判断是否可以发货
     * 只有待发货状态可以发货
     * 
     * @return 是否可以发货
     */
    public boolean canShip() {
        return this == PENDING_SHIPMENT;
    }

    /**
     * 判断是否可以签收
     * 只有已送达状态可以签收
     * 
     * @return 是否可以签收
     */
    public boolean canSign() {
        return this == DELIVERED;
    }

    /**
     * 判断是否可以拒收
     * 已送达和派送中状态可以拒收
     * 
     * @return 是否可以拒收
     */
    public boolean canReject() {
        return this == DELIVERED || this == OUT_FOR_DELIVERY;
    }

    /**
     * 判断是否需要处理异常
     * 
     * @return 是否需要处理异常
     */
    public boolean needHandleException() {
        return this == EXCEPTION || this == LOST || this == DAMAGED;
    }

    /**
     * 获取下一个可能的状态
     * 
     * @return 下一个可能的状态数组
     */
    public LogisticsStatus[] getNextPossibleStatuses() {
        switch (this) {
            case PENDING_SHIPMENT:
                return new LogisticsStatus[]{SHIPPED, CANCELLED};
            case SHIPPED:
                return new LogisticsStatus[]{IN_TRANSIT, EXCEPTION};
            case IN_TRANSIT:
                return new LogisticsStatus[]{OUT_FOR_DELIVERY, RETURNING, EXCEPTION, LOST, DAMAGED};
            case OUT_FOR_DELIVERY:
                return new LogisticsStatus[]{DELIVERED, REJECTED, EXCEPTION};
            case DELIVERED:
                return new LogisticsStatus[]{SIGNED, REJECTED};
            case REJECTED:
                return new LogisticsStatus[]{RETURNING};
            case RETURNING:
                return new LogisticsStatus[]{RETURNED, EXCEPTION};
            case SIGNED:
            case RETURNED:
            case LOST:
            case DAMAGED:
            case CANCELLED:
            case EXCEPTION:
            default:
                return new LogisticsStatus[]{};
        }
    }

    /**
     * 获取状态颜色
     * 用于前端显示
     * 
     * @return 状态颜色
     */
    public String getStatusColor() {
        switch (this) {
            case PENDING_SHIPMENT:
                return "#faad14"; // 黄色
            case SHIPPED:
            case IN_TRANSIT:
            case OUT_FOR_DELIVERY:
                return "#1890ff"; // 蓝色
            case DELIVERED:
            case SIGNED:
                return "#52c41a"; // 绿色
            case REJECTED:
            case RETURNING:
            case RETURNED:
                return "#fa8c16"; // 橙色
            case LOST:
            case DAMAGED:
            case EXCEPTION:
                return "#f5222d"; // 红色
            case CANCELLED:
                return "#8c8c8c"; // 灰色
            default:
                return "#d9d9d9"; // 默认灰色
        }
    }

    /**
     * 获取状态进度
     * 用于前端进度条显示
     * 
     * @return 状态进度（0-100）
     */
    public Integer getProgress() {
        switch (this) {
            case PENDING_SHIPMENT:
                return 0;
            case SHIPPED:
                return 20;
            case IN_TRANSIT:
                return 40;
            case OUT_FOR_DELIVERY:
                return 60;
            case DELIVERED:
                return 80;
            case SIGNED:
                return 100;
            case REJECTED:
            case RETURNING:
            case RETURNED:
                return 50;
            case LOST:
            case DAMAGED:
            case EXCEPTION:
            case CANCELLED:
                return 0;
            default:
                return 0;
        }
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        LogisticsStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }

    /**
     * 获取所有正常状态
     * 
     * @return 正常状态数组
     */
    public static LogisticsStatus[] getNormalStatuses() {
        return new LogisticsStatus[]{PENDING_SHIPMENT, SHIPPED, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, SIGNED};
    }

    /**
     * 获取所有异常状态
     * 
     * @return 异常状态数组
     */
    public static LogisticsStatus[] getExceptionStatuses() {
        return new LogisticsStatus[]{REJECTED, RETURNING, RETURNED, LOST, DAMAGED, EXCEPTION, CANCELLED};
    }

    /**
     * 获取所有最终状态
     * 
     * @return 最终状态数组
     */
    public static LogisticsStatus[] getFinalStatuses() {
        return new LogisticsStatus[]{SIGNED, REJECTED, RETURNED, LOST, DAMAGED, CANCELLED};
    }
}