package com.ecommerce.order.controller;

import com.ecommerce.order.domain.dto.OrderItemCreateDTO;
import com.ecommerce.order.domain.dto.OrderItemUpdateDTO;
import com.ecommerce.common.result.Result;
import com.ecommerce.order.domain.vo.OrderItemStatisticsVO;
import com.ecommerce.order.domain.vo.OrderItemVO;
import com.ecommerce.product.domain.vo.ProductSalesVO;
import com.ecommerce.order.service.OrderItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单项管理控制器
 * 提供订单项相关的REST API接口
 */
@Tag(name = "订单项管理", description = "订单项相关接口")
@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
@Validated
public class OrderItemController {
    
    private final OrderItemService orderItemService;
    
    @Operation(summary = "创建订单项")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> createOrderItem(@RequestBody @Validated OrderItemCreateDTO orderItemCreateDTO) {
        boolean result = orderItemService.createOrderItem(orderItemCreateDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "批量创建订单项")
    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchCreateOrderItems(@RequestBody @Validated List<OrderItemCreateDTO> orderItemCreateDTOs) {
        boolean result = orderItemService.batchCreateOrderItems(orderItemCreateDTOs);
        return Result.success(result);
    }
    
    @Operation(summary = "更新订单项")
    @PutMapping("/{orderItemId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> updateOrderItem(
            @Parameter(description = "订单项ID") @PathVariable Long orderItemId,
            @RequestBody @Validated OrderItemUpdateDTO orderItemUpdateDTO) {
        boolean result = orderItemService.updateOrderItem(orderItemId, orderItemUpdateDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "批量更新订单项")
    @PutMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchUpdateOrderItems(@RequestBody @Validated List<OrderItemUpdateDTO> orderItemUpdateDTOs) {
        boolean result = orderItemService.batchUpdateOrderItems(orderItemUpdateDTOs);
        return Result.success(result);
    }
    
    @Operation(summary = "删除订单项")
    @DeleteMapping("/{orderItemId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> deleteOrderItem(
            @Parameter(description = "订单项ID") @PathVariable Long orderItemId) {
        boolean result = orderItemService.deleteOrderItem(orderItemId);
        return Result.success(result);
    }
    
    @Operation(summary = "批量删除订单项")
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchDeleteOrderItems(@RequestBody List<Long> orderItemIds) {
        boolean result = orderItemService.batchDeleteOrderItems(orderItemIds);
        return Result.success(result);
    }
    
    @Operation(summary = "根据订单ID删除订单项")
    @DeleteMapping("/order/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> deleteOrderItemsByOrderId(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean result = orderItemService.deleteOrderItemsByOrderId(orderId);
        return Result.success(result);
    }
    
    @Operation(summary = "根据ID获取订单项详情")
    @GetMapping("/{orderItemId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<OrderItemVO> getOrderItemById(
            @Parameter(description = "订单项ID") @PathVariable Long orderItemId) {
        OrderItemVO orderItemVO = orderItemService.getOrderItemById(orderItemId);
        return Result.success(orderItemVO);
    }
    
    @Operation(summary = "根据订单ID获取订单项列表")
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<List<OrderItemVO>> getOrderItemsByOrderId(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        List<OrderItemVO> orderItems = orderItemService.getOrderItemsByOrderId(orderId);
        return Result.success(orderItems);
    }
    
    @Operation(summary = "根据商品ID获取订单项列表")
    @GetMapping("/product/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<OrderItemVO>> getOrderItemsByProductId(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        List<OrderItemVO> orderItems = orderItemService.getOrderItemsByProductId(productId);
        return Result.success(orderItems);
    }
    
    @Operation(summary = "根据用户ID获取订单项列表")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<List<OrderItemVO>> getOrderItemsByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<OrderItemVO> orderItems = orderItemService.getOrderItemsByUserId(userId);
        return Result.success(orderItems);
    }
    
    @Operation(summary = "统计订单项数量")
    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> countOrderItems(
            @Parameter(description = "订单ID") @RequestParam(required = false) Long orderId,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId) {
        Long count = orderItemService.countOrderItems(orderId, productId, userId);
        return Result.success(count);
    }
    
    @Operation(summary = "统计商品销量")
    @GetMapping("/product/{productId}/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> countProductSales(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        Long sales = orderItemService.countProductSales(productId);
        return Result.success(sales);
    }
    
    @Operation(summary = "统计商品销售金额")
    @GetMapping("/product/{productId}/salesAmount")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<BigDecimal> sumProductSalesAmount(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        BigDecimal amount = orderItemService.sumProductSalesAmount(productId);
        return Result.success(amount);
    }
    
    @Operation(summary = "获取热销商品列表")
    @GetMapping("/hot-selling")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<ProductSalesVO>> getHotSellingProducts(
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<ProductSalesVO> products = orderItemService.getHotSellingProducts(limit);
        return Result.success(products);
    }
    
    @Operation(summary = "获取用户购买过的商品列表")
    @GetMapping("/user/{userId}/purchased")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<List<OrderItemVO>> getUserPurchasedProducts(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<OrderItemVO> products = orderItemService.getUserPurchasedProducts(userId);
        return Result.success(products);
    }
    
    @Operation(summary = "检查用户是否购买过指定商品")
    @GetMapping("/user/{userId}/product/{productId}/purchased")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkUserPurchasedProduct(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        boolean purchased = orderItemService.checkUserPurchasedProduct(userId, productId);
        return Result.success(purchased);
    }
    
    @Operation(summary = "获取商品的购买用户数量")
    @GetMapping("/product/{productId}/buyers")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> countProductBuyers(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        Long count = orderItemService.countProductBuyers(productId);
        return Result.success(count);
    }
    
    @Operation(summary = "根据时间范围统计订单项数量")
    @GetMapping("/count/timeRange")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> countOrderItemsByTimeRange(
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Long count = orderItemService.countOrderItemsByTimeRange(startTime, endTime);
        return Result.success(count);
    }
    
    @Operation(summary = "根据时间范围统计订单项总金额")
    @GetMapping("/amount/timeRange")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<BigDecimal> sumOrderItemAmountByTimeRange(
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        BigDecimal amount = orderItemService.sumOrderItemAmountByTimeRange(startTime, endTime);
        return Result.success(amount);
    }
    
    @Operation(summary = "获取用户最近购买的商品")
    @GetMapping("/user/{userId}/recent")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<List<OrderItemVO>> getUserRecentPurchases(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<OrderItemVO> purchases = orderItemService.getUserRecentPurchases(userId, limit);
        return Result.success(purchases);
    }
    
    @Operation(summary = "获取订单项统计信息")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<OrderItemStatisticsVO> getOrderItemStatistics() {
        OrderItemStatisticsVO statistics = orderItemService.getOrderItemStatistics();
        return Result.success(statistics);
    }
    
    @Operation(summary = "检查订单项是否存在")
    @GetMapping("/{orderItemId}/exists")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkOrderItemExists(
            @Parameter(description = "订单项ID") @PathVariable Long orderItemId) {
        boolean exists = orderItemService.checkOrderItemExists(orderItemId);
        return Result.success(exists);
    }
    
    @Operation(summary = "根据订单ID检查订单项是否存在")
    @GetMapping("/order/{orderId}/exists")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkOrderItemExistsByOrderId(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean exists = orderItemService.checkOrderItemExistsByOrderId(orderId);
        return Result.success(exists);
    }
    
    @Operation(summary = "计算订单项总金额")
    @GetMapping("/order/{orderId}/totalAmount")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<BigDecimal> calculateOrderItemTotalAmount(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        BigDecimal amount = orderItemService.calculateOrderItemTotalAmount(orderId);
        return Result.success(amount);
    }
    
    @Operation(summary = "更新商品销量")
    @PutMapping("/product/{productId}/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> updateProductSales(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "销量数量") @RequestParam Integer quantity) {
        boolean result = orderItemService.updateProductSales(productId, quantity);
        return Result.success(result);
    }
    
    @Operation(summary = "批量更新商品销量")
    @PutMapping("/products/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchUpdateProductSales(
            @RequestBody List<Long> productIds,
            @RequestBody List<Integer> quantities) {
        boolean result = orderItemService.batchUpdateProductSales(productIds, quantities);
        return Result.success(result);
    }
}