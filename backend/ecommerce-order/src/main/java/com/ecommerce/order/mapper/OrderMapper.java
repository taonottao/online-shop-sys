package com.ecommerce.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.order.domain.entity.Order;
import com.ecommerce.order.domain.enums.OrderStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单数据访问层接口
 * 提供订单相关的数据库操作
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 根据用户ID分页查询订单列表
     *
     * @param page   分页参数
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单分页列表
     */
    IPage<Order> selectOrderPageByUserId(@Param("page") Page<Order> page, 
                                        @Param("userId") Long userId, 
                                        @Param("status") OrderStatus status);
    
    /**
     * 根据订单号查询订单
     *
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order selectByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 更新订单状态
     *
     * @param orderId   订单ID
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @return 更新行数
     */
    int updateOrderStatus(@Param("orderId") Long orderId, 
                          @Param("oldStatus") OrderStatus oldStatus, 
                          @Param("newStatus") OrderStatus newStatus);
    
    /**
     * 批量更新订单状态
     *
     * @param orderIds  订单ID列表
     * @param oldStatus 原状态
     * @param newStatus 新状态
     * @return 更新行数
     */
    int batchUpdateOrderStatus(@Param("orderIds") List<Long> orderIds, 
                              @Param("oldStatus") OrderStatus oldStatus, 
                              @Param("newStatus") OrderStatus newStatus);
    
    /**
     * 更新订单支付信息
     *
     * @param orderId       订单ID
     * @param paymentMethod 支付方式
     * @param paymentTime   支付时间
     * @param transactionId 交易流水号
     * @return 更新行数
     */
    int updateOrderPayment(@Param("orderId") Long orderId, 
                          @Param("paymentMethod") String paymentMethod, 
                          @Param("paymentTime") LocalDateTime paymentTime, 
                          @Param("transactionId") String transactionId);
    
    /**
     * 更新订单物流信息
     *
     * @param orderId        订单ID
     * @param shippingMethod 物流方式
     * @param trackingNumber 物流单号
     * @param shippingTime   发货时间
     * @return 更新行数
     */
    int updateOrderShipping(@Param("orderId") Long orderId, 
                           @Param("shippingMethod") String shippingMethod, 
                           @Param("trackingNumber") String trackingNumber, 
                           @Param("shippingTime") LocalDateTime shippingTime);
    
    /**
     * 根据状态查询订单列表
     *
     * @param status 订单状态
     * @return 订单列表
     */
    List<Order> selectOrdersByStatus(@Param("status") OrderStatus status);
    
    /**
     * 查询超时未支付的订单
     *
     * @param expireTime 过期时间
     * @return 超时订单列表
     */
    List<Order> selectExpiredUnpaidOrders(@Param("expireTime") LocalDateTime expireTime);
    
    /**
     * 查询超时未确认收货的订单
     *
     * @param expireTime 过期时间
     * @return 超时订单列表
     */
    List<Order> selectExpiredUnconfirmedOrders(@Param("expireTime") LocalDateTime expireTime);
    
    /**
     * 统计用户订单数量
     *
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单数量
     */
    Long countOrdersByUserId(@Param("userId") Long userId, @Param("status") OrderStatus status);
    
    /**
     * 统计用户订单总金额
     *
     * @param userId    用户ID
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 订单总金额
     */
    BigDecimal sumOrderAmountByUserId(@Param("userId") Long userId, 
                                     @Param("startTime") LocalDateTime startTime, 
                                     @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据时间范围统计订单数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param status    订单状态（可选）
     * @return 订单数量
     */
    Long countOrdersByTimeRange(@Param("startTime") LocalDateTime startTime, 
                               @Param("endTime") LocalDateTime endTime, 
                               @Param("status") OrderStatus status);
    
    /**
     * 根据时间范围统计订单总金额
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param status    订单状态（可选）
     * @return 订单总金额
     */
    BigDecimal sumOrderAmountByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                        @Param("endTime") LocalDateTime endTime, 
                                        @Param("status") OrderStatus status);
    
    /**
     * 检查订单是否存在
     *
     * @param orderNo 订单号
     * @param userId  用户ID
     * @return 是否存在
     */
    boolean existsByOrderNoAndUserId(@Param("orderNo") String orderNo, @Param("userId") Long userId);
    
    /**
     * 获取用户最近的订单
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近订单列表
     */
    List<Order> selectRecentOrdersByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 根据商品ID查询相关订单
     *
     * @param productId 商品ID
     * @return 相关订单列表
     */
    List<Order> selectOrdersByProductId(@Param("productId") Long productId);
}