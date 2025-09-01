package com.ecommerce.product.controller;

import com.ecommerce.common.dto.*;
import com.ecommerce.product.domain.dto.*;
import com.ecommerce.product.domain.dto.CategoryStatusUpdateDTO;
import com.ecommerce.product.domain.dto.BatchStatusUpdateDTO;
import com.ecommerce.product.domain.dto.CategorySortUpdateDTO;
import com.ecommerce.product.domain.dto.CategoryMoveDTO;
import com.ecommerce.common.result.Result;
import com.ecommerce.product.domain.vo.CategoryVO;
import com.ecommerce.product.domain.vo.CategoryTreeVO;
import com.ecommerce.product.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 分类管理控制器
 * 提供分类相关的REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Validated
@Tag(name = "分类管理", description = "分类相关接口")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "创建分类", description = "创建新的分类")
    public Result<Long> createCategory(@Valid @RequestBody CategoryCreateDTO createDTO) {
        log.info("创建分类请求，分类名称：{}", createDTO.getName());
        Long categoryId = categoryService.createCategory(createDTO);
        return Result.success(categoryId);
    }
    
    @PutMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新分类信息", description = "更新指定分类的信息")
    public Result<Boolean> updateCategory(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId,
            @Valid @RequestBody CategoryUpdateDTO updateDTO) {
        log.info("更新分类信息请求，分类ID：{}", categoryId);
        Boolean result = categoryService.updateCategory(categoryId, updateDTO);
        return Result.success(result);
    }
    
    @DeleteMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除分类", description = "删除指定分类（逻辑删除）")
    public Result<Boolean> deleteCategory(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId) {
        log.info("删除分类请求，分类ID：{}", categoryId);
        Boolean result = categoryService.deleteCategory(categoryId);
        return Result.success(result);
    }
    
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量删除分类", description = "批量删除指定分类（逻辑删除）")
    public Result<Boolean> batchDeleteCategories(@Valid @RequestBody BatchDeleteDTO deleteDTO) {
        log.info("批量删除分类请求，分类ID列表：{}", deleteDTO.getIds());
        Boolean result = categoryService.batchDeleteCategories(deleteDTO.getIds());
        return Result.success(result);
    }
    
    @GetMapping("/{categoryId}")
    @Operation(summary = "获取分类详情", description = "根据ID获取分类详细信息")
    public Result<CategoryVO> getCategoryDetail(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId) {
        log.info("获取分类详情请求，分类ID：{}", categoryId);
        CategoryVO categoryVO = categoryService.getCategoryDetail(categoryId);
        return Result.success(categoryVO);
    }
    
    @GetMapping("/list")
    @Operation(summary = "获取所有分类列表", description = "获取所有分类列表")
    public Result<List<CategoryVO>> getAllCategories() {
        log.info("获取所有分类列表请求");
        List<CategoryVO> categories = categoryService.getAllCategories(null);
        return Result.success(categories);
    }
    
    @GetMapping("/tree")
    @Operation(summary = "获取分类树形结构", description = "获取分类树形结构")
    public Result<List<CategoryTreeVO>> getCategoryTree() {
        log.info("获取分类树形结构请求");
        List<CategoryTreeVO> categoryTree = categoryService.getCategoryTree(null);
        return Result.success(categoryTree);
    }
    
    @GetMapping("/children")
    @Operation(summary = "获取子分类列表", description = "根据父分类ID获取子分类列表")
    public Result<List<CategoryVO>> getChildCategories(
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId) {
        log.info("获取子分类列表请求，父分类ID：{}", parentId);
        List<CategoryVO> children = categoryService.getCategoriesByParent(parentId, null);
        return Result.success(children);
    }
    
    @GetMapping("/level/{level}")
    @Operation(summary = "根据层级获取分类列表", description = "根据层级获取分类列表")
    public Result<List<CategoryVO>> getCategoriesByLevel(
            @Parameter(description = "分类层级") @PathVariable @NotNull Integer level) {
        log.info("根据层级获取分类列表请求，层级：{}", level);
        List<CategoryVO> categories = categoryService.getCategoriesByLevel(level, null);
        return Result.success(categories);
    }
    
    @GetMapping("/root")
    @Operation(summary = "获取根分类列表", description = "获取根分类列表")
    public Result<List<CategoryVO>> getRootCategories() {
        log.info("获取根分类列表请求");
        List<CategoryVO> rootCategories = categoryService.getRootCategories(null);
        return Result.success(rootCategories);
    }
    
    @GetMapping("/{categoryId}/path")
    @Operation(summary = "获取分类路径", description = "获取指定分类的完整路径")
    public Result<List<CategoryVO>> getCategoryPath(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId) {
        log.info("获取分类路径请求，分类ID：{}", categoryId);
        List<CategoryVO> path = categoryService.getCategoryPath(categoryId);
        return Result.success(path);
    }
    
    @GetMapping("/{categoryId}/ancestors")
    @Operation(summary = "获取祖先分类", description = "获取指定分类的所有祖先分类")
    public Result<List<CategoryVO>> getAncestorCategories(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId) {
        log.info("获取祖先分类请求，分类ID：{}", categoryId);
        List<CategoryVO> ancestors = categoryService.getAncestorCategories(categoryId);
        return Result.success(ancestors);
    }
    
    @GetMapping("/{categoryId}/descendants")
    @Operation(summary = "获取后代分类", description = "获取指定分类的所有后代分类")
    public Result<List<CategoryVO>> getDescendantCategories(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId) {
        log.info("获取后代分类请求，分类ID：{}", categoryId);
        List<CategoryVO> descendants = categoryService.getDescendantCategories(categoryId);
        return Result.success(descendants);
    }
    
    @PutMapping("/{categoryId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新分类状态", description = "更新指定分类的状态")
    public Result<Boolean> updateCategoryStatus(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId,
            @Valid @RequestBody CategoryStatusUpdateDTO statusUpdateDTO) {
        log.info("更新分类状态请求，分类ID：{}，新状态：{}", categoryId, statusUpdateDTO.getStatus());
        Boolean result = categoryService.updateCategoryStatus(categoryId, statusUpdateDTO.getStatus());
        return Result.success(result);
    }
    
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量更新分类状态", description = "批量更新分类状态")
    public Result<Boolean> batchUpdateCategoryStatus(@Valid @RequestBody BatchStatusUpdateDTO statusUpdateDTO) {
        log.info("批量更新分类状态请求，分类ID列表：{}，新状态：{}", 
                statusUpdateDTO.getIds(), statusUpdateDTO.getStatus());
        Boolean result = categoryService.batchUpdateCategoryStatus(statusUpdateDTO.getIds(), statusUpdateDTO.getStatus());
        return Result.success(result);
    }
    
    @PutMapping("/{categoryId}/sort")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新分类排序", description = "更新指定分类的排序")
    public Result<Boolean> updateCategorySort(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId,
            @Valid @RequestBody CategorySortUpdateDTO sortUpdateDTO) {
        log.info("更新分类排序请求，分类ID：{}，新排序：{}", categoryId, sortUpdateDTO.getSort());
        Boolean result = categoryService.updateCategorySortOrder(categoryId, sortUpdateDTO.getSort());
        return Result.success(result);
    }
    
    @PutMapping("/batch/sort")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "批量更新分类排序", description = "批量更新分类排序")
    public Result<Boolean> batchUpdateCategorySort(@Valid @RequestBody List<CategoryService.CategorySortUpdateDTO> sortUpdates) {
        log.info("批量更新分类排序请求，更新数量：{}", sortUpdates.size());
        Boolean result = categoryService.batchUpdateCategorySortOrder(sortUpdates);
        return Result.success(result);
    }
    
    @PutMapping("/{categoryId}/move")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "移动分类", description = "移动分类到新的父分类下")
    public Result<Boolean> moveCategory(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId,
            @Valid @RequestBody CategoryMoveDTO moveDTO) {
        log.info("移动分类请求，分类ID：{}，新父分类ID：{}", categoryId, moveDTO.getTargetParentId());
        Boolean result = categoryService.moveCategory(categoryId, moveDTO.getTargetParentId());
        return Result.success(result);
    }
    
    @GetMapping("/check-name")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "检查分类名称是否可用", description = "检查分类名称是否可用")
    public Result<Boolean> checkCategoryNameAvailable(
            @Parameter(description = "分类名称") @RequestParam String name,
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId,
            @Parameter(description = "排除的分类ID") @RequestParam(required = false) Long excludeId) {
        log.info("检查分类名称是否可用请求，名称：{}，父分类ID：{}，排除ID：{}", name, parentId, excludeId);
        Boolean available = categoryService.checkCategoryNameAvailable(name, parentId, excludeId);
        return Result.success(available);
    }
    
    @GetMapping("/{categoryId}/deletable")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "检查分类是否可删除", description = "检查分类是否可删除")
    public Result<Boolean> checkCategoryDeletable(
            @Parameter(description = "分类ID") @PathVariable @NotNull Long categoryId) {
        log.info("检查分类是否可删除请求，分类ID：{}", categoryId);
        Boolean deletable = categoryService.checkCategoryCanDelete(categoryId);
        return Result.success(deletable);
    }
    
    @GetMapping("/hot")
    @Operation(summary = "获取热门分类", description = "获取热门分类列表")
    public Result<List<CategoryVO>> getHotCategories(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取热门分类请求，限制数量：{}", limit);
        List<CategoryVO> categories = categoryService.getHotCategories(limit);
        return Result.success(categories);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索分类", description = "根据关键词搜索分类")
    public Result<List<CategoryVO>> searchCategories(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        log.info("搜索分类请求，关键词：{}", keyword);
        List<CategoryVO> categories = categoryService.searchCategories(keyword, null);
        return Result.success(categories);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取分类统计信息", description = "获取分类统计信息")
    public Result<CategoryService.CategoryStatisticsVO> getCategoryStatistics() {
        log.info("获取分类统计信息请求");
        CategoryService.CategoryStatisticsVO statistics = categoryService.getCategoryStatistics(null);
        return Result.success(statistics);
    }
}