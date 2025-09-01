package com.ecommerce.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.product.domain.vo.ProductSalesVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单项数据访问层接口
 * 提供订单项相关的数据库操作
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
    
    /**
     * 根据订单ID查询订单项列表
     *
     * @param orderId 订单ID
     * @return 订单项列表
     */
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据订单ID列表批量查询订单项
     *
     * @param orderIds 订单ID列表
     * @return 订单项列表
     */
    List<OrderItem> selectByOrderIds(@Param("orderIds") List<Long> orderIds);
    
    /**
     * 根据商品ID查询订单项列表
     *
     * @param productId 商品ID
     * @return 订单项列表
     */
    List<OrderItem> selectByProductId(@Param("productId") Long productId);
    
    /**
     * 根据商品ID列表查询订单项
     *
     * @param productIds 商品ID列表
     * @return 订单项列表
     */
    List<OrderItem> selectByProductIds(@Param("productIds") List<Long> productIds);
    
    /**
     * 根据用户ID查询订单项列表
     *
     * @param userId 用户ID
     * @return 订单项列表
     */
    List<OrderItem> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 批量插入订单项
     *
     * @param orderItems 订单项列表
     * @return 插入行数
     */
    int batchInsert(@Param("orderItems") List<OrderItem> orderItems);
    
    /**
     * 根据订单ID删除订单项
     *
     * @param orderId 订单ID
     * @return 删除行数
     */
    int deleteByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据订单ID列表批量删除订单项
     *
     * @param orderIds 订单ID列表
     * @return 删除行数
     */
    int batchDeleteByOrderIds(@Param("orderIds") List<Long> orderIds);
    
    /**
     * 统计订单项数量
     *
     * @param orderId 订单ID
     * @return 订单项数量
     */
    Long countByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 统计商品销量
     *
     * @param productId 商品ID
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 销量
     */
    Long sumQuantityByProductId(@Param("productId") Long productId, 
                               @Param("startTime") LocalDateTime startTime, 
                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计商品销售金额
     *
     * @param productId 商品ID
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 销售金额
     */
    BigDecimal sumAmountByProductId(@Param("productId") Long productId, 
                                   @Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取热销商品列表
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param limit     限制数量
     * @return 热销商品ID列表
     */
    List<Long> selectHotProductIds(@Param("startTime") LocalDateTime startTime, 
                                  @Param("endTime") LocalDateTime endTime, 
                                  @Param("limit") Integer limit);
    
    /**
     * 获取用户购买过的商品列表
     *
     * @param userId 用户ID
     * @return 商品ID列表
     */
    List<Long> selectPurchasedProductIdsByUserId(@Param("userId") Long userId);
    
    /**
     * 检查用户是否购买过指定商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否购买过
     */
    boolean existsByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    /**
     * 获取商品的购买用户数量
     *
     * @param productId 商品ID
     * @return 购买用户数量
     */
    Long countDistinctUsersByProductId(@Param("productId") Long productId);
    
    /**
     * 根据时间范围统计订单项数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 订单项数量
     */
    Long countByTimeRange(@Param("startTime") LocalDateTime startTime, 
                         @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据时间范围统计订单项总金额
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 订单项总金额
     */
    BigDecimal sumAmountByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取用户最近购买的商品
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近购买的商品ID列表
     */
    List<Long> selectRecentPurchasedProductIds(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 获取热销商品列表（带商品信息）
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param limit     限制数量
     * @return 热销商品列表
     */
    List<ProductSalesVO> selectHotSellingProducts(@Param("startTime") LocalDateTime startTime, 
                                                  @Param("endTime") LocalDateTime endTime, 
                                                  @Param("limit") Integer limit);
    
    /**
     * 获取用户购买过的商品列表（带商品信息）
     *
     * @param userId 用户ID
     * @return 用户购买过的商品列表
     */
    List<OrderItem> selectUserPurchasedProducts(@Param("userId") Long userId);
    
    /**
     * 统计商品购买用户数量
     *
     * @param productId 商品ID
     * @return 购买用户数量
     */
    Long countProductBuyers(@Param("productId") Long productId);
    
    /**
     * 获取用户最近购买记录
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近购买记录列表
     */
    List<OrderItem> selectUserRecentPurchases(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 统计商品销量
     *
     * @param productId 商品ID
     * @return 销量
     */
    Long countProductSales(@Param("productId") Long productId);
    
    /**
     * 统计商品销售金额
     *
     * @param productId 商品ID
     * @return 销售金额
     */
    Long sumProductSalesAmount(@Param("productId") Long productId);
}