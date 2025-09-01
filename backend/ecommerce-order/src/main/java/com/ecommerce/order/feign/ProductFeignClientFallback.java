package com.ecommerce.order.feign;

import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.ProductVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 商品服务Feign客户端降级处理
 * 当商品服务不可用时提供默认实现
 *
 * @author ecommerce
 * @since 2024-01-20
 */
@Component
public class ProductFeignClientFallback implements ProductFeignClient {

    private static final Logger log = LoggerFactory.getLogger(ProductFeignClientFallback.class);

    @Override
    public Result<ProductVO> getProductById(Long productId) {
        log.error("调用商品服务获取商品详情失败，商品ID: {}", productId);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<List<ProductVO>> getProductsByIds(List<Long> productIds) {
        log.error("调用商品服务批量获取商品详情失败，商品ID列表: {}", productIds);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Boolean> checkStock(Long productId, Integer quantity) {
        log.error("调用商品服务检查库存失败，商品ID: {}, 数量: {}", productId, quantity);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Map<Long, Boolean>> batchCheckStock(Map<Long, Integer> stockCheckMap) {
        log.error("调用商品服务批量检查库存失败，检查项数量: {}", stockCheckMap.size());
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Boolean> deductStock(Long productId, Integer quantity) {
        log.error("调用商品服务扣减库存失败，商品ID: {}, 数量: {}", productId, quantity);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Map<Long, Boolean>> batchDeductStock(Map<Long, Integer> stockDeductMap) {
        log.error("调用商品服务批量扣减库存失败，扣减项数量: {}", stockDeductMap.size());
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Boolean> restoreStock(Long productId, Integer quantity) {
        log.error("调用商品服务恢复库存失败，商品ID: {}, 数量: {}", productId, quantity);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Map<Long, Boolean>> batchRestoreStock(Map<Long, Integer> stockRestoreMap) {
        log.error("调用商品服务批量恢复库存失败，恢复项数量: {}", stockRestoreMap.size());
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Boolean> updateProductSales(Long productId, Long salesIncrement) {
        log.error("调用商品服务更新销量失败，商品ID: {}, 销量增量: {}", productId, salesIncrement);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Map<Long, Boolean>> batchUpdateProductSales(Map<Long, Long> salesUpdateMap) {
        log.error("调用商品服务批量更新销量失败，更新项数量: {}", salesUpdateMap.size());
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<BigDecimal> getProductPrice(Long productId) {
        log.error("调用商品服务获取商品价格失败，商品ID: {}", productId);
        return Result.error("商品服务暂时不可用");
    }

    @Override
    public Result<Map<Long, BigDecimal>> getProductPrices(List<Long> productIds) {
        log.error("调用商品服务批量获取商品价格失败，商品ID列表: {}", productIds);
        return Result.error("商品服务暂时不可用");
    }
}