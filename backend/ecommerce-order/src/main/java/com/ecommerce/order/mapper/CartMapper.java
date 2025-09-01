package com.ecommerce.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.order.domain.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车数据访问层接口
 * 提供购物车相关的数据库操作
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
    
    /**
     * 根据用户ID查询购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<Cart> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和商品ID查询购物车项
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 购物车项
     */
    Cart selectByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    /**
     * 根据用户ID和商品ID列表查询购物车项
     *
     * @param userId     用户ID
     * @param productIds 商品ID列表
     * @return 购物车列表
     */
    List<Cart> selectByUserIdAndProductIds(@Param("userId") Long userId, @Param("productIds") List<Long> productIds);
    
    /**
     * 更新购物车商品数量
     *
     * @param cartId   购物车ID
     * @param quantity 商品数量
     * @return 更新行数
     */
    int updateQuantity(@Param("cartId") Long cartId, @Param("quantity") Integer quantity);
    
    /**
     * 批量更新购物车商品数量
     *
     * @param cartItems 购物车项列表（包含ID和数量）
     * @return 更新行数
     */
    int batchUpdateQuantity(@Param("cartItems") List<Cart> cartItems);
    
    /**
     * 根据用户ID删除购物车项
     *
     * @param userId 用户ID
     * @return 删除行数
     */
    int deleteByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和商品ID删除购物车项
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 删除行数
     */
    int deleteByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    /**
     * 根据用户ID和商品ID列表批量删除购物车项
     *
     * @param userId     用户ID
     * @param productIds 商品ID列表
     * @return 删除行数
     */
    int batchDeleteByUserIdAndProductIds(@Param("userId") Long userId, @Param("productIds") List<Long> productIds);
    
    /**
     * 根据购物车ID列表批量删除
     *
     * @param cartIds 购物车ID列表
     * @return 删除行数
     */
    int batchDeleteByIds(@Param("cartIds") List<Long> cartIds);
    
    /**
     * 统计用户购物车商品数量
     *
     * @param userId 用户ID
     * @return 商品数量
     */
    Long countByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户购物车商品总数量
     *
     * @param userId 用户ID
     * @return 商品总数量
     */
    Long sumQuantityByUserId(@Param("userId") Long userId);
    
    /**
     * 检查购物车项是否存在
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否存在
     */
    boolean existsByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    /**
     * 清理过期的购物车项
     *
     * @param expireTime 过期时间
     * @return 清理行数
     */
    int deleteExpiredItems(@Param("expireTime") LocalDateTime expireTime);
    
    /**
     * 根据商品ID查询相关购物车项
     *
     * @param productId 商品ID
     * @return 购物车列表
     */
    List<Cart> selectByProductId(@Param("productId") Long productId);
    
    /**
     * 根据商品ID列表查询相关购物车项
     *
     * @param productIds 商品ID列表
     * @return 购物车列表
     */
    List<Cart> selectByProductIds(@Param("productIds") List<Long> productIds);
    
    /**
     * 获取用户最近添加的购物车项
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近购物车列表
     */
    List<Cart> selectRecentByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    /**
     * 根据时间范围统计购物车项数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 购物车项数量
     */
    Long countByTimeRange(@Param("startTime") LocalDateTime startTime, 
                         @Param("endTime") LocalDateTime endTime);
    
    /**
     * 获取热门购物车商品
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param limit     限制数量
     * @return 热门商品ID列表
     */
    List<Long> selectHotCartProductIds(@Param("startTime") LocalDateTime startTime, 
                                      @Param("endTime") LocalDateTime endTime, 
                                      @Param("limit") Integer limit);
}