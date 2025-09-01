package com.ecommerce.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.order.domain.dto.OrderCreateDTO;
import com.ecommerce.order.domain.dto.OrderUpdateDTO;
import com.ecommerce.order.domain.dto.OrderQueryDTO;
import com.ecommerce.order.domain.dto.OrderPaymentDTO;
import com.ecommerce.order.domain.dto.OrderShippingDTO;
import com.ecommerce.order.domain.vo.OrderVO;
import com.ecommerce.order.domain.vo.OrderDetailVO;
import com.ecommerce.order.domain.vo.OrderStatisticsVO;
import com.ecommerce.order.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务接口
 * 提供订单管理的核心业务功能
 */
public interface OrderService {
    
    /**
     * 创建订单
     *
     * @param orderCreateDTO 订单创建信息
     * @return 订单详情
     */
    OrderDetailVO createOrder(OrderCreateDTO orderCreateDTO);
    
    /**
     * 根据ID获取订单详情
     *
     * @param orderId 订单ID
     * @return 订单详情
     */
    OrderDetailVO getOrderById(Long orderId);
    
    /**
     * 根据订单号获取订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    OrderDetailVO getOrderByOrderNo(String orderNo);
    
    /**
     * 分页查询订单列表
     *
     * @param queryDTO 查询条件
     * @return 订单分页列表
     */
    IPage<OrderVO> getOrderPage(OrderQueryDTO queryDTO);
    
    /**
     * 根据用户ID分页查询订单列表
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @param status   订单状态（可选）
     * @return 订单分页列表
     */
    IPage<OrderVO> getOrderPageByUserId(Long userId, Integer pageNum, Integer pageSize, OrderStatus status);
    
    /**
     * 更新订单信息
     *
     * @param orderId        订单ID
     * @param orderUpdateDTO 更新信息
     * @return 是否成功
     */
    boolean updateOrder(Long orderId, OrderUpdateDTO orderUpdateDTO);
    
    /**
     * 取消订单
     *
     * @param orderId 订单ID
     * @param reason  取消原因
     * @return 是否成功
     */
    boolean cancelOrder(Long orderId, String reason);
    
    /**
     * 批量取消订单
     *
     * @param orderIds 订单ID列表
     * @param reason   取消原因
     * @return 是否成功
     */
    boolean batchCancelOrders(List<Long> orderIds, String reason);
    
    /**
     * 删除订单（逻辑删除）
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    boolean deleteOrder(Long orderId);
    
    /**
     * 批量删除订单
     *
     * @param orderIds 订单ID列表
     * @return 是否成功
     */
    boolean batchDeleteOrders(List<Long> orderIds);
    
    /**
     * 支付订单
     *
     * @param orderId         订单ID
     * @param orderPaymentDTO 支付信息
     * @return 是否成功
     */
    boolean payOrder(Long orderId, OrderPaymentDTO orderPaymentDTO);
    
    /**
     * 发货
     *
     * @param orderId          订单ID
     * @param orderShippingDTO 发货信息
     * @return 是否成功
     */
    boolean shipOrder(Long orderId, OrderShippingDTO orderShippingDTO);
    
    /**
     * 确认收货
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    boolean confirmOrder(Long orderId);
    
    /**
     * 完成订单
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    boolean completeOrder(Long orderId);
    
    /**
     * 更新订单状态
     *
     * @param orderId   订单ID
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @return 是否成功
     */
    boolean updateOrderStatus(Long orderId, OrderStatus oldStatus, OrderStatus newStatus);
    
    /**
     * 批量更新订单状态
     *
     * @param orderIds  订单ID列表
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @return 是否成功
     */
    boolean batchUpdateOrderStatus(List<Long> orderIds, OrderStatus oldStatus, OrderStatus newStatus);
    
    /**
     * 处理超时未支付订单
     *
     * @return 处理数量
     */
    int handleExpiredUnpaidOrders();
    
    /**
     * 处理超时未确认收货订单
     *
     * @return 处理数量
     */
    int handleExpiredUnconfirmedOrders();
    
    /**
     * 检查订单是否存在
     *
     * @param orderNo 订单号
     * @param userId  用户ID
     * @return 是否存在
     */
    boolean checkOrderExists(String orderNo, Long userId);
    
    /**
     * 检查订单是否可以取消
     *
     * @param orderId 订单ID
     * @return 是否可以取消
     */
    boolean canCancelOrder(Long orderId);
    
    /**
     * 检查订单是否可以支付
     *
     * @param orderId 订单ID
     * @return 是否可以支付
     */
    boolean canPayOrder(Long orderId);
    
    /**
     * 检查订单是否可以发货
     *
     * @param orderId 订单ID
     * @return 是否可以发货
     */
    boolean canShipOrder(Long orderId);
    
    /**
     * 检查订单是否可以确认收货
     *
     * @param orderId 订单ID
     * @return 是否可以确认收货
     */
    boolean canConfirmOrder(Long orderId);
    
    /**
     * 获取用户最近订单列表
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近订单列表
     */
    List<OrderVO> getRecentOrdersByUserId(Long userId, Integer limit);
    
    /**
     * 统计用户订单数量
     *
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单数量
     */
    Long countOrdersByUserId(Long userId, OrderStatus status);
    
    /**
     * 统计用户订单总金额
     *
     * @param userId    用户ID
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 订单总金额
     */
    BigDecimal sumOrderAmountByUserId(Long userId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取订单统计信息
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 订单统计信息
     */
    OrderStatisticsVO getOrderStatistics(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 生成订单号
     *
     * @return 订单号
     */
    String generateOrderNo();
    
    /**
     * 计算订单总金额
     *
     * @param orderCreateDTO 订单创建信息
     * @return 订单总金额
     */
    BigDecimal calculateOrderAmount(OrderCreateDTO orderCreateDTO);
    
    /**
     * 验证订单创建信息
     *
     * @param orderCreateDTO 订单创建信息
     * @return 验证结果
     */
    boolean validateOrderCreate(OrderCreateDTO orderCreateDTO);
    
    /**
     * 根据商品ID查询相关订单
     *
     * @param productId 商品ID
     * @return 相关订单列表
     */
    List<OrderVO> getOrdersByProductId(Long productId);
}