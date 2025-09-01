package com.ecommerce.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.product.domain.dto.*;
import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.BrandVO;
import com.ecommerce.product.service.BrandService;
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
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 品牌管理控制器
 * 提供品牌相关的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/brand")
@RequiredArgsConstructor
@Validated
@Tag(name = "品牌管理", description = "品牌相关接口")
public class BrandController {
    
    private final BrandService brandService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建品牌", description = "创建新的品牌")
    public Result<Long> createBrand(@Valid @RequestBody BrandCreateDTO createDTO) {
        log.info("创建品牌请求，品牌名称：{}", createDTO.getName());
        Long brandId = brandService.createBrand(createDTO);
        return Result.success(brandId);
    }
    
    @PutMapping("/{brandId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新品牌信息", description = "更新指定品牌的信息")
    public Result<Boolean> updateBrand(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId,
            @Valid @RequestBody BrandUpdateDTO updateDTO) {
        log.info("更新品牌信息请求，品牌ID：{}", brandId);
        Boolean result = brandService.updateBrand(brandId, updateDTO);
        return Result.success(result);
    }
    
    @DeleteMapping("/{brandId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除品牌", description = "删除指定品牌（逻辑删除）")
    public Result<Boolean> deleteBrand(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId) {
        log.info("删除品牌请求，品牌ID：{}", brandId);
        Boolean result = brandService.deleteBrand(brandId);
        return Result.success(result);
    }
    
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量删除品牌", description = "批量删除指定品牌（逻辑删除）")
    public Result<Boolean> batchDeleteBrands(@Valid @RequestBody BatchDeleteDTO deleteDTO) {
        log.info("批量删除品牌请求，品牌ID列表：{}", deleteDTO.getIds());
        Boolean result = brandService.batchDeleteBrands(deleteDTO.getIds());
        return Result.success(result);
    }
    
    @GetMapping("/{brandId}")
    @Operation(summary = "获取品牌详情", description = "根据ID获取品牌详细信息")
    public Result<BrandVO> getBrandDetail(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId) {
        log.info("获取品牌详情请求，品牌ID：{}", brandId);
        BrandVO brandVO = brandService.getBrandDetail(brandId);
        return Result.success(brandVO);
    }
    
    @GetMapping("/page")
    @Operation(summary = "分页查询品牌列表", description = "根据条件分页查询品牌列表")
    public Result<IPage<BrandVO>> getBrandPage(@Valid BrandQueryDTO queryDTO) {
        log.info("分页查询品牌列表请求，查询条件：{}", queryDTO);
        IPage<BrandVO> page = brandService.getBrandPage(queryDTO);
        return Result.success(page);
    }
    
    @GetMapping("/list")
    @Operation(summary = "获取所有品牌列表", description = "获取所有品牌列表")
    public Result<List<BrandVO>> getAllBrands(
            @Parameter(description = "品牌状态") @RequestParam(required = false) Integer status) {
        log.info("获取所有品牌列表请求，状态：{}", status);
        List<BrandVO> brands = brandService.getAllBrands(status);
        return Result.success(brands);
    }
    
    @GetMapping("/letter/{firstLetter}")
    @Operation(summary = "根据首字母获取品牌列表", description = "根据首字母获取品牌列表")
    public Result<List<BrandVO>> getBrandsByFirstLetter(
            @Parameter(description = "首字母") @PathVariable @NotNull String firstLetter,
            @Parameter(description = "品牌状态") @RequestParam(required = false) Integer status) {
        log.info("根据首字母获取品牌列表请求，首字母：{}，状态：{}", firstLetter, status);
        List<BrandVO> brands = brandService.getBrandsByFirstLetter(firstLetter, status);
        return Result.success(brands);
    }
    
