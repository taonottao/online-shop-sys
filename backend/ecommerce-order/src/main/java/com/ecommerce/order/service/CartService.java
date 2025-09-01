package com.ecommerce.order.service;

import com.ecommerce.order.domain.dto.CartAddDTO;
import com.ecommerce.order.domain.dto.CartUpdateDTO;
import com.ecommerce.order.domain.vo.CartVO;
import com.ecommerce.order.domain.vo.CartStatisticsVO;

import java.util.List;

/**
 * 购物车服务接口
 * 提供购物车管理的核心业务功能
 */
public interface CartService {
    
    /**
     * 添加商品到购物车
     *
     * @param cartAddDTO 购物车添加信息
     * @return 是否成功
     */
    boolean addToCart(CartAddDTO cartAddDTO);
    
    /**
     * 批量添加商品到购物车
     *
     * @param cartAddDTOs 购物车添加信息列表
     * @return 是否成功
     */
    boolean batchAddToCart(List<CartAddDTO> cartAddDTOs);
    
    /**
     * 更新购物车商品数量
     *
     * @param cartId        购物车ID
     * @param cartUpdateDTO 更新信息
     * @return 是否成功
     */
    boolean updateCart(Long cartId, CartUpdateDTO cartUpdateDTO);
    
    /**
     * 批量更新购物车商品数量
     *
     * @param cartUpdateDTOs 更新信息列表
     * @return 是否成功
     */
    boolean batchUpdateCart(List<CartUpdateDTO> cartUpdateDTOs);
    
    /**
     * 从购物车删除商品
     *
     * @param cartId 购物车ID
     * @return 是否成功
     */
    boolean removeFromCart(Long cartId);
    
    /**
     * 根据用户ID和商品ID从购物车删除商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否成功
     */
    boolean removeFromCartByUserIdAndProductId(Long userId, Long productId);
    
    /**
     * 批量从购物车删除商品
     *
     * @param cartIds 购物车ID列表
     * @return 是否成功
     */
    boolean batchRemoveFromCart(List<Long> cartIds);
    
    /**
     * 根据用户ID和商品ID列表批量删除
     *
     * @param userId     用户ID
     * @param productIds 商品ID列表
     * @return 是否成功
     */
    boolean batchRemoveFromCartByUserIdAndProductIds(Long userId, List<Long> productIds);
    
    /**
     * 清空用户购物车
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean clearCart(Long userId);
    
    /**
     * 根据用户ID获取购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartVO> getCartByUserId(Long userId);
    
    /**
     * 根据用户ID和商品ID列表获取购物车项
     *
     * @param userId     用户ID
     * @param productIds 商品ID列表
     * @return 购物车列表
     */
    List<CartVO> getCartByUserIdAndProductIds(Long userId, List<Long> productIds);
    
    /**
     * 统计用户购物车商品数量
     *
     * @param userId 用户ID
     * @return 商品数量
     */
    Long countCartByUserId(Long userId);
    
    /**
     * 统计用户购物车商品总数量
     *
     * @param userId 用户ID
     * @return 商品总数量
     */
    Long sumCartQuantityByUserId(Long userId);
    
    /**
     * 检查购物车项是否存在
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否存在
     */
    boolean checkCartExists(Long userId, Long productId);
    
    /**
     * 验证购物车商品库存
     *
     * @param userId 用户ID
     * @return 验证结果
     */
    boolean validateCartStock(Long userId);
    
    /**
     * 验证指定购物车项的库存
     *
     * @param cartIds 购物车ID列表
     * @return 验证结果
     */
    boolean validateCartStockByIds(List<Long> cartIds);
    
    /**
     * 获取用户最近添加的购物车项
     *
     * @param userId 用户ID
     * @param limit  限制数量
     * @return 最近购物车列表
     */
    List<CartVO> getRecentCartByUserId(Long userId, Integer limit);
    
    /**
     * 清理过期的购物车项
     *
     * @param days 过期天数
     * @return 清理数量
     */
    int clearExpiredCartItems(Integer days);
    
    /**
     * 获取购物车统计信息
     *
     * @return 购物车统计信息
     */
    CartStatisticsVO getCartStatistics();
    
    /**
     * 获取热门购物车商品
     *
     * @param limit 限制数量
     * @return 热门商品ID列表
     */
    List<Long> getHotCartProductIds(Integer limit);
    
    /**
     * 同步购物车商品信息
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean syncCartProductInfo(Long userId);
    
    /**
     * 合并购物车（用户登录后合并临时购物车）
     *
     * @param userId           用户ID
     * @param tempCartItems    临时购物车项
     * @return 是否成功
     */
    boolean mergeCart(Long userId, List<CartAddDTO> tempCartItems);
    
    /**
     * 购物车商品数量增加
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param quantity  增加数量
     * @return 是否成功
     */
    boolean increaseCartQuantity(Long userId, Long productId, Integer quantity);
    
    /**
     * 购物车商品数量减少
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param quantity  减少数量
     * @return 是否成功
     */
    boolean decreaseCartQuantity(Long userId, Long productId, Integer quantity);
    
    /**
     * 设置购物车商品数量
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param quantity  商品数量
     * @return 是否成功
     */
    boolean setCartQuantity(Long userId, Long productId, Integer quantity);
}