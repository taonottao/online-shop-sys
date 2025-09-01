package com.ecommerce.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.order.domain.entity.Order;
import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.order.domain.entity.Cart;
import com.ecommerce.order.domain.dto.OrderCreateDTO;
import com.ecommerce.order.domain.dto.OrderUpdateDTO;
import com.ecommerce.order.domain.dto.OrderQueryDTO;
import com.ecommerce.order.domain.dto.OrderPaymentDTO;
import com.ecommerce.order.domain.dto.OrderShippingDTO;
import com.ecommerce.order.domain.dto.OrderItemCreateDTO;
import com.ecommerce.order.domain.vo.OrderVO;
import com.ecommerce.order.domain.vo.OrderDetailVO;
import com.ecommerce.order.domain.vo.OrderStatisticsVO;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.order.domain.enums.OrderStatus;
import com.ecommerce.common.enums.ErrorCode;
import com.ecommerce.common.utils.IdGenerator;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.mapper.OrderItemMapper;
import com.ecommerce.order.mapper.CartMapper;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.collection.CollUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 * 提供订单创建、管理、状态跟踪等核心业务功能
 *
 * @author ecommerce
 * @since 2024-01-20
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final OrderItemService orderItemService;
    private final IdGenerator idGenerator;

    @Override
    public boolean validateOrderCreate(OrderCreateDTO orderCreateDTO) {
        if (orderCreateDTO == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单创建信息不能为空");
        }
        
        if (orderCreateDTO.getUserId() == null || orderCreateDTO.getUserId() <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户ID无效");
        }
        
        if (CollUtil.isEmpty(orderCreateDTO.getOrderItems())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单项不能为空");
        }
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailVO createOrder(OrderCreateDTO createDTO) {
        log.info("开始创建订单，用户ID: {}", createDTO.getUserId());
        
        // 参数验证
        validateOrderCreateDTO(createDTO);
        
        // 创建订单
        Order order = buildOrder(createDTO);
        save(order);
        
        // 创建订单项
        for (OrderCreateDTO.OrderItemCreateDTO itemDTO : createDTO.getOrderItems()) {
            OrderItemCreateDTO orderItemCreateDTO = new OrderItemCreateDTO();
            orderItemCreateDTO.setOrderId(order.getId());
            orderItemCreateDTO.setProductId(itemDTO.getProductId());
            orderItemCreateDTO.setQuantity(itemDTO.getQuantity());
            orderItemCreateDTO.setUnitPrice(itemDTO.getUnitPrice());
            
            boolean success = orderItemService.createOrderItem(orderItemCreateDTO);
            if (!success) {
                throw new BusinessException(ErrorCode.DATABASE_INSERT_FAILED, "创建订单项失败");
            }
        }
        
        // 获取创建的订单项列表
        List<OrderItem> orderItems = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        
        // 计算并更新订单总金额
        BigDecimal totalAmount = calculateOrderAmount(createDTO);
        order.setActualAmount(totalAmount.multiply(new BigDecimal(100)).longValue()); // 转换为分
        updateById(order);
        
        log.info("订单创建成功，订单号: {}, 总金额: {}", order.getOrderNo(), totalAmount);
        return convertToOrderDetailVO(order, orderItems);
    }

    @Override
    public IPage<OrderVO> getOrderPage(OrderQueryDTO queryDTO) {
        log.info("分页查询订单列表，查询条件: {}", queryDTO);
        
        Page<Order> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(queryDTO.getStatus())) {
            wrapper.eq(Order::getStatus, Integer.valueOf(queryDTO.getStatus()));
        }
        if (StrUtil.isNotBlank(queryDTO.getOrderNo())) {
            wrapper.like(Order::getOrderNo, queryDTO.getOrderNo());
        }
        if (queryDTO.getUserId() != null) {
            wrapper.eq(Order::getUserId, queryDTO.getUserId());
        }
        if (StrUtil.isNotBlank(queryDTO.getStartTime())) {
            wrapper.ge(Order::getCreatedTime, LocalDateTime.parse(queryDTO.getStartTime()));
        }
        if (StrUtil.isNotBlank(queryDTO.getEndTime())) {
            wrapper.le(Order::getCreatedTime, LocalDateTime.parse(queryDTO.getEndTime()));
        }
        
        wrapper.orderByDesc(Order::getCreatedTime);
        IPage<Order> orderPage = page(page, wrapper);
        
        return orderPage.convert(this::convertToOrderVO);
    }

    @Override
    public IPage<OrderVO> getOrderPageByUserId(Long userId, Integer pageNum, Integer pageSize, OrderStatus status) {
        log.info("分页查询订单列表，用户ID: {}, 状态: {}, 页码: {}, 每页数量: {}", userId, status, pageNum, pageSize);
        
        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> orderPage = orderMapper.selectOrderPageByUserId(page, userId, status);
        
        return orderPage.convert(this::convertToOrderVO);
    }

    @Override
    public OrderDetailVO getOrderByOrderNo(String orderNo) {
        if (StrUtil.isBlank(orderNo)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单号不能为空");
        }
        
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 获取订单项
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
        return convertToOrderDetailVO(order, orderItems);
    }

    @Override
    public OrderDetailVO getOrderById(Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 获取订单项
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        return convertToOrderDetailVO(order, orderItems);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrder(Long orderId, OrderUpdateDTO updateDTO) {
        log.info("更新订单信息，订单ID: {}", orderId);
        
        if (orderId == null || orderId <= 0 || updateDTO == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单更新参数不能为空");
        }
        
        Order existingOrder = getById(orderId);
        if (existingOrder == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有待支付状态的订单可以修改收货信息
        if (!OrderStatus.PENDING_PAYMENT.getCode().equals(existingOrder.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "当前订单状态不允许修改");
        }
        
        Order order = new Order();
        order.setId(orderId);
        if (StrUtil.isNotBlank(updateDTO.getReceiverName())) {
            order.setReceiverName(updateDTO.getReceiverName());
        }
        if (StrUtil.isNotBlank(updateDTO.getReceiverPhone())) {
            order.setReceiverPhone(updateDTO.getReceiverPhone());
        }
        if (StrUtil.isNotBlank(updateDTO.getReceiverAddress())) {
            order.setReceiverAddress(updateDTO.getReceiverAddress());
        }
        if (StrUtil.isNotBlank(updateDTO.getRemark())) {
            order.setUserRemark(updateDTO.getRemark());
        }
        order.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(order);
        log.info("订单信息更新完成，订单ID: {}, 结果: {}", orderId, result);
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmOrder(Long orderId) {
        log.info("确认收货，订单ID: {}", orderId);
        
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有已发货状态的订单可以确认收货
        if (!OrderStatus.SHIPPED.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单状态不正确，无法确认收货");
        }
        
        // 更新订单状态为已完成
        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setConfirmTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(order);
        log.info("订单确认收货完成，订单ID: {}, 结果: {}", orderId, result);
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOrder(Long orderId) {
        log.info("完成订单，订单ID: {}", orderId);
        
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有已发货状态的订单可以完成
        if (!OrderStatus.SHIPPED.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单状态不正确，无法完成订单");
        }
        
        // 更新订单状态为已完成
        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setConfirmTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(order);
        log.info("订单完成，订单ID: {}, 结果: {}", orderId, result);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderStatus(Long orderId, OrderStatus oldStatus, OrderStatus newStatus) {
        log.info("更新订单状态，订单ID: {}, 新状态: {}, 旧状态: {}", orderId, newStatus, oldStatus);
        
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        if (newStatus == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "新状态不能为空");
        }
        
        int result = orderMapper.updateOrderStatus(orderId, oldStatus, newStatus);
        if (result == 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单状态更新失败，可能订单不存在或状态不匹配");
        }
        
        log.info("订单状态更新成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateOrderStatus(List<Long> orderIds, OrderStatus oldStatus, OrderStatus newStatus) {
        log.info("批量更新订单状态，订单数量: {}, 新状态: {}, 旧状态: {}", orderIds.size(), newStatus, oldStatus);
        
        if (CollectionUtils.isEmpty(orderIds)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID列表不能为空");
        }
        
        if (newStatus == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "新状态不能为空");
        }
        
        int result = orderMapper.batchUpdateOrderStatus(orderIds, oldStatus, newStatus);
        log.info("批量更新订单状态完成，影响行数: {}", result);
        return result > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderPayment(Long orderId, String paymentMethod, LocalDateTime paymentTime, String transactionId) {
        log.info("更新订单支付信息，订单ID: {}, 支付方式: {}, 交易号: {}", orderId, paymentMethod, transactionId);
        
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        int result = orderMapper.updateOrderPayment(orderId, paymentMethod, paymentTime, transactionId);
        if (result == 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单支付信息更新失败");
        }
        
        // 同时更新订单状态为已支付
        updateOrderStatus(orderId, OrderStatus.PENDING_PAYMENT, OrderStatus.PAID);
        
        log.info("订单支付信息更新成功，订单ID: {}", orderId);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderShipping(Long orderId, String shippingMethod, String trackingNumber, LocalDateTime shippingTime) {
        log.info("更新订单物流信息，订单ID: {}, 物流方式: {}, 快递单号: {}", orderId, shippingMethod, trackingNumber);
        
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        int result = orderMapper.updateOrderShipping(orderId, shippingMethod, trackingNumber, shippingTime);
        if (result == 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "订单物流信息更新失败");
        }
        
        // 同时更新订单状态为已发货
        updateOrderStatus(orderId, OrderStatus.PAID, OrderStatus.SHIPPED);
        
        log.info("订单物流信息更新成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCancelOrders(List<Long> orderIds, String reason) {
        if (CollectionUtils.isEmpty(orderIds)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID列表不能为空");
        }
        
        if (StrUtil.isBlank(reason)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "取消原因不能为空");
        }
        
        boolean allSuccess = true;
        for (Long orderId : orderIds) {
            try {
                boolean result = cancelOrder(orderId, reason);
                if (!result) {
                    allSuccess = false;
                    log.warn("订单取消失败，订单ID: {}", orderId);
                }
            } catch (Exception e) {
                allSuccess = false;
                log.error("订单取消异常，订单ID: {}, 错误: {}", orderId, e.getMessage());
            }
        }
        
        return allSuccess;
    }
    
    @Override
    public boolean deleteOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有已取消或已完成的订单才能删除
        if (!OrderStatus.CANCELLED.getCode().equals(order.getStatus()) && 
            !OrderStatus.COMPLETED.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "只有已取消或已完成的订单才能删除");
        }
        
        boolean result = removeById(orderId);
        log.info("订单删除完成，订单ID: {}, 结果: {}", orderId, result);
        return result;
    }
    
    @Override
    public boolean batchDeleteOrders(List<Long> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID列表不能为空");
        }
        
        boolean allSuccess = true;
        for (Long orderId : orderIds) {
            try {
                boolean result = deleteOrder(orderId);
                if (!result) {
                    allSuccess = false;
                    log.warn("订单删除失败，订单ID: {}", orderId);
                }
            } catch (Exception e) {
                allSuccess = false;
                log.error("订单删除异常，订单ID: {}, 错误: {}", orderId, e.getMessage());
            }
        }
        
        return allSuccess;
    }

    @Override
    public boolean cancelOrder(Long orderId, String reason) {
        log.info("取消订单，订单ID: {}, 取消原因: {}", orderId, reason);
        
        if (orderId == null || orderId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有待支付状态的订单可以取消
        if (!OrderStatus.PENDING_PAYMENT.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "当前订单状态不允许取消");
        }
        
        // 更新取消原因
        if (StrUtil.isNotBlank(reason)) {
            Order updateOrder = new Order();
            updateOrder.setId(orderId);
            updateOrder.setCancelReason(reason);
            updateById(updateOrder);
        }
        
        return updateOrderStatus(orderId, OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED);
    }



    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceipt(Long orderId, Long userId) {
        log.info("确认收货，订单ID: {}, 用户ID: {}", orderId, userId);
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限操作此订单");
        }
        
        // 只有已发货状态的订单可以确认收货
        if (!OrderStatus.SHIPPED.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "当前订单状态不允许确认收货");
        }
        
        // 更新订单状态为已完成，并设置收货时间
        order.setStatus(OrderStatus.COMPLETED.getCode());
        // order.setDeliveryTime(LocalDateTime.now()); // 字段不存在，暂时注释
        order.setConfirmTime(LocalDateTime.now()); // 使用确认收货时间代替
        updateById(order);
        
        log.info("确认收货成功，订单ID: {}", orderId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId, OrderPaymentDTO orderPaymentDTO) {
        log.info("支付订单，订单ID: {}, 支付信息: {}", orderId, orderPaymentDTO);
        
        if (orderId == null || orderId <= 0 || orderPaymentDTO == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID或支付信息无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有待支付状态的订单可以支付
        if (!OrderStatus.PENDING_PAYMENT.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "当前订单状态不允许支付");
        }
        
        // 更新支付信息
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setPaymentMethod(orderPaymentDTO.getPaymentMethod());
        updateOrder.setPaymentTime(LocalDateTime.now());
        if (StrUtil.isNotBlank(orderPaymentDTO.getTransactionId())) {
            updateOrder.setAdminRemark("交易ID: " + orderPaymentDTO.getTransactionId());
        }
        updateById(updateOrder);
        
        return updateOrderStatus(orderId, OrderStatus.PENDING_PAYMENT, OrderStatus.PAID);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean shipOrder(Long orderId, OrderShippingDTO orderShippingDTO) {
        log.info("发货订单，订单ID: {}, 发货信息: {}", orderId, orderShippingDTO);
        
        if (orderId == null || orderId <= 0 || orderShippingDTO == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单ID或发货信息无效");
        }
        
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "订单不存在");
        }
        
        // 只有已支付状态的订单可以发货
        if (!OrderStatus.PAID.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR, "当前订单状态不允许发货");
        }
        
        // 更新发货信息
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setLogisticsCompany(orderShippingDTO.getShippingCompany());
        updateOrder.setLogisticsNo(orderShippingDTO.getTrackingNumber());
        updateOrder.setShipTime(LocalDateTime.now());
        updateById(updateOrder);
        
        return updateOrderStatus(orderId, OrderStatus.PAID, OrderStatus.SHIPPED);
    }