    @GetMapping("/letters")
    @Operation(summary = "获取所有首字母列表", description = "获取所有首字母列表")
    public Result<List<String>> getAllFirstLetters() {
        log.info("获取所有首字母列表请求");
        List<String> letters = brandService.getAllFirstLetters();
        return Result.success(letters);
    }
    
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "根据分类获取品牌列表", description = "根据分类ID获取相关品牌列表")
    public Result<List<BrandVO>> getBrandsByCategory(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId,
            @Parameter(description = "限制数量") @RequestParam(required = false) Integer limit) {
        log.info("根据分类获取品牌列表请求，分类ID：{}，限制数量：{}", categoryId, limit);
        List<BrandVO> brands = brandService.getBrandsByCategory(categoryId, limit);
        return Result.success(brands);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索品牌", description = "根据关键词搜索品牌")
    public Result<List<BrandVO>> searchBrands(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "品牌状态") @RequestParam(required = false) Integer status) {
        log.info("搜索品牌请求，关键词：{}，状态：{}", keyword, status);
        List<BrandVO> brands = brandService.searchBrands(keyword, status);
        return Result.success(brands);
    }
    
    @PutMapping("/{brandId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新品牌状态", description = "更新指定品牌的状态")
    public Result<Boolean> updateBrandStatus(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId,
            @Valid @RequestBody BrandStatusUpdateDTO statusUpdateDTO) {
        log.info("更新品牌状态请求，品牌ID：{}，新状态：{}", brandId, statusUpdateDTO.getStatus());
        Boolean result = brandService.updateBrandStatus(brandId, statusUpdateDTO.getStatus());
        return Result.success(result);
    }
    
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量更新品牌状态", description = "批量更新品牌状态")
    public Result<Boolean> batchUpdateBrandStatus(@Valid @RequestBody BatchStatusUpdateDTO statusUpdateDTO) {
        log.info("批量更新品牌状态请求，品牌ID列表：{}，新状态：{}", 
                statusUpdateDTO.getIds(), statusUpdateDTO.getStatus());
        Boolean result = brandService.batchUpdateBrandStatus(statusUpdateDTO.getIds(), statusUpdateDTO.getStatus());
        return Result.success(result);
    }
    
    @PutMapping("/{brandId}/sort")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新品牌排序", description = "更新指定品牌的排序")
    public Result<Boolean> updateBrandSort(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId,
            @Valid @RequestBody BrandSortUpdateDTO sortUpdateDTO) {
        log.info("更新品牌排序请求，品牌ID：{}，新排序：{}", brandId, sortUpdateDTO.getSort());
        Boolean result = brandService.updateBrandSortOrder(brandId, sortUpdateDTO.getSort());
        return Result.success(result);
    }
    
    @PutMapping("/batch/sort")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量更新品牌排序", description = "批量更新品牌排序")
    public Result<Boolean> batchUpdateBrandSort(@Valid @RequestBody List<BrandService.BrandSortUpdateDTO> sortUpdates) {
        log.info("批量更新品牌排序请求，更新数量：{}", sortUpdates.size());
        Boolean result = brandService.batchUpdateBrandSortOrder(sortUpdates);
        return Result.success(result);
    }
    
    @GetMapping("/hot")
    @Operation(summary = "获取热门品牌列表", description = "获取热门品牌列表")
    public Result<List<BrandVO>> getHotBrands(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取热门品牌列表请求，限制数量：{}", limit);
        List<BrandVO> brands = brandService.getHotBrands(limit);
        return Result.success(brands);
    }
    
    @GetMapping("/recommend")
    @Operation(summary = "获取推荐品牌列表", description = "获取推荐品牌列表")
    public Result<List<BrandVO>> getRecommendBrands(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取推荐品牌列表请求，限制数量：{}", limit);
        List<BrandVO> brands = brandService.getRecommendBrands(limit);
        return Result.success(brands);
    }
    
    @PostMapping("/upload/logo")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "上传品牌Logo", description = "上传品牌Logo")
    public Result<String> uploadBrandLogo(
            @Parameter(description = "Logo文件") @RequestParam("file") MultipartFile file) {
        log.info("上传品牌Logo请求，文件名：{}", file.getOriginalFilename());
        String logoUrl = brandService.uploadBrandLogo(file);
        return Result.success(logoUrl);
    }
    
    @GetMapping("/check-name")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "检查品牌名称是否可用", description = "检查品牌名称是否可用")
    public Result<Boolean> checkBrandNameAvailable(
            @Parameter(description = "品牌名称") @RequestParam String name,
            @Parameter(description = "排除的品牌ID") @RequestParam(required = false) Long excludeId) {
        log.info("检查品牌名称是否可用请求，名称：{}，排除ID：{}", name, excludeId);
        Boolean available = brandService.checkBrandNameAvailable(name, excludeId);
        return Result.success(available);
    }
    
    @GetMapping("/{brandId}/deletable")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "检查品牌是否可删除", description = "检查品牌是否可删除")
    public Result<Boolean> checkBrandDeletable(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId) {
        log.info("检查品牌是否可删除请求，品牌ID：{}", brandId);
        Boolean deletable = brandService.checkBrandCanDelete(brandId);
        return Result.success(deletable);
    }
    
    @GetMapping("/statistics/{brandId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取品牌统计信息", description = "获取品牌统计信息")
    public Result<BrandService.BrandStatisticsVO> getBrandStatistics(
            @Parameter(description = "品牌ID") @PathVariable @NotNull Long brandId) {
        log.info("获取品牌统计信息请求，品牌ID：{}", brandId);
        BrandService.BrandStatisticsVO statistics = brandService.getBrandStatistics(brandId);
        return Result.success(statistics);
    }
    
    @GetMapping("/statistics/group")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取品牌分组统计", description = "获取品牌分组统计信息")
    public Result<List<BrandService.BrandGroupStatisticsVO>> getBrandGroupStatistics() {
        log.info("获取品牌分组统计请求");
        List<BrandService.BrandGroupStatisticsVO> statistics = brandService.getBrandGroupStatistics();
        return Result.success(statistics);
    }
}