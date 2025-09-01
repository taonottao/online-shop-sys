package com.ecommerce.order.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.order.domain.dto.CartAddDTO;
import com.ecommerce.order.domain.dto.CartUpdateDTO;
import com.ecommerce.order.domain.entity.Cart;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.result.ResultCode;
import com.ecommerce.order.domain.vo.CartStatisticsVO;
import com.ecommerce.order.domain.vo.CartVO;
import com.ecommerce.order.mapper.CartMapper;
import com.ecommerce.order.service.CartService;
import com.ecommerce.order.feign.ProductFeignClient;
import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.function.Function;

/**
 * 购物车服务实现类
 * 实现购物车管理的所有业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    

    
    private final CartMapper cartMapper;
    private final ProductFeignClient productFeignClient;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addToCart(CartAddDTO cartAddDTO) {
        log.info("添加商品到购物车，用户ID: {}, 商品ID: {}", cartAddDTO.getUserId(), cartAddDTO.getProductId());
        
        // 检查是否已存在该商品
        Cart existingCart = cartMapper.selectByUserIdAndProductId(cartAddDTO.getUserId(), cartAddDTO.getProductId());
        
        if (existingCart != null) {
            // 如果已存在，更新数量
            existingCart.setQuantity(existingCart.getQuantity() + cartAddDTO.getQuantity());
            existingCart.setUpdatedTime(LocalDateTime.now());
            return cartMapper.updateById(existingCart) > 0;
        } else {
            // 如果不存在，新增
            Cart cart = new Cart();
            BeanUtils.copyProperties(cartAddDTO, cart);
            cart.setCreateTime(LocalDateTime.now());
            return cartMapper.insert(cart) > 0;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAddToCart(List<CartAddDTO> cartAddDTOs) {
        if (CollUtil.isEmpty(cartAddDTOs)) {
            return true;
        }
        
        for (CartAddDTO cartAddDTO : cartAddDTOs) {
            if (!addToCart(cartAddDTO)) {
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCart(Long cartId, CartUpdateDTO cartUpdateDTO) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND, "购物车项不存在");
        }
        
        if (cartUpdateDTO.getQuantity() != null && cartUpdateDTO.getQuantity() <= 0) {
            // 如果数量为0或负数，删除该项
            return cartMapper.deleteById(cartId) > 0;
        }
        
        BeanUtils.copyProperties(cartUpdateDTO, cart);
        cart.setUpdatedTime(LocalDateTime.now());
        
        return cartMapper.updateById(cart) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateCart(List<CartUpdateDTO> cartUpdateDTOs) {
        if (CollUtil.isEmpty(cartUpdateDTOs)) {
            return true;
        }
        
        List<Cart> cartItems = cartUpdateDTOs.stream()
                .map(dto -> {
                    Cart cart = new Cart();
                    cart.setId(dto.getCartId());
                    cart.setQuantity(dto.getQuantity());
                    cart.setUpdatedTime(LocalDateTime.now());
                    return cart;
                })
                .collect(Collectors.toList());
        
        return cartMapper.batchUpdateQuantity(cartItems) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFromCart(Long cartId) {
        return cartMapper.deleteById(cartId) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFromCartByUserIdAndProductId(Long userId, Long productId) {
        return cartMapper.deleteByUserIdAndProductId(userId, productId) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchRemoveFromCart(List<Long> cartIds) {
        if (CollUtil.isEmpty(cartIds)) {
            return true;
        }
        
        return cartMapper.batchDeleteByIds(cartIds) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchRemoveFromCartByUserIdAndProductIds(Long userId, List<Long> productIds) {
        if (CollUtil.isEmpty(productIds)) {
            return true;
        }
        
        return cartMapper.batchDeleteByUserIdAndProductIds(userId, productIds) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearCart(Long userId) {
        return cartMapper.deleteByUserId(userId) > 0;
    }
    
    @Override
    public List<CartVO> getCartByUserId(Long userId) {
        List<Cart> carts = cartMapper.selectByUserId(userId);
        return carts.stream()
                .map(this::convertToCartVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CartVO> getCartByUserIdAndProductIds(Long userId, List<Long> productIds) {
        if (CollUtil.isEmpty(productIds)) {
            return List.of();
        }
        
        List<Cart> carts = cartMapper.selectByUserIdAndProductIds(userId, productIds);
        return carts.stream()
                .map(this::convertToCartVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Long countCartByUserId(Long userId) {
        return cartMapper.countByUserId(userId);
    }
    
    @Override
    public Long sumCartQuantityByUserId(Long userId) {
        return cartMapper.sumQuantityByUserId(userId);
    }
    
    @Override
    public boolean checkCartExists(Long userId, Long productId) {
        return cartMapper.existsByUserIdAndProductId(userId, productId);
    }
    
    @Override
    public boolean validateCartStock(Long userId) {
        List<Cart> carts = cartMapper.selectByUserId(userId);
        
        if (CollUtil.isEmpty(carts)) {
            return true;
        }
        
        // 构建库存检查映射
        Map<Long, Integer> stockCheckMap = carts.stream()
                .collect(Collectors.toMap(Cart::getProductId, Cart::getQuantity));
        
        try {
            Result<Map<Long, Boolean>> result = productFeignClient.batchCheckStock(stockCheckMap);
            if (result.isSuccess() && result.getData() != null) {
                // 检查是否所有商品都有足够库存
                return result.getData().values().stream().allMatch(Boolean::booleanValue);
            }
        } catch (Exception e) {
            log.error("验证购物车库存失败，用户ID: {}", userId, e);
        }
        
        return false;
    }
    
    @Override
    public boolean validateCartStockByIds(List<Long> cartIds) {
        if (CollUtil.isEmpty(cartIds)) {
            return true;
        }
        
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Cart::getId, cartIds);
        List<Cart> carts = cartMapper.selectList(wrapper);
        
        if (CollUtil.isEmpty(carts)) {
            return true;
        }
        
        // 构建库存检查映射
        Map<Long, Integer> stockCheckMap = carts.stream()
                .collect(Collectors.toMap(Cart::getProductId, Cart::getQuantity));
        
        try {
            Result<Map<Long, Boolean>> result = productFeignClient.batchCheckStock(stockCheckMap);
            if (result.isSuccess() && result.getData() != null) {
                // 检查是否所有商品都有足够库存
                return result.getData().values().stream().allMatch(Boolean::booleanValue);
            }
        } catch (Exception e) {
            log.error("验证购物车库存失败，购物车ID列表: {}", cartIds, e);
        }
        
        return false;
    }
    
    @Override
    public List<CartVO> getRecentCartByUserId(Long userId, Integer limit) {
        List<Cart> carts = cartMapper.selectRecentByUserId(userId, limit);
        return carts.stream()
                .map(this::convertToCartVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int clearExpiredCartItems(Integer days) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(days);
        return cartMapper.deleteExpiredItems(expireTime);
    }
    
    @Override
    public CartStatisticsVO getCartStatistics() {
        CartStatisticsVO statistics = new CartStatisticsVO();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        // 统计今日购物车数据
        Long todayCount = cartMapper.countByTimeRange(startOfDay, endOfDay);
        
        statistics.setTodayCount(todayCount);
        
        return statistics;
    }
    
    @Override
    public List<Long> getHotCartProductIds(Integer limit) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(7); // 最近7天
        
        return cartMapper.selectHotCartProductIds(startTime, endTime, limit);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean syncCartProductInfo(Long userId) {
        List<Cart> carts = cartMapper.selectByUserId(userId);
        
        if (CollUtil.isEmpty(carts)) {
            return true;
        }
        
        try {
            // 获取所有商品ID
            List<Long> productIds = carts.stream()
                    .map(Cart::getProductId)
                    .distinct()
                    .collect(Collectors.toList());
            
            // 调用商品服务获取商品信息
            Result<List<ProductVO>> result = productFeignClient.getProductsByIds(productIds);
            if (result.isSuccess() && result.getData() != null) {
                Map<Long, ProductVO> productMap = result.getData().stream()
                        .collect(Collectors.toMap(ProductVO::getProductId, Function.identity()));
                
                // 检查商品是否还存在，如果不存在则删除购物车项
                List<Long> invalidCartIds = carts.stream()
                        .filter(cart -> !productMap.containsKey(cart.getProductId()))
                        .map(Cart::getId)
                        .collect(Collectors.toList());
                
                if (CollUtil.isNotEmpty(invalidCartIds)) {
                    cartMapper.batchDeleteByIds(invalidCartIds);
                    log.info("删除无效购物车项，用户ID: {}, 删除数量: {}", userId, invalidCartIds.size());
                }
                
                return true;
            }
        } catch (Exception e) {
            log.error("同步购物车商品信息失败，用户ID: {}", userId, e);
        }
        
        return false;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean mergeCart(Long userId, List<CartAddDTO> tempCartItems) {
        if (CollUtil.isEmpty(tempCartItems)) {
            return true;
        }
        
        for (CartAddDTO tempItem : tempCartItems) {
            tempItem.setUserId(userId);
            addToCart(tempItem);
        }
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseCartQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = cartMapper.selectByUserIdAndProductId(userId, productId);
        
        if (cart == null) {
            // 如果不存在，创建新的购物车项
            CartAddDTO cartAddDTO = new CartAddDTO();
            cartAddDTO.setUserId(userId);
            cartAddDTO.setProductId(productId);
            cartAddDTO.setQuantity(quantity);
            return addToCart(cartAddDTO);
        } else {
            // 如果存在，增加数量
            cart.setQuantity(cart.getQuantity() + quantity);
            cart.setUpdatedTime(LocalDateTime.now());
            return cartMapper.updateById(cart) > 0;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseCartQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = cartMapper.selectByUserIdAndProductId(userId, productId);
        
        if (cart == null) {
            return false;
        }
        
        int newQuantity = cart.getQuantity() - quantity;
        
        if (newQuantity <= 0) {
            // 如果数量为0或负数，删除该项
            return cartMapper.deleteById(cart.getId()) > 0;
        } else {
            // 更新数量
            cart.setQuantity(newQuantity);
            cart.setUpdateTime(LocalDateTime.now());
            return cartMapper.updateById(cart) > 0;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setCartQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = cartMapper.selectByUserIdAndProductId(userId, productId);
        
        if (cart == null) {
            if (quantity > 0) {
                // 如果不存在且数量大于0，创建新的购物车项
                CartAddDTO cartAddDTO = new CartAddDTO();
                cartAddDTO.setUserId(userId);
                cartAddDTO.setProductId(productId);
                cartAddDTO.setQuantity(quantity);
                return addToCart(cartAddDTO);
            }
            return true;
        } else {
            if (quantity <= 0) {
                // 如果数量为0或负数，删除该项
                return cartMapper.deleteById(cart.getId()) > 0;
            } else {
                // 更新数量
                cart.setQuantity(quantity);
                cart.setUpdatedTime(LocalDateTime.now());
                return cartMapper.updateById(cart) > 0;
            }
        }
    }
    
    /**
     * 转换为购物车VO
     */
    private CartVO convertToCartVO(Cart cart) {
        CartVO cartVO = new CartVO();
        BeanUtils.copyProperties(cart, cartVO);
        
        try {
            // 调用商品服务获取商品详细信息
            Result<ProductVO> result = productFeignClient.getProductById(cart.getProductId());
            if (result.isSuccess() && result.getData() != null) {
                ProductVO product = result.getData();
                cartVO.setProductName(product.getProductName());
                cartVO.setProductPrice(product.getPrice());
                cartVO.setProductImage(product.getMainImage());
                cartVO.setProductStock(product.getStock());
                cartVO.setProductStatus(product.getStatus());
            }
        } catch (Exception e) {
            log.error("获取商品信息失败，商品ID: {}", cart.getProductId(), e);
        }
        
        return cartVO;
    }
}