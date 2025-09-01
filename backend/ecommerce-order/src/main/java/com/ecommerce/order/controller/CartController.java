package com.ecommerce.order.controller;

import com.ecommerce.order.domain.dto.CartAddDTO;
import com.ecommerce.order.domain.dto.CartUpdateDTO;
import com.ecommerce.order.domain.vo.CartVO;
import com.ecommerce.order.domain.vo.CartStatisticsVO;
import com.ecommerce.common.result.Result;
import com.ecommerce.order.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车管理控制器
 * 提供购物车相关的REST API接口
 */
@Tag(name = "购物车管理", description = "购物车相关接口")
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Validated
public class CartController {
    
    private final CartService cartService;
    
    @Operation(summary = "添加商品到购物车")
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> addToCart(@RequestBody @Validated CartAddDTO cartAddDTO) {
        boolean result = cartService.addToCart(cartAddDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "批量添加商品到购物车")
    @PostMapping("/batch")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> batchAddToCart(@RequestBody @Validated List<CartAddDTO> cartAddDTOs) {
        boolean result = cartService.batchAddToCart(cartAddDTOs);
        return Result.success(result);
    }
    
    @Operation(summary = "更新购物车商品")
    @PutMapping("/{cartId}")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> updateCart(
            @Parameter(description = "购物车ID") @PathVariable Long cartId,
            @RequestBody @Validated CartUpdateDTO cartUpdateDTO) {
        boolean result = cartService.updateCart(cartId, cartUpdateDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "批量更新购物车商品")
    @PutMapping("/batch")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> batchUpdateCart(@RequestBody @Validated List<CartUpdateDTO> cartUpdateDTOs) {
        boolean result = cartService.batchUpdateCart(cartUpdateDTOs);
        return Result.success(result);
    }
    
    @Operation(summary = "从购物车移除商品")
    @DeleteMapping("/{cartId}")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> removeFromCart(
            @Parameter(description = "购物车ID") @PathVariable Long cartId) {
        boolean result = cartService.removeFromCart(cartId);
        return Result.success(result);
    }
    
    @Operation(summary = "根据用户ID和商品ID移除商品")
    @DeleteMapping("/user/{userId}/product/{productId}")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> removeFromCartByUserIdAndProductId(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        boolean result = cartService.removeFromCartByUserIdAndProductId(userId, productId);
        return Result.success(result);
    }
    
    @Operation(summary = "批量移除购物车商品")
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> batchRemoveFromCart(@RequestBody List<Long> cartIds) {
        boolean result = cartService.batchRemoveFromCart(cartIds);
        return Result.success(result);
    }
    
    @Operation(summary = "批量根据用户ID和商品ID移除商品")
    @DeleteMapping("/user/{userId}/products")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> batchRemoveFromCartByUserIdAndProductIds(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<Long> productIds) {
        boolean result = cartService.batchRemoveFromCartByUserIdAndProductIds(userId, productIds);
        return Result.success(result);
    }
    
    @Operation(summary = "清空购物车")
    @DeleteMapping("/user/{userId}/clear")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> clearCart(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        boolean result = cartService.clearCart(userId);
        return Result.success(result);
    }
    
    @Operation(summary = "获取用户购物车列表")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER')")
    public Result<List<CartVO>> getCartByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<CartVO> cartList = cartService.getCartByUserId(userId);
        return Result.success(cartList);
    }
    
    @Operation(summary = "根据用户ID和商品ID列表获取购物车")
    @GetMapping("/user/{userId}/products")
    @PreAuthorize("hasRole('USER')")
    public Result<List<CartVO>> getCartByUserIdAndProductIds(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<Long> productIds) {
        List<CartVO> cartList = cartService.getCartByUserIdAndProductIds(userId, productIds);
        return Result.success(cartList);
    }
    
    @Operation(summary = "统计用户购物车商品数量")
    @GetMapping("/user/{userId}/count")
    @PreAuthorize("hasRole('USER')")
    public Result<Long> countCartByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Long count = cartService.countCartByUserId(userId);
        return Result.success(count);
    }
    
