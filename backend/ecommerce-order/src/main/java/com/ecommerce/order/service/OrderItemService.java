package com.ecommerce.order.service;

import com.ecommerce.order.domain.dto.OrderItemCreateDTO;
import com.ecommerce.order.domain.dto.OrderItemUpdateDTO;
import com.ecommerce.order.domain.vo.OrderItemStatisticsVO;
import com.ecommerce.order.domain.vo.OrderItemVO;
import com.ecommerce.product.domain.vo.ProductSalesVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单项服务接口
 * 定义订单项管理的核心业务功能
 */
public interface OrderItemService {
    
    /**
     * 创建订单项
     */
    boolean createOrderItem(OrderItemCreateDTO orderItemCreateDTO);
    
    /**
     * 批量创建订单项
     */
    boolean batchCreateOrderItems(List<OrderItemCreateDTO> orderItemCreateDTOs);
    
    /**
     * 更新订单项
     */
    boolean updateOrderItem(Long orderItemId, OrderItemUpdateDTO orderItemUpdateDTO);
    
    /**
     * 批量更新订单项
     */
    boolean batchUpdateOrderItems(List<OrderItemUpdateDTO> orderItemUpdateDTOs);
    
    /**
     * 删除订单项
     */
    boolean deleteOrderItem(Long orderItemId);
    
    /**
     * 批量删除订单项
     */
    boolean batchDeleteOrderItems(List<Long> orderItemIds);
    
    /**
     * 根据订单ID删除订单项
     */
    boolean deleteOrderItemsByOrderId(Long orderId);
    
    /**
     * 根据ID获取订单项详情
     */
    OrderItemVO getOrderItemById(Long orderItemId);
    
    /**
     * 根据订单ID获取订单项列表
     */
    List<OrderItemVO> getOrderItemsByOrderId(Long orderId);
    
    /**
     * 根据商品ID获取订单项列表
     */
    List<OrderItemVO> getOrderItemsByProductId(Long productId);
    
    /**
     * 根据用户ID获取订单项列表
     */
    List<OrderItemVO> getOrderItemsByUserId(Long userId);
    
    /**
     * 统计订单项数量
     */
    Long countOrderItems(Long orderId, Long productId, Long userId);
    
    /**
     * 统计商品销量
     */
    Long countProductSales(Long productId);
    
    /**
     * 统计商品销售金额
     */
    BigDecimal sumProductSalesAmount(Long productId);
    
    /**
     * 获取热销商品列表
     */
    List<ProductSalesVO> getHotSellingProducts(Integer limit);
    
    /**
     * 获取用户购买过的商品列表
     */
    List<OrderItemVO> getUserPurchasedProducts(Long userId);
    
    /**
     * 检查用户是否购买过指定商品
     */
    boolean checkUserPurchasedProduct(Long userId, Long productId);
    
    /**
     * 获取商品的购买用户数量
     */
    Long countProductBuyers(Long productId);
    
    /**
     * 根据时间范围统计订单项数量
     */
    Long countOrderItemsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据时间范围统计订单项总金额
     */
    BigDecimal sumOrderItemAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取用户最近购买的商品
     */
    List<OrderItemVO> getUserRecentPurchases(Long userId, Integer limit);
    
    /**
     * 获取订单项统计信息
     */
    OrderItemStatisticsVO getOrderItemStatistics();
    
    /**
     * 检查订单项是否存在
     */
    boolean checkOrderItemExists(Long orderItemId);
    
    /**
     * 根据订单ID检查订单项是否存在
     */
    boolean checkOrderItemExistsByOrderId(Long orderId);
    
    /**
     * 计算订单项总金额
     */
    BigDecimal calculateOrderItemTotalAmount(Long orderId);
    
    /**
     * 验证订单项信息
     */
    boolean validateOrderItemInfo(OrderItemCreateDTO orderItemCreateDTO);
    
    /**
     * 更新商品销量
     */
    boolean updateProductSales(Long productId, Integer quantity);
    
    /**
     * 批量更新商品销量
     */
    boolean batchUpdateProductSales(List<Long> productIds, List<Integer> quantities);
}