public List<OrderVO> getOrdersByStatus(String status) {
        if (StrUtil.isBlank(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单状态不能为空");
        }
        
        // 将String状态转换为OrderStatus枚举
        OrderStatus orderStatus = OrderStatus.getByCode(Integer.valueOf(status));
        if (orderStatus == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "无效的订单状态");
        }
        
        List<Order> orders = orderMapper.selectOrdersByStatus(orderStatus);
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }

    public List<OrderVO> getExpiredUnpaidOrders(Integer timeoutMinutes) {
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(timeoutMinutes);
        List<Order> orders = orderMapper.selectExpiredUnpaidOrders(expireTime);
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }

    public List<OrderVO> getExpiredUnconfirmedOrders(Integer timeoutDays) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(timeoutDays);
        List<Order> orders = orderMapper.selectExpiredUnconfirmedOrders(expireTime);
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int handleExpiredUnpaidOrders() {
        log.info("处理超时未支付订单");
        
        // 默认超时时间30分钟
        List<OrderVO> expiredOrders = getExpiredUnpaidOrders(30);
        if (CollectionUtils.isEmpty(expiredOrders)) {
            log.info("没有找到超时未支付的订单");
            return 0;
        }
        
        int successCount = 0;
        for (OrderVO orderVO : expiredOrders) {
            try {
                if (updateOrderStatus(orderVO.getId(), OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED)) {
                    successCount++;
                }
            } catch (Exception e) {
                log.warn("取消超时订单失败，订单ID: {}, 错误: {}", orderVO.getId(), e.getMessage());
            }
        }
        
        log.info("处理超时未支付订单完成，成功数量: {}/{}", successCount, expiredOrders.size());
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int handleExpiredUnconfirmedOrders() {
        log.info("处理超时未确认收货订单");
        
        // 默认超时时间7天
        List<OrderVO> expiredOrders = getExpiredUnconfirmedOrders(7);
        if (CollectionUtils.isEmpty(expiredOrders)) {
            log.info("没有找到超时未确认收货的订单");
            return 0;
        }
        
        int successCount = 0;
        for (OrderVO orderVO : expiredOrders) {
            try {
                if (updateOrderStatus(orderVO.getId(), OrderStatus.SHIPPED, OrderStatus.COMPLETED)) {
                    successCount++;
                }
            } catch (Exception e) {
                log.warn("自动确认收货失败，订单ID: {}, 错误: {}", orderVO.getId(), e.getMessage());
            }
        }
        
        log.info("处理超时未确认收货订单完成，成功数量: {}/{}", successCount, expiredOrders.size());
        return successCount;
    }

    @Override
    public boolean checkOrderExists(String orderNo, Long userId) {
        if (StrUtil.isBlank(orderNo) || userId == null || userId <= 0) {
            return false;
        }
        
        return orderMapper.existsByOrderNoAndUserId(orderNo, userId);
    }

    @Override
    public boolean canCancelOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return false;
        }
        
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        
        // 只有待支付状态的订单可以取消
        return OrderStatus.PENDING_PAYMENT.getCode().equals(order.getStatus());
    }

    @Override
    public boolean canPayOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return false;
        }
        
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        
        // 只有待支付状态的订单可以支付
        return OrderStatus.PENDING_PAYMENT.getCode().equals(order.getStatus());
    }
    
    @Override
    public boolean canShipOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return false;
        }
        
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        
        // 只有已支付状态的订单可以发货
        return OrderStatus.PAID.getCode().equals(order.getStatus());
    }
    
    @Override
    public boolean canConfirmOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return false;
        }
        
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        
        // 只有已发货状态的订单可以确认收货
        return OrderStatus.SHIPPED.getCode().equals(order.getStatus());
    }

    @Override
    public Long countOrdersByUserId(Long userId, OrderStatus status) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户ID无效");
        }
        
        return orderMapper.countOrdersByUserId(userId, status);
    }

    @Override
    public BigDecimal sumOrderAmountByUserId(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户ID无效");
        }
        
        return orderMapper.sumOrderAmountByUserId(userId, startTime, endTime);
    }

    @Override
    public OrderStatisticsVO getOrderStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        // TODO: 需要在OrderMapper中实现countByTimeRange和sumAmountByTimeRange方法
        // Long orderCount = orderMapper.countByTimeRange(startTime, endTime);
        // BigDecimal totalAmount = orderMapper.sumAmountByTimeRange(startTime, endTime);
        
        OrderStatisticsVO statistics = new OrderStatisticsVO();
        // 暂时使用默认值，后续需要实现具体的统计逻辑
        statistics.setTotalOrderCount(0);
        statistics.setTotalSalesAmount(BigDecimal.ZERO);
        
        return statistics;
    }

    public Boolean existsByOrderNoAndUserId(String orderNo, Long userId) {
        if (StrUtil.isBlank(orderNo) || userId == null || userId <= 0) {
            return false;
        }
        
        return orderMapper.existsByOrderNoAndUserId(orderNo, userId);
    }

    @Override
    public List<OrderVO> getRecentOrdersByUserId(Long userId, Integer limit) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户ID无效");
        }
        
        List<Order> orders = orderMapper.selectRecentOrdersByUserId(userId, limit);
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }

    @Override
    public List<OrderVO> getOrdersByProductId(Long productId) {
        if (productId == null || productId <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "商品ID无效");
        }
        
        List<Order> orders = orderMapper.selectOrdersByProductId(productId);
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }

    /**
     * 验证订单创建参数
     */
    private void validateOrderCreateDTO(OrderCreateDTO createDTO) {
        if (createDTO == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单创建参数不能为空");
        }
        
        if (createDTO.getUserId() == null || createDTO.getUserId() <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户ID无效");
        }
        
        if (CollectionUtils.isEmpty(createDTO.getOrderItems())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单商品不能为空");
        }
        
        if (StrUtil.isBlank(createDTO.getReceiverName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "收货人姓名不能为空");
        }
        
        if (StrUtil.isBlank(createDTO.getReceiverPhone())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "收货人电话不能为空");
        }
        
        if (StrUtil.isBlank(createDTO.getReceiverAddress())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "收货地址不能为空");
        }
    }

    /**
     * 验证购物车项
     */
    private List<Cart> validateCartItems(Long userId, List<Long> cartIds) {
        // 注意：这里需要根据实际业务逻辑调整，暂时注释
        // List<Cart> cartItems = cartMapper.selectByIds(cartIds);
        List<Cart> cartItems = new ArrayList<>();
        
        if (CollectionUtils.isEmpty(cartItems)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND, "购物车项不存在");
        }
        
        if (cartItems.size() != cartIds.size()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "部分购物车项不存在");
        }
        
        // 验证购物车项是否属于当前用户
        for (Cart cart : cartItems) {
            if (!cart.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "购物车项不属于当前用户");
            }
        }
        
        return cartItems;
    }

    /**
     * 构建订单对象
     */
    private Order buildOrder(OrderCreateDTO createDTO) {
        Order order = new Order();
        order.setOrderNo(idGenerator.generateOrderNo());
        order.setUserId(createDTO.getUserId());
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());
        order.setReceiverName(createDTO.getReceiverName());
        order.setReceiverPhone(createDTO.getReceiverPhone());
        order.setReceiverAddress(createDTO.getReceiverAddress());
        order.setUserRemark(createDTO.getUserRemark());
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        
        return order;
    }




    /**
     * 转换为订单VO
     */
    private OrderVO convertToOrderVO(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderVO orderVO = new OrderVO();
        orderVO.setId(order.getId());
        orderVO.setOrderNo(order.getOrderNo());
        orderVO.setUserId(order.getUserId());
        orderVO.setStatus(order.getStatus());
        orderVO.setTotalAmount(BigDecimal.valueOf(order.getActualAmount()).divide(BigDecimal.valueOf(100)));
        orderVO.setPayAmount(BigDecimal.valueOf(order.getActualAmount()).divide(BigDecimal.valueOf(100)));
        orderVO.setPaymentMethod(order.getPaymentMethod());
        orderVO.setPaymentTime(order.getPaymentTime());
        orderVO.setTrackingNumber(order.getLogisticsNo());
        orderVO.setShipTime(order.getShipTime());
        orderVO.setReceiverName(order.getReceiverName());
        orderVO.setReceiverPhone(order.getReceiverPhone());
        orderVO.setReceiverAddress(order.getReceiverAddress());
        orderVO.setUserRemark(order.getUserRemark());
        orderVO.setCreateTime(order.getCreatedTime());
        
        return orderVO;
    }
    
    /**
     * 转换为订单详情VO
     */
    private OrderDetailVO convertToOrderDetailVO(Order order, List<OrderItem> orderItems) {
        if (order == null) {
            return null;
        }
        
        OrderDetailVO orderDetailVO = new OrderDetailVO();
        orderDetailVO.setId(order.getId());
        orderDetailVO.setOrderNo(order.getOrderNo());
        orderDetailVO.setUserId(order.getUserId());
        orderDetailVO.setStatus(order.getStatus());
        orderDetailVO.setTotalAmount(BigDecimal.valueOf(order.getActualAmount()).divide(BigDecimal.valueOf(100)));
        orderDetailVO.setActualAmount(BigDecimal.valueOf(order.getActualAmount()).divide(BigDecimal.valueOf(100)));
        orderDetailVO.setPaymentMethod(order.getPaymentMethod());
        orderDetailVO.setPaymentTime(order.getPaymentTime());
        orderDetailVO.setTrackingNumber(order.getLogisticsNo());
        orderDetailVO.setShipTime(order.getShipTime());
        orderDetailVO.setReceiverName(order.getReceiverName());
        orderDetailVO.setReceiverPhone(order.getReceiverPhone());
        orderDetailVO.setReceiverAddress(order.getReceiverAddress());
        orderDetailVO.setUserRemark(order.getUserRemark());
        orderDetailVO.setCreateTime(order.getCreatedTime());
        
        // TODO: 转换订单项为VO
        // orderDetailVO.setOrderItems(convertToOrderItemVOs(orderItems));
        
        return orderDetailVO;
    }
    
    @Override
    public BigDecimal calculateOrderAmount(OrderCreateDTO orderCreateDTO) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderCreateDTO.OrderItemCreateDTO item : orderCreateDTO.getOrderItems()) {
            BigDecimal itemAmount = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }
        
        // 暂时不考虑运费和优惠金额，因为OrderCreateDTO中没有这些字段
        // TODO: 后续需要在OrderCreateDTO中添加shippingFee和discountAmount字段
        
        return totalAmount;
    }
    
    @Override
    public String generateOrderNo() {
        return idGenerator.generateOrderNo();
    }
}