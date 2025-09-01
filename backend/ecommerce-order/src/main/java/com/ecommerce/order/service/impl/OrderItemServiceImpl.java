package com.ecommerce.order.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.order.domain.dto.OrderItemCreateDTO;
import com.ecommerce.order.domain.dto.OrderItemUpdateDTO;
import com.ecommerce.order.domain.entity.OrderItem;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.enums.ErrorCode;
import com.ecommerce.order.domain.vo.OrderItemStatisticsVO;
import com.ecommerce.order.domain.vo.OrderItemVO;
import com.ecommerce.product.domain.vo.ProductSalesVO;
import com.ecommerce.order.mapper.OrderItemMapper;
import com.ecommerce.order.service.OrderItemService;
import com.ecommerce.order.feign.ProductFeignClient;
import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 订单项服务实现类
 * 实现订单项管理的所有业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {
    

    
    private final OrderItemMapper orderItemMapper;
    private final ProductFeignClient productFeignClient;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createOrderItem(OrderItemCreateDTO orderItemCreateDTO) {
        log.info("创建订单项，订单ID: {}, 商品ID: {}", orderItemCreateDTO.getOrderId(), orderItemCreateDTO.getProductId());
        
        // 验证订单项信息
        if (!validateOrderItemInfo(orderItemCreateDTO)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "订单项信息验证失败");
        }
        
        OrderItem orderItem = new OrderItem();
        BeanUtils.copyProperties(orderItemCreateDTO, orderItem);
        orderItem.setCreatedTime(LocalDateTime.now());
        
        return orderItemMapper.insert(orderItem) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCreateOrderItems(List<OrderItemCreateDTO> orderItemCreateDTOs) {
        if (CollUtil.isEmpty(orderItemCreateDTOs)) {
            return true;
        }
        
        List<OrderItem> orderItems = orderItemCreateDTOs.stream()
                .map(dto -> {
                    if (!validateOrderItemInfo(dto)) {
                        throw new BusinessException(ErrorCode.PARAM_ERROR, "订单项信息验证失败");
                    }
                    
                    OrderItem orderItem = new OrderItem();
                    BeanUtils.copyProperties(dto, orderItem);
                    orderItem.setCreatedTime(LocalDateTime.now());
                    return orderItem;
                })
                .collect(Collectors.toList());
        
        return orderItemMapper.batchInsert(orderItems) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderItem(Long orderItemId, OrderItemUpdateDTO orderItemUpdateDTO) {
        OrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "订单项不存在");
        }
        
        BeanUtils.copyProperties(orderItemUpdateDTO, orderItem);
        orderItem.setUpdatedTime(LocalDateTime.now());
        
        return orderItemMapper.updateById(orderItem) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateOrderItems(List<OrderItemUpdateDTO> orderItemUpdateDTOs) {
        if (CollUtil.isEmpty(orderItemUpdateDTOs)) {
            return true;
        }
        
        for (OrderItemUpdateDTO dto : orderItemUpdateDTOs) {
            if (!updateOrderItem(dto.getOrderItemId(), dto)) {
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrderItem(Long orderItemId) {
        return orderItemMapper.deleteById(orderItemId) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteOrderItems(List<Long> orderItemIds) {
        if (CollUtil.isEmpty(orderItemIds)) {
            return true;
        }
        
        return orderItemMapper.deleteBatchIds(orderItemIds) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrderItemsByOrderId(Long orderId) {
        return orderItemMapper.deleteByOrderId(orderId) > 0;
    }
    
    @Override
    public OrderItemVO getOrderItemById(Long orderItemId) {
        OrderItem orderItem = orderItemMapper.selectById(orderItemId);
        if (orderItem == null) {
            return null;
        }
        
        return convertToOrderItemVO(orderItem);
    }
    
    @Override
    public List<OrderItemVO> getOrderItemsByOrderId(Long orderId) {
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        return orderItems.stream()
                .map(this::convertToOrderItemVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<OrderItemVO> getOrderItemsByProductId(Long productId) {
        List<OrderItem> orderItems = orderItemMapper.selectByProductId(productId);
        return orderItems.stream()
                .map(this::convertToOrderItemVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<OrderItemVO> getOrderItemsByUserId(Long userId) {
        List<OrderItem> orderItems = orderItemMapper.selectByUserId(userId);
        return orderItems.stream()
                .map(this::convertToOrderItemVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Long countOrderItems(Long orderId, Long productId, Long userId) {
        return orderItemMapper.countByOrderId(orderId);
    }
    
    @Override
    public Long countProductSales(Long productId) {
        return orderItemMapper.countProductSales(productId);
    }
    
    @Override
    public BigDecimal sumProductSalesAmount(Long productId) {
        Long amount = orderItemMapper.sumProductSalesAmount(productId);
        return amount != null ? BigDecimal.valueOf(amount) : BigDecimal.ZERO;
    }
    
    @Override
    public List<ProductSalesVO> getHotSellingProducts(Integer limit) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(30); // 最近30天
        
        return orderItemMapper.selectHotSellingProducts(startTime, endTime, limit);
    }
    
    @Override
    public List<OrderItemVO> getUserPurchasedProducts(Long userId) {
        List<OrderItem> orderItems = orderItemMapper.selectUserPurchasedProducts(userId);
        return orderItems.stream()
                .map(this::convertToOrderItemVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean checkUserPurchasedProduct(Long userId, Long productId) {
        return orderItemMapper.existsByUserIdAndProductId(userId, productId);
    }
    
    @Override
    public Long countProductBuyers(Long productId) {
        return orderItemMapper.countProductBuyers(productId);
    }
    
    @Override
    public Long countOrderItemsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return orderItemMapper.countByTimeRange(startTime, endTime);
    }
    
    @Override
    public BigDecimal sumOrderItemAmountByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        BigDecimal amount = orderItemMapper.sumAmountByTimeRange(startTime, endTime);
        return amount != null ? amount : BigDecimal.ZERO;
    }
    
    @Override
    public List<OrderItemVO> getUserRecentPurchases(Long userId, Integer limit) {
        List<OrderItem> orderItems = orderItemMapper.selectUserRecentPurchases(userId, limit);
        return orderItems.stream()
                .map(this::convertToOrderItemVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public OrderItemStatisticsVO getOrderItemStatistics() {
        OrderItemStatisticsVO statistics = new OrderItemStatisticsVO();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        LocalDateTime startOfMonth = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
        
        // 统计今日订单项数据
        Long todayCount = countOrderItemsByTimeRange(startOfDay, endOfDay);
        BigDecimal todayAmount = sumOrderItemAmountByTimeRange(startOfDay, endOfDay);
        
        // 统计本月订单项数据
        Long monthCount = countOrderItemsByTimeRange(startOfMonth, now);
        BigDecimal monthAmount = sumOrderItemAmountByTimeRange(startOfMonth, now);
        
        statistics.setTodayCount(todayCount);
        statistics.setTodayAmount(todayAmount);
        statistics.setMonthCount(monthCount);
        statistics.setMonthAmount(monthAmount);
        
        return statistics;
    }
    
    @Override
    public boolean checkOrderItemExists(Long orderItemId) {
        return orderItemMapper.selectById(orderItemId) != null;
    }
    
    @Override
    public boolean checkOrderItemExistsByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        wrapper.last("LIMIT 1");
        
        return orderItemMapper.selectOne(wrapper) != null;
    }
    
    @Override
    public BigDecimal calculateOrderItemTotalAmount(Long orderId) {
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        
        return orderItems.stream()
                .map(item -> BigDecimal.valueOf(item.getPrice()).multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
    }
    
    @Override
    public boolean validateOrderItemInfo(OrderItemCreateDTO orderItemCreateDTO) {
        if (orderItemCreateDTO == null) {
            return false;
        }
        
        if (orderItemCreateDTO.getOrderId() == null || orderItemCreateDTO.getOrderId() <= 0) {
            return false;
        }
        
        if (orderItemCreateDTO.getProductId() == null || orderItemCreateDTO.getProductId() <= 0) {
            return false;
        }
        
        if (orderItemCreateDTO.getQuantity() == null || orderItemCreateDTO.getQuantity() <= 0) {
            return false;
        }
        
        if (orderItemCreateDTO.getPrice() == null || orderItemCreateDTO.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProductSales(Long productId, Integer quantity) {
        log.info("更新商品销量，商品ID: {}, 数量: {}", productId, quantity);
        
        try {
            Result<Boolean> result = productFeignClient.updateProductSales(productId, quantity.longValue());
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("更新商品销量失败，商品ID: {}, 数量: {}", productId, quantity, e);
        }
        
        return false;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateProductSales(List<Long> productIds, List<Integer> quantities) {
        if (CollUtil.isEmpty(productIds) || CollUtil.isEmpty(quantities) || productIds.size() != quantities.size()) {
            return false;
        }
        
        try {
            // 构建销量更新映射
            Map<Long, Long> salesUpdateMap = IntStream.range(0, productIds.size())
                    .boxed()
                    .collect(Collectors.toMap(
                            i -> productIds.get(i),
                            i -> quantities.get(i).longValue()
                    ));
            
            Result<Map<Long, Boolean>> result = productFeignClient.batchUpdateProductSales(salesUpdateMap);
            if (result.isSuccess() && result.getData() != null) {
                // 检查是否所有商品都更新成功
                return result.getData().values().stream().allMatch(Boolean::booleanValue);
            }
        } catch (Exception e) {
            log.error("批量更新商品销量失败，商品数量: {}", productIds.size(), e);
        }
        
        return false;
    }
    
    /**
     * 转换为订单项VO
     */
    private OrderItemVO convertToOrderItemVO(OrderItem orderItem) {
        OrderItemVO orderItemVO = new OrderItemVO();
        BeanUtils.copyProperties(orderItem, orderItemVO);
        
        try {
            // 调用商品服务获取商品详细信息
            Result<ProductVO> result = productFeignClient.getProductById(orderItem.getProductId());
            if (result.isSuccess() && result.getData() != null) {
                ProductVO product = result.getData();
                orderItemVO.setProductName(product.getProductName());
                orderItemVO.setProductImage(product.getMainImage());
                orderItemVO.setProductDescription(product.getDetail());
            }
        } catch (Exception e) {
            log.error("获取商品信息失败，商品ID: {}", orderItem.getProductId(), e);
        }
        
        return orderItemVO;
    }
}