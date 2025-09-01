package com.ecommerce.order.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.io.Serializable;

/**
 * 订单发货DTO
 * 用于接收订单发货的请求参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderShippingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 物流公司ID
     */
    @NotNull(message = "物流公司ID不能为空")
    private Long logisticsCompanyId;

    /**
     * 物流公司名称
     */
    @NotBlank(message = "物流公司名称不能为空")
    @Size(max = 100, message = "物流公司名称长度不能超过100个字符")
    private String logisticsCompanyName;

    /**
     * 物流单号
     */
    @NotBlank(message = "物流单号不能为空")
    @Size(max = 50, message = "物流单号长度不能超过50个字符")
    private String trackingNumber;

    /**
     * 发货备注
     */
    @Size(max = 500, message = "发货备注长度不能超过500个字符")
    private String shippingRemark;

    /**
     * 发货人
     */
    @Size(max = 50, message = "发货人长度不能超过50个字符")
    private String shipper;

    /**
     * 发货联系电话
     */
    @Size(max = 20, message = "发货联系电话长度不能超过20个字符")
    private String shipperPhone;

    /**
     * 发货地址
     */
    @Size(max = 500, message = "发货地址长度不能超过500个字符")
    private String shipperAddress;

    /**
     * 物流公司
     * 用于接收前端传递的物流公司名称
     */
    private String shippingCompany;

    // Getter and Setter methods
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getLogisticsCompanyId() {
        return logisticsCompanyId;
    }

    public void setLogisticsCompanyId(Long logisticsCompanyId) {
        this.logisticsCompanyId = logisticsCompanyId;
    }

    public String getLogisticsCompanyName() {
        return logisticsCompanyName;
    }

    public void setLogisticsCompanyName(String logisticsCompanyName) {
        this.logisticsCompanyName = logisticsCompanyName;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getShippingRemark() {
        return shippingRemark;
    }

    public void setShippingRemark(String shippingRemark) {
        this.shippingRemark = shippingRemark;
    }

    public String getShipper() {
        return shipper;
    }

    public void setShipper(String shipper) {
        this.shipper = shipper;
    }

    public String getShipperPhone() {
        return shipperPhone;
    }

    public void setShipperPhone(String shipperPhone) {
        this.shipperPhone = shipperPhone;
    }

    public String getShipperAddress() {
        return shipperAddress;
    }

    public void setShipperAddress(String shipperAddress) {
        this.shipperAddress = shipperAddress;
    }

    public String getShippingCompany() {
        return shippingCompany;
    }

    public void setShippingCompany(String shippingCompany) {
        this.shippingCompany = shippingCompany;
    }
}