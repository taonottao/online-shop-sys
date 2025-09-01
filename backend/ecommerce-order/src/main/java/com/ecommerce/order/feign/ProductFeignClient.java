package com.ecommerce.order.feign;

import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.ProductVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 商品服务Feign客户端
 * 用于调用商品服务的相关接口
 *
 * @author ecommerce
 * @since 2024-01-20
 */
@FeignClient(name = "ecommerce-product", fallback = ProductFeignClientFallback.class)
public interface ProductFeignClient {

    /**
     * 根据商品ID获取商品详情
     *
     * @param productId 商品ID
     * @return 商品详情
     */
    @GetMapping("/api/products/{productId}")
    Result<ProductVO> getProductById(@PathVariable("productId") Long productId);

    /**
     * 批量获取商品详情
     *
     * @param productIds 商品ID列表
     * @return 商品详情列表
     */
    @PostMapping("/api/products/batch")
    Result<List<ProductVO>> getProductsByIds(@RequestBody List<Long> productIds);

    /**
     * 检查商品库存
     *
     * @param productId 商品ID
     * @param quantity 需要的数量
     * @return 是否有足够库存
     */
    @GetMapping("/api/products/{productId}/stock/check")
    Result<Boolean> checkStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);

    /**
     * 批量检查商品库存
     *
     * @param stockCheckMap 商品ID和数量的映射
     * @return 库存检查结果
     */
    @PostMapping("/api/products/stock/batch-check")
    Result<Map<Long, Boolean>> batchCheckStock(@RequestBody Map<Long, Integer> stockCheckMap);

    /**
     * 扣减商品库存
     *
     * @param productId 商品ID
     * @param quantity 扣减数量
     * @return 是否扣减成功
     */
    @PostMapping("/api/products/{productId}/stock/deduct")
    Result<Boolean> deductStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);

    /**
     * 批量扣减商品库存
     *
     * @param stockDeductMap 商品ID和扣减数量的映射
     * @return 扣减结果
     */
    @PostMapping("/api/products/stock/batch-deduct")
    Result<Map<Long, Boolean>> batchDeductStock(@RequestBody Map<Long, Integer> stockDeductMap);

    /**
     * 恢复商品库存
     *
     * @param productId 商品ID
     * @param quantity 恢复数量
     * @return 是否恢复成功
     */
    @PostMapping("/api/products/{productId}/stock/restore")
    Result<Boolean> restoreStock(@PathVariable("productId") Long productId, @RequestParam("quantity") Integer quantity);

    /**
     * 批量恢复商品库存
     *
     * @param stockRestoreMap 商品ID和恢复数量的映射
     * @return 恢复结果
     */
    @PostMapping("/api/products/stock/batch-restore")
    Result<Map<Long, Boolean>> batchRestoreStock(@RequestBody Map<Long, Integer> stockRestoreMap);

    /**
     * 更新商品销量
     *
     * @param productId 商品ID
     * @param salesIncrement 销量增量
     * @return 是否更新成功
     */
    @PostMapping("/api/products/{productId}/sales/update")
    Result<Boolean> updateProductSales(@PathVariable("productId") Long productId, @RequestParam("salesIncrement") Long salesIncrement);

    /**
     * 批量更新商品销量
     *
     * @param salesUpdateMap 商品ID和销量增量的映射
     * @return 更新结果
     */
    @PostMapping("/api/products/sales/batch-update")
    Result<Map<Long, Boolean>> batchUpdateProductSales(@RequestBody Map<Long, Long> salesUpdateMap);

    /**
     * 获取商品当前价格
     *
     * @param productId 商品ID
     * @return 商品价格
     */
    @GetMapping("/api/products/{productId}/price")
    Result<java.math.BigDecimal> getProductPrice(@PathVariable("productId") Long productId);

    /**
     * 批量获取商品价格
     *
     * @param productIds 商品ID列表
     * @return 商品价格映射
     */
    @PostMapping("/api/products/price/batch")
    Result<Map<Long, java.math.BigDecimal>> getProductPrices(@RequestBody List<Long> productIds);
}