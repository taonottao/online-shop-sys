package com.ecommerce.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.product.domain.dto.*;
import com.ecommerce.product.service.ProductService.ProductStockUpdateDTO;
import com.ecommerce.product.domain.dto.ProductStatusUpdateDTO;
import com.ecommerce.product.service.ProductService.ProductStockVO;
import com.ecommerce.product.domain.vo.ProductDetailVO;
import com.ecommerce.product.domain.vo.ProductListVO;
import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.ProductVO;
import com.ecommerce.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 商品管理控制器
 * 提供商品相关的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Validated
@Tag(name = "商品管理", description = "商品相关接口")
public class ProductController {
    
    private final ProductService productService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建商品", description = "创建新的商品")
    public Result<Long> createProduct(@Valid @RequestBody ProductCreateDTO createDTO) {
        log.info("创建商品请求，商品名称：{}", createDTO.getName());
        Long productId = productService.createProduct(createDTO);
        return Result.success(productId);
    }
    
    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新商品信息", description = "更新指定商品的信息")
    public Result<Boolean> updateProduct(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId,
            @Valid @RequestBody ProductUpdateDTO updateDTO) {
        log.info("更新商品信息请求，商品ID：{}", productId);
        Boolean result = productService.updateProduct(productId, updateDTO);
        return Result.success(result);
    }
    
    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除商品", description = "删除指定商品（逻辑删除）")
    public Result<Boolean> deleteProduct(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId) {
        log.info("删除商品请求，商品ID：{}", productId);
        Boolean result = productService.deleteProduct(productId);
        return Result.success(result);
    }
    
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量删除商品", description = "批量删除指定商品（逻辑删除）")
    public Result<Boolean> batchDeleteProducts(@Valid @RequestBody BatchDeleteDTO deleteDTO) {
        log.info("批量删除商品请求，商品ID列表：{}", deleteDTO.getIds());
        Boolean result = productService.batchDeleteProducts(deleteDTO.getIds());
        return Result.success(result);
    }
    
    @GetMapping("/{productId}")
    @Operation(summary = "获取商品详情", description = "根据ID获取商品详细信息")
    public Result<ProductVO> getProductDetail(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId) {
        log.info("获取商品详情请求，商品ID：{}", productId);
        ProductVO productVO = productService.getProductDetail(productId);
        return Result.success(productVO);
    }
    
    @GetMapping("/page")
    @Operation(summary = "分页查询商品列表", description = "根据条件分页查询商品列表")
    public Result<IPage<ProductListVO>> getProductPage(@Valid ProductQueryDTO queryDTO) {
        log.info("分页查询商品列表请求，查询条件：{}", queryDTO);
        IPage<ProductListVO> page = productService.getProductPage(queryDTO);
        return Result.success(page);
    }
    
    @PutMapping("/{productId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新商品状态", description = "更新指定商品的状态")
    public Result<Boolean> updateProductStatus(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId,
            @Valid @RequestBody ProductStatusUpdateDTO statusUpdateDTO) {
        log.info("更新商品状态请求，商品ID：{}，新状态：{}", productId, statusUpdateDTO.getStatus());
        Boolean result = productService.updateProductStatus(productId, statusUpdateDTO.getStatus());
        return Result.success(result);
    }
    
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量更新商品状态", description = "批量更新商品状态")
    public Result<Boolean> batchUpdateProductStatus(@Valid @RequestBody BatchStatusUpdateDTO statusUpdateDTO) {
        log.info("批量更新商品状态请求，商品ID列表：{}，新状态：{}", 
                statusUpdateDTO.getIds(), statusUpdateDTO.getStatus());
        Boolean result = productService.batchUpdateProductStatus(statusUpdateDTO.getIds(), statusUpdateDTO.getStatus());
        return Result.success(result);
    }
    
    @PutMapping("/{productId}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新商品库存", description = "更新指定商品的库存")
    public Result<Boolean> updateProductStock(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId,
            @Valid @RequestBody ProductStockUpdateDTO stockUpdateDTO) {
        log.info("更新商品库存请求，商品ID：{}，新库存：{}", productId, stockUpdateDTO.getQuantity());
        Boolean result = productService.updateProductStock(productId, stockUpdateDTO.getQuantity());
        return Result.success(result);
    }
    
    @PutMapping("/batch/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量更新商品库存", description = "批量更新商品库存")
    public Result<Boolean> batchUpdateProductStock(@Valid @RequestBody @NotEmpty List<com.ecommerce.product.service.ProductService.ProductStockUpdateDTO> stockUpdates) {
        log.info("批量更新商品库存请求，更新数量：{}", stockUpdates.size());
        Boolean result = productService.batchUpdateProductStock(stockUpdates);
        return Result.success(result);
    }
    
