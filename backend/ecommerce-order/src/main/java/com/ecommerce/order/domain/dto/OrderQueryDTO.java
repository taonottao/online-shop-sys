package com.ecommerce.order.domain.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单查询数据传输对象
 * 用于接收订单查询时的条件参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class OrderQueryDTO {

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
     * 订单号
     * 可选，精确查询订单号
     */
    @Size(max = 50, message = "订单号长度不能超过50位")
    private String orderNo;

    /**
     * 用户ID
     * 可选，查询指定用户的订单
     */
    private Long userId;

    /**
     * 用户名
     * 可选，模糊查询用户名
     */
    @Size(max = 50, message = "用户名长度不能超过50位")
    private String username;

    /**
     * 收货人姓名
     * 可选，模糊查询收货人姓名
     */
    @Size(max = 50, message = "收货人姓名长度不能超过50位")
    private String receiverName;

    /**
     * 收货人手机号
     * 可选，模糊查询收货人手机号
     */
    @Size(max = 20, message = "收货人手机号长度不能超过20位")
    private String receiverPhone;

    /**
     * 订单状态
     * 可选，1-待付款，2-待发货，3-待收货，4-待评价，5-已完成，6-已取消，7-退款中，8-已退款
     */
    private Integer orderStatus;

    /**
     * 订单状态列表
     * 可选，查询多个状态的订单
     */
    private List<Integer> orderStatusList;

    /**
     * 订单类型
     * 可选，1-普通订单，2-秒杀订单，3-团购订单
     */
    private Integer orderType;

    /**
     * 支付方式
     * 可选，1-在线支付，2-货到付款
     */
    private Integer paymentMethod;

    /**
     * 支付状态
     * 可选，0-未支付，1-已支付，2-支付失败，3-已退款
     */
    private Integer paymentStatus;

    /**
     * 最小订单金额
     * 可选，订单金额区间筛选
     */
    @Min(value = 0, message = "最小订单金额不能小于0")
    private BigDecimal minAmount;

    /**
     * 最大订单金额
     * 可选，订单金额区间筛选
     */
    @Min(value = 0, message = "最大订单金额不能小于0")
    private BigDecimal maxAmount;

    /**
     * 创建时间开始
     * 可选，按创建时间筛选，格式：yyyy-MM-dd HH:mm:ss
     */
    private String createTimeStart;

    /**
     * 创建时间结束
     * 可选，按创建时间筛选，格式：yyyy-MM-dd HH:mm:ss
     */
    private String createTimeEnd;

    /**
     * 支付时间开始
     * 可选，按支付时间筛选，格式：yyyy-MM-dd HH:mm:ss
     */
    private String payTimeStart;

    /**
     * 支付时间结束
     * 可选，按支付时间筛选，格式：yyyy-MM-dd HH:mm:ss
     */
    private String payTimeEnd;

    /**
     * 发货时间开始
     * 可选，按发货时间筛选，格式：yyyy-MM-dd HH:mm:ss
     */
    private String shipTimeStart;

    /**
     * 发货时间结束
     * 可选，按发货时间筛选，格式：yyyy-MM-dd HH:mm:ss
     */
    private String shipTimeEnd;

    /**
     * 商品名称
     * 可选，模糊查询订单中包含的商品名称
     */
    @Size(max = 200, message = "商品名称长度不能超过200位")
    private String productName;

    /**
     * 物流公司
     * 可选，查询指定物流公司的订单
     */
    @Size(max = 50, message = "物流公司长度不能超过50位")
    private String logisticsCompany;

    /**
     * 物流单号
     * 可选，查询指定物流单号的订单
     */
    @Size(max = 50, message = "物流单号长度不能超过50位")
    private String trackingNumber;

    /**
     * 排序字段
     * 可选，支持：createTime（创建时间）、payTime（支付时间）、
     * shipTime（发货时间）、totalAmount（订单金额）
     */
    @Size(max = 20, message = "排序字段长度不能超过20位")
    private String sortField = "createTime";

    /**
     * 排序方向
     * 可选，asc-升序，desc-降序，默认desc
     */
    @Size(max = 10, message = "排序方向长度不能超过10位")
    private String sortOrder = "desc";

    /**
     * 是否包含订单商品信息
     * 默认false，如果为true则返回订单的商品信息
     */
    private Boolean includeItems = false;

    /**
     * 是否包含用户信息
     * 默认false，如果为true则返回订单的用户信息
     */
    private Boolean includeUser = false;

    /**
     * 是否包含支付信息
     * 默认false，如果为true则返回订单的支付信息
     */
    private Boolean includePayment = false;

    // Getter and Setter methods
    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<Integer> getOrderStatusList() {
        return orderStatusList;
    }

    public void setOrderStatusList(List<Integer> orderStatusList) {
        this.orderStatusList = orderStatusList;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public Integer getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(Integer paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Integer getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(Integer paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    public String getCreateTimeStart() {
        return createTimeStart;
    }

    public void setCreateTimeStart(String createTimeStart) {
        this.createTimeStart = createTimeStart;
    }

    public String getCreateTimeEnd() {
        return createTimeEnd;
    }

    public void setCreateTimeEnd(String createTimeEnd) {
        this.createTimeEnd = createTimeEnd;
    }

    public String getPayTimeStart() {
        return payTimeStart;
    }

    public void setPayTimeStart(String payTimeStart) {
        this.payTimeStart = payTimeStart;
    }

    public String getPayTimeEnd() {
        return payTimeEnd;
    }

    public void setPayTimeEnd(String payTimeEnd) {
        this.payTimeEnd = payTimeEnd;
    }

    public String getShipTimeStart() {
        return shipTimeStart;
    }

    public void setShipTimeStart(String shipTimeStart) {
        this.shipTimeStart = shipTimeStart;
    }

    public String getShipTimeEnd() {
        return shipTimeEnd;
    }

    public void setShipTimeEnd(String shipTimeEnd) {
        this.shipTimeEnd = shipTimeEnd;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getLogisticsCompany() {
        return logisticsCompany;
    }

    public void setLogisticsCompany(String logisticsCompany) {
        this.logisticsCompany = logisticsCompany;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getIncludeItems() {
        return includeItems;
    }

    public void setIncludeItems(Boolean includeItems) {
        this.includeItems = includeItems;
    }

    public Boolean getIncludeUser() {
        return includeUser;
    }

    public void setIncludeUser(Boolean includeUser) {
        this.includeUser = includeUser;
    }

    public Boolean getIncludePayment() {
        return includePayment;
    }

    public void setIncludePayment(Boolean includePayment) {
        this.includePayment = includePayment;
    }
    
    /**
     * 获取开始时间
     */
    public String getStartTime() {
        return createTimeStart;
    }
    
    /**
     * 获取结束时间
     */
    public String getEndTime() {
        return createTimeEnd;
    }
    
    public String getStatus() {
        return orderStatus != null ? orderStatus.toString() : null;
    }

    public void setStatus(String status) {
        this.orderStatus = status != null ? Integer.valueOf(status) : null;
    }
}