    @Operation(summary = "统计用户购物车商品总数量")
    @GetMapping("/user/{userId}/totalQuantity")
    @PreAuthorize("hasRole('USER')")
    public Result<Long> sumCartQuantityByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Long totalQuantity = cartService.sumCartQuantityByUserId(userId);
        return Result.success(totalQuantity);
    }
    
    @Operation(summary = "检查购物车商品是否存在")
    @GetMapping("/user/{userId}/product/{productId}/exists")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> checkCartExists(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        boolean exists = cartService.checkCartExists(userId, productId);
        return Result.success(exists);
    }
    
    @Operation(summary = "验证购物车商品库存")
    @GetMapping("/user/{userId}/validateStock")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> validateCartStock(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        boolean valid = cartService.validateCartStock(userId);
        return Result.success(valid);
    }
    
    @Operation(summary = "根据ID列表验证购物车商品库存")
    @PostMapping("/validateStock")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> validateCartStockByIds(@RequestBody List<Long> cartIds) {
        boolean valid = cartService.validateCartStockByIds(cartIds);
        return Result.success(valid);
    }
    
    @Operation(summary = "获取用户最近添加的购物车商品")
    @GetMapping("/user/{userId}/recent")
    @PreAuthorize("hasRole('USER')")
    public Result<List<CartVO>> getRecentCartByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<CartVO> cartList = cartService.getRecentCartByUserId(userId, limit);
        return Result.success(cartList);
    }
    
    @Operation(summary = "清理过期购物车商品")
    @DeleteMapping("/expired")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Integer> clearExpiredCartItems(
            @Parameter(description = "过期天数") @RequestParam(defaultValue = "30") Integer days) {
        int count = cartService.clearExpiredCartItems(days);
        return Result.success(count);
    }
    
    @Operation(summary = "获取购物车统计信息")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<CartStatisticsVO> getCartStatistics() {
        CartStatisticsVO statistics = cartService.getCartStatistics();
        return Result.success(statistics);
    }
    
    @Operation(summary = "获取热门购物车商品ID")
    @GetMapping("/hot/products")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Long>> getHotCartProductIds(
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<Long> productIds = cartService.getHotCartProductIds(limit);
        return Result.success(productIds);
    }
    
    @Operation(summary = "同步购物车商品信息")
    @PostMapping("/user/{userId}/sync")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> syncCartProductInfo(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        boolean result = cartService.syncCartProductInfo(userId);
        return Result.success(result);
    }
    
    @Operation(summary = "合并购物车")
    @PostMapping("/user/{userId}/merge")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> mergeCart(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @RequestBody List<CartAddDTO> tempCartItems) {
        boolean result = cartService.mergeCart(userId, tempCartItems);
        return Result.success(result);
    }
    
    @Operation(summary = "增加购物车商品数量")
    @PutMapping("/user/{userId}/product/{productId}/increase")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> increaseCartQuantity(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "增加数量") @RequestParam Integer quantity) {
        boolean result = cartService.increaseCartQuantity(userId, productId, quantity);
        return Result.success(result);
    }
    
    @Operation(summary = "减少购物车商品数量")
    @PutMapping("/user/{userId}/product/{productId}/decrease")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> decreaseCartQuantity(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "减少数量") @RequestParam Integer quantity) {
        boolean result = cartService.decreaseCartQuantity(userId, productId, quantity);
        return Result.success(result);
    }
    
    @Operation(summary = "设置购物车商品数量")
    @PutMapping("/user/{userId}/product/{productId}/quantity")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> setCartQuantity(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "商品数量") @RequestParam Integer quantity) {
        boolean result = cartService.setCartQuantity(userId, productId, quantity);
        return Result.success(result);
    }
}