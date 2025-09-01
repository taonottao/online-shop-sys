package com.ecommerce.order.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单更新DTO
 * 用于接收订单更新请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@Schema(description = "订单更新DTO")
public class OrderUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", required = true)
    private Long orderId;

    /**
     * 收货人姓名
     */
    @Schema(description = "收货人姓名")
    private String receiverName;

    /**
     * 收货人电话
     */
    @Schema(description = "收货人电话")
    private String receiverPhone;

    /**
     * 收货地址
     */
    @Schema(description = "收货地址")
    private String receiverAddress;

    /**
     * 省份
     */
    @Schema(description = "省份")
    private String receiverProvince;

    /**
     * 城市
     */
    @Schema(description = "城市")
    private String receiverCity;

    /**
     * 区县
     */
    @Schema(description = "区县")
    private String receiverDistrict;

    /**
     * 邮政编码
     */
    @Schema(description = "邮政编码")
    private String receiverPostCode;

    /**
     * 订单备注
     */
    @Schema(description = "订单备注")
    private String remark;

    /**
     * 运费
     */
    @Schema(description = "运费")
    private BigDecimal freightAmount;

    /**
     * 优惠金额
     */
    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    /**
     * 订单状态
     * 0-待付款，1-待发货，2-待收货，3-待评价，4-已完成，5-已取消
     */
    @Schema(description = "订单状态")
    private Integer status;

    // 手动添加getter方法以解决编译问题
    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public String getRemark() {
        return remark;
    }
}