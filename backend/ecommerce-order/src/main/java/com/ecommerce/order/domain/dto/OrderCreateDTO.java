package com.ecommerce.order.domain.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单创建数据传输对象
 * 用于接收创建订单时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderCreateDTO {

    /**
     * 用户ID
     * 必填，下单用户的ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 订单类型
     * 必填，1-普通订单，2-秒杀订单，3-团购订单
     */
    @NotNull(message = "订单类型不能为空")
    @Min(value = 1, message = "订单类型不正确")
    @Max(value = 3, message = "订单类型不正确")
    private Integer orderType;

    /**
     * 收货人姓名
     * 必填，长度1-50位
     */
    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50位")
    private String receiverName;

    /**
     * 收货人手机号
     * 必填，必须是有效的手机号格式
     */
    @NotBlank(message = "收货人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货人手机号格式不正确")
    private String receiverPhone;

    /**
     * 收货地址
     * 必填，完整的收货地址
     */
    @NotBlank(message = "收货地址不能为空")
    @Size(max = 500, message = "收货地址长度不能超过500位")
    private String receiverAddress;

    /**
     * 支付方式
     * 必填，1-在线支付，2-货到付款
     */
    @NotNull(message = "支付方式不能为空")
    @Min(value = 1, message = "支付方式不正确")
    @Max(value = 2, message = "支付方式不正确")
    private Integer paymentMethod;

    /**
     * 用户备注
     * 可选，用户对订单的备注信息
     */
    @Size(max = 500, message = "用户备注长度不能超过500位")
    private String userRemark;

    /**
     * 优惠券ID
     * 可选，使用的优惠券ID
     */
    private Long couponId;

    /**
     * 使用积分
     * 可选，使用的积分数量
     */
    @Min(value = 0, message = "使用积分不能小于0")
    private Integer usePoints;

    /**
     * 订单商品列表
     * 必填，至少包含一个商品
     */
    @NotEmpty(message = "订单商品列表不能为空")
    @Valid
    private List<OrderItemCreateDTO> orderItems;

    /**
     * 订单商品创建DTO
     */
    @Data
    public static class OrderItemCreateDTO {

        /**
         * 商品ID
         * 必填，商品的ID
         */
        @NotNull(message = "商品ID不能为空")
        private Long productId;

        /**
         * SKU ID
         * 可选，如果商品有多个规格则必填
         */
        private Long skuId;

        /**
         * 购买数量
         * 必填，购买的商品数量
         */
        @NotNull(message = "购买数量不能为空")
        @Min(value = 1, message = "购买数量必须大于0")
        private Integer quantity;

        /**
         * 商品单价
         * 必填，商品的单价（用于价格校验）
         */
        @NotNull(message = "商品单价不能为空")
        @DecimalMin(value = "0.01", message = "商品单价必须大于0")
        @Digits(integer = 10, fraction = 2, message = "商品单价格式不正确")
        private BigDecimal unitPrice;

        /**
         * 商品重量（克）
         * 可选，单个商品的重量
         */
        @Min(value = 0, message = "商品重量不能小于0")
        private Integer weight;

        /**
         * 规格属性
         * 可选，商品的规格信息（JSON格式）
         */
        private String attributes;

        // 手动添加getter方法以解决编译问题
        public Long getProductId() {
            return productId;
        }

        public Long getSkuId() {
            return skuId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public Integer getWeight() {
            return weight;
        }

        public String getAttributes() {
            return attributes;
        }

        // 手动添加setter方法
        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public void setSkuId(Long skuId) {
            this.skuId = skuId;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public void setWeight(Integer weight) {
            this.weight = weight;
        }

        public void setAttributes(String attributes) {
            this.attributes = attributes;
        }
    }

    /**
     * 配送方式
     * 可选，1-普通配送，2-加急配送，3-定时配送
     */
    @Min(value = 1, message = "配送方式不正确")
    @Max(value = 3, message = "配送方式不正确")
    private Integer deliveryMethod = 1;

    /**
     * 期望配送时间
     * 可选，用户期望的配送时间
     */
    private String expectedDeliveryTime;

    /**
     * 发票类型
     * 可选，1-不开发票，2-个人发票，3-企业发票
     */
    @Min(value = 1, message = "发票类型不正确")
    @Max(value = 3, message = "发票类型不正确")
    private Integer invoiceType = 1;

    /**
     * 发票抬头
     * 可选，当发票类型不为1时必填
     */
    @Size(max = 100, message = "发票抬头长度不能超过100位")
    private String invoiceTitle;

    /**
     * 发票内容
     * 可选，发票的内容类型
     */
    @Size(max = 100, message = "发票内容长度不能超过100位")
    private String invoiceContent;

    // Getter and Setter methods
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public Integer getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(Integer paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getUserRemark() {
        return userRemark;
    }

    public void setUserRemark(String userRemark) {
        this.userRemark = userRemark;
    }

    public Long getCouponId() {
        return couponId;
    }

    public void setCouponId(Long couponId) {
        this.couponId = couponId;
    }

    public Integer getUsePoints() {
        return usePoints;
    }

    public void setUsePoints(Integer usePoints) {
        this.usePoints = usePoints;
    }

    public List<OrderItemCreateDTO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemCreateDTO> orderItems) {
        this.orderItems = orderItems;
    }

    public Integer getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(Integer deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }

    public String getExpectedDeliveryTime() {
        return expectedDeliveryTime;
    }

    public void setExpectedDeliveryTime(String expectedDeliveryTime) {
        this.expectedDeliveryTime = expectedDeliveryTime;
    }

    public Integer getInvoiceType() {
        return invoiceType;
    }

    public void setInvoiceType(Integer invoiceType) {
        this.invoiceType = invoiceType;
    }

    public String getInvoiceTitle() {
        return invoiceTitle;
    }

    public void setInvoiceTitle(String invoiceTitle) {
        this.invoiceTitle = invoiceTitle;
    }

    public String getInvoiceContent() {
        return invoiceContent;
    }

    public void setInvoiceContent(String invoiceContent) {
        this.invoiceContent = invoiceContent;
    }
}