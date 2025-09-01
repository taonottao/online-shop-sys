package com.ecommerce.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.order.domain.dto.OrderCreateDTO;
import com.ecommerce.order.domain.dto.OrderUpdateDTO;
import com.ecommerce.order.domain.dto.OrderQueryDTO;
import com.ecommerce.order.domain.dto.OrderPaymentDTO;
import com.ecommerce.order.domain.dto.OrderShippingDTO;
import com.ecommerce.common.result.Result;
import com.ecommerce.order.domain.vo.OrderVO;
import com.ecommerce.order.domain.vo.OrderDetailVO;
import com.ecommerce.order.domain.vo.OrderStatisticsVO;
import com.ecommerce.order.domain.enums.OrderStatus;
import com.ecommerce.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单管理控制器
 * 提供订单相关的REST API接口
 */
@Tag(name = "订单管理", description = "订单相关接口")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {
    
    private final OrderService orderService;
    
    @Operation(summary = "创建订单")
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public Result<OrderDetailVO> createOrder(@RequestBody @Validated OrderCreateDTO orderCreateDTO) {
        OrderDetailVO orderDetailVO = orderService.createOrder(orderCreateDTO);
        return Result.success(orderDetailVO);
    }
    
    @Operation(summary = "根据ID获取订单详情")
    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<OrderDetailVO> getOrderById(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        OrderDetailVO orderDetailVO = orderService.getOrderById(orderId);
        return Result.success(orderDetailVO);
    }
    
    @Operation(summary = "根据订单号获取订单详情")
    @GetMapping("/orderNo/{orderNo}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<OrderDetailVO> getOrderByOrderNo(
            @Parameter(description = "订单号") @PathVariable String orderNo) {
        OrderDetailVO orderDetailVO = orderService.getOrderByOrderNo(orderNo);
        return Result.success(orderDetailVO);
    }
    
    @Operation(summary = "分页查询订单")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<IPage<OrderVO>> getOrdersPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            @Parameter(description = "订单状态") @RequestParam(required = false) String status,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo) {
        // 构建查询条件DTO
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setUserId(userId);
        queryDTO.setStatus(status);
        queryDTO.setOrderNo(orderNo);
        
        IPage<OrderVO> page = orderService.getOrderPage(queryDTO);
        return Result.success(page);
    }
    
    @Operation(summary = "根据用户ID分页查询订单")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<IPage<OrderVO>> getOrdersByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "订单状态") @RequestParam(required = false) String status) {
        // 将字符串状态转换为枚举
        OrderStatus orderStatus = null;
        if (status != null && !status.isEmpty()) {
            orderStatus = OrderStatus.valueOf(status.toUpperCase());
        }
        
        IPage<OrderVO> page = orderService.getOrderPageByUserId(userId, pageNum, pageSize, orderStatus);
        return Result.success(page);
    }
    
    @Operation(summary = "更新订单")
    @PutMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> updateOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @RequestBody @Validated OrderUpdateDTO orderUpdateDTO) {
        boolean result = orderService.updateOrder(orderId, orderUpdateDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "取消订单")
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        boolean result = orderService.cancelOrder(orderId, reason);
        return Result.success(result);
    }
    
    @Operation(summary = "批量取消订单")
    @PutMapping("/batch/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchCancelOrders(
            @RequestBody List<Long> orderIds,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        boolean result = orderService.batchCancelOrders(orderIds, reason);
        return Result.success(result);
    }
    
    @Operation(summary = "删除订单")
    @DeleteMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> deleteOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean result = orderService.deleteOrder(orderId);
        return Result.success(result);
    }
    
    @Operation(summary = "批量删除订单")
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchDeleteOrders(@RequestBody List<Long> orderIds) {
        boolean result = orderService.batchDeleteOrders(orderIds);
        return Result.success(result);
    }
    
    @Operation(summary = "支付订单")
    @PutMapping("/{orderId}/pay")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> payOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @Parameter(description = "支付方式") @RequestParam Integer paymentMethod,
            @Parameter(description = "支付流水号") @RequestParam String transactionId) {
        // 构建支付信息DTO
        OrderPaymentDTO paymentDTO = new OrderPaymentDTO();
        paymentDTO.setPaymentMethod(paymentMethod);
        paymentDTO.setTransactionId(transactionId);
        
        boolean result = orderService.payOrder(orderId, paymentDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "发货")
    @PutMapping("/{orderId}/ship")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> shipOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @Parameter(description = "物流公司") @RequestParam String shippingCompany,
            @Parameter(description = "物流单号") @RequestParam String trackingNumber) {
        // 构建发货信息DTO
        OrderShippingDTO shippingDTO = new OrderShippingDTO();
        shippingDTO.setShippingCompany(shippingCompany);
        shippingDTO.setTrackingNumber(trackingNumber);
        
        boolean result = orderService.shipOrder(orderId, shippingDTO);
        return Result.success(result);
    }
    
    @Operation(summary = "确认收货")
    @PutMapping("/{orderId}/confirm")
    @PreAuthorize("hasRole('USER')")
    public Result<Boolean> confirmOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean result = orderService.confirmOrder(orderId);
        return Result.success(result);
    }
    
    @Operation(summary = "完成订单")
    @PutMapping("/{orderId}/complete")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> completeOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean result = orderService.completeOrder(orderId);
        return Result.success(result);
    }
    
    @Operation(summary = "更新订单状态")
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> updateOrderStatus(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @Parameter(description = "原状态") @RequestParam String oldStatus,
            @Parameter(description = "新状态") @RequestParam String newStatus) {
        OrderStatus oldOrderStatus = OrderStatus.valueOf(oldStatus.toUpperCase());
        OrderStatus newOrderStatus = OrderStatus.valueOf(newStatus.toUpperCase());
        boolean result = orderService.updateOrderStatus(orderId, oldOrderStatus, newOrderStatus);
        return Result.success(result);
    }
    
    @Operation(summary = "批量更新订单状态")
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> batchUpdateOrderStatus(
            @RequestBody List<Long> orderIds,
            @Parameter(description = "原状态") @RequestParam String oldStatus,
            @Parameter(description = "新状态") @RequestParam String newStatus) {
        OrderStatus oldOrderStatus = OrderStatus.valueOf(oldStatus.toUpperCase());
        OrderStatus newOrderStatus = OrderStatus.valueOf(newStatus.toUpperCase());
        boolean result = orderService.batchUpdateOrderStatus(orderIds, oldOrderStatus, newOrderStatus);
        return Result.success(result);
    }
    
    @Operation(summary = "处理超时未支付订单")
    @PostMapping("/timeout/unpaid")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Integer> handleExpiredUnpaidOrders() {
        int count = orderService.handleExpiredUnpaidOrders();
        return Result.success(count);
    }
    
    @Operation(summary = "处理超时未确认收货订单")
    @PostMapping("/timeout/unconfirmed")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Integer> handleExpiredUnconfirmedOrders() {
        int count = orderService.handleExpiredUnconfirmedOrders();
        return Result.success(count);
    }
    
    @Operation(summary = "检查订单是否存在")
    @GetMapping("/exists")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkOrderExists(
            @Parameter(description = "订单号") @RequestParam String orderNo,
            @Parameter(description = "用户ID") @RequestParam Long userId) {
        boolean exists = orderService.checkOrderExists(orderNo, userId);
        return Result.success(exists);
    }
    
    @Operation(summary = "检查订单是否可以取消")
    @GetMapping("/{orderId}/cancelable")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkOrderCancelable(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean cancelable = orderService.canCancelOrder(orderId);
        return Result.success(cancelable);
    }
    
    @Operation(summary = "检查订单是否可以支付")
    @GetMapping("/{orderId}/payable")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkOrderPayable(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean payable = orderService.canPayOrder(orderId);
        return Result.success(payable);
    }
    
    @Operation(summary = "检查订单是否可以发货")
    @GetMapping("/{orderId}/shippable")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> checkOrderShippable(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean shippable = orderService.canShipOrder(orderId);
        return Result.success(shippable);
    }
    
    @Operation(summary = "检查订单是否可以确认收货")
    @GetMapping("/{orderId}/confirmable")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Boolean> checkOrderConfirmable(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        boolean confirmable = orderService.canConfirmOrder(orderId);
        return Result.success(confirmable);
    }
    
    @Operation(summary = "获取用户最近订单")
    @GetMapping("/user/{userId}/recent")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<List<OrderVO>> getUserRecentOrders(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "数量限制") @RequestParam(defaultValue = "10") Integer limit) {
        List<OrderVO> orders = orderService.getRecentOrdersByUserId(userId, limit);
        return Result.success(orders);
    }
    
    @Operation(summary = "统计用户订单数量")
    @GetMapping("/user/{userId}/count")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<Long> countUserOrders(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "订单状态") @RequestParam(required = false) String status) {
        OrderStatus orderStatus = null;
        if (status != null && !status.isEmpty()) {
            orderStatus = OrderStatus.valueOf(status.toUpperCase());
        }
        Long count = orderService.countOrdersByUserId(userId, orderStatus);
        return Result.success(count);
    }
    
    @Operation(summary = "统计用户订单总金额")
    @GetMapping("/user/{userId}/totalAmount")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public Result<BigDecimal> sumUserOrderAmount(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "开始时间") @RequestParam(required = false) String startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) String endTime) {
        // 这里可以根据需要解析时间参数
        BigDecimal amount = orderService.sumOrderAmountByUserId(userId, null, null);
        return Result.success(amount);
    }
    
    @Operation(summary = "获取订单统计信息")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<OrderStatisticsVO> getOrderStatistics(
            @Parameter(description = "开始时间") @RequestParam(required = false) String startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) String endTime) {
        // 这里可以根据需要解析时间参数
        OrderStatisticsVO statistics = orderService.getOrderStatistics(null, null);
        return Result.success(statistics);
    }
    
    @Operation(summary = "根据商品ID查询相关订单")
    @GetMapping("/product/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<OrderVO>> getOrdersByProductId(
            @Parameter(description = "商品ID") @PathVariable Long productId) {
        List<OrderVO> orders = orderService.getOrdersByProductId(productId);
        return Result.success(orders);
    }
}