    @PutMapping("/{productId}/sales")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新商品销量", description = "更新指定商品的销量")
    public Result<Boolean> updateProductSales(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId,
            @Valid @RequestBody ProductSalesUpdateDTO salesUpdateDTO) {
        log.info("更新商品销量请求，商品ID：{}，新销量：{}", productId, salesUpdateDTO.getSales());
        Boolean result = productService.updateProductSales(productId, salesUpdateDTO.getSales());
        return Result.success(result);
    }
    
    @GetMapping("/hot")
    @Operation(summary = "获取热销商品列表", description = "获取热销商品列表")
    public Result<List<com.ecommerce.product.domain.vo.ProductListVO>> getHotProducts(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取热销商品列表请求，限制数量：{}", limit);
        List<com.ecommerce.product.domain.vo.ProductListVO> products = productService.getHotProducts(limit);
        return Result.success(products);
    }
    
    @GetMapping("/recommend")
    @Operation(summary = "获取推荐商品列表", description = "获取推荐商品列表")
    public Result<List<com.ecommerce.product.domain.vo.ProductListVO>> getRecommendProducts(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取推荐商品列表请求，限制数量：{}", limit);
        List<com.ecommerce.product.domain.vo.ProductListVO> products = productService.getRecommendProducts(limit);
        return Result.success(products);
    }
    
    @GetMapping("/new")
    @Operation(summary = "获取新品商品列表", description = "获取新品商品列表")
    public Result<List<com.ecommerce.product.domain.vo.ProductListVO>> getNewProducts(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取新品商品列表请求，限制数量：{}", limit);
        List<com.ecommerce.product.domain.vo.ProductListVO> products = productService.getNewProducts(limit);
        return Result.success(products);
    }
    
    @PostMapping("/upload/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "上传商品图片", description = "上传商品图片")
    public Result<String> uploadProductImage(
            @Parameter(description = "图片文件") @RequestParam("file") MultipartFile file) {
        log.info("上传商品图片请求，文件名：{}", file.getOriginalFilename());
        String imageUrl = productService.uploadProductImage(file);
        return Result.success(imageUrl);
    }
    
    @PostMapping("/upload/images")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量上传商品图片", description = "批量上传商品图片")
    public Result<List<String>> batchUploadProductImages(
            @Parameter(description = "图片文件列表") @RequestParam("files") List<MultipartFile> files) {
        log.info("批量上传商品图片请求，文件数量：{}", files.size());
        List<String> imageUrls = productService.batchUploadProductImages(files);
        return Result.success(imageUrls);
    }
    
    @GetMapping("/check-name")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "检查商品名称是否可用", description = "检查商品名称是否可用")
    public Result<Boolean> checkProductNameAvailable(
            @Parameter(description = "商品名称") @RequestParam String name,
            @Parameter(description = "排除的商品ID") @RequestParam(required = false) Long excludeId) {
        log.info("检查商品名称是否可用请求，名称：{}，排除ID：{}", name, excludeId);
        Boolean available = productService.checkProductNameAvailable(name, excludeId);
        return Result.success(available);
    }
    
    @GetMapping("/{productId}/stock")
    @Operation(summary = "获取商品库存信息", description = "获取指定商品的库存信息")
    public Result<ProductStockVO> getProductStock(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId) {
        log.info("获取商品库存信息请求，商品ID：{}", productId);
        ProductStockVO stockVO = productService.getProductStock(productId);
        return Result.success(stockVO);
    }
    
    @PostMapping("/batch/stock/query")
    @Operation(summary = "批量获取商品库存信息", description = "批量获取商品库存信息")
    public Result<List<ProductStockVO>> batchGetProductStock(@Valid @RequestBody BatchQueryDTO queryDTO) {
        log.info("批量获取商品库存信息请求，商品ID列表：{}", queryDTO.getIds());
        List<ProductStockVO> stockVOs = productService.batchGetProductStock(queryDTO.getIds());
        return Result.success(stockVOs);
    }
    
    @GetMapping("/{productId}/stock/check")
    @Operation(summary = "检查商品库存是否充足", description = "检查商品库存是否充足")
    public Result<Boolean> checkProductStockSufficient(
            @Parameter(description = "商品ID") @PathVariable @NotNull Long productId,
            @Parameter(description = "需要数量") @RequestParam @NotNull Integer quantity) {
        log.info("检查商品库存是否充足请求，商品ID：{}，需要数量：{}", productId, quantity);
        Boolean sufficient = productService.checkProductStockSufficient(productId, quantity);
        return Result.success(sufficient);
    }
}