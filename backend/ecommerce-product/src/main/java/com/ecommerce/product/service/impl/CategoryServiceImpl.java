package com.ecommerce.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.product.domain.dto.CategoryCreateDTO;
import com.ecommerce.product.domain.dto.CategoryUpdateDTO;
import com.ecommerce.product.domain.entity.Category;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.result.ResultCode;
import com.ecommerce.product.domain.vo.CategoryVO;
import com.ecommerce.product.domain.vo.CategoryTreeVO;
import com.ecommerce.product.mapper.CategoryMapper;
import com.ecommerce.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类服务实现类
 * 实现分类管理的所有业务逻辑
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    
    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);
    
    private final CategoryMapper categoryMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCategory(CategoryCreateDTO createDTO) {
        log.info("创建分类，分类名称：{}", createDTO.getName());
        
        // 检查分类名称是否已存在
        if (!checkCategoryNameAvailable(createDTO.getName(), createDTO.getParentId(), null)) {
            throw new BusinessException(ResultCode.CATEGORY_NAME_EXISTS);
        }
        
        // 转换为实体对象
        Category category = convertToEntity(createDTO);
        category.setCreatedTime(LocalDateTime.now());
        category.setUpdatedTime(LocalDateTime.now());
        
        // 设置层级
        if (createDTO.getParentId() != null && createDTO.getParentId() > 0) {
            Category parentCategory = getById(createDTO.getParentId());
            if (parentCategory == null) {
                throw new BusinessException(ResultCode.PARENT_CATEGORY_NOT_FOUND);
            }
            category.setLevel(parentCategory.getLevel() + 1);
        } else {
            category.setParentId(0L);
            category.setLevel(1);
        }
        
        // 保存分类
        if (!save(category)) {
            throw new BusinessException(ResultCode.CATEGORY_CREATE_FAILED);
        }
        
        log.info("分类创建成功，分类ID：{}", category.getId());
        return category.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateCategory(Long categoryId, CategoryUpdateDTO updateDTO) {
        log.info("更新分类信息，分类ID：{}", categoryId);
        
        // 检查分类是否存在
        Category existingCategory = getById(categoryId);
        if (existingCategory == null || existingCategory.getDeleted()) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        // 检查分类名称是否已存在（排除当前分类）
        if (StrUtil.isNotBlank(updateDTO.getName()) && 
            !checkCategoryNameAvailable(updateDTO.getName(), existingCategory.getParentId(), categoryId)) {
            throw new BusinessException(ResultCode.CATEGORY_NAME_EXISTS);
        }
        
        // 更新分类信息
        Category category = new Category();
        BeanUtil.copyProperties(updateDTO, category);
        category.setId(categoryId);
        category.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(category);
        if (result) {
            log.info("分类信息更新成功，分类ID：{}", categoryId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteCategory(Long categoryId) {
        log.info("删除分类，分类ID：{}", categoryId);
        
        // 检查分类是否存在
        Category category = getById(categoryId);
        if (category == null || category.getDeleted()) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        // 检查是否可以删除
        if (!checkCategoryCanDelete(categoryId)) {
            throw new BusinessException(ResultCode.CATEGORY_HAS_CHILDREN_OR_PRODUCTS);
        }
        
        // 逻辑删除
        category.setDeleted(true);
        category.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(category);
        if (result) {
            log.info("分类删除成功，分类ID：{}", categoryId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteCategories(List<Long> categoryIds) {
        log.info("批量删除分类，分类ID列表：{}", categoryIds);
        
        if (CollUtil.isEmpty(categoryIds)) {
            return true;
        }
        
        // 检查所有分类是否可以删除
        for (Long categoryId : categoryIds) {
            if (!checkCategoryCanDelete(categoryId)) {
                throw new BusinessException(ResultCode.CATEGORY_HAS_CHILDREN_OR_PRODUCTS);
            }
        }
        
        // 批量逻辑删除
        List<Category> categories = categoryIds.stream()
                .map(id -> {
                    Category category = new Category();
                    category.setId(id);
                    category.setDeleted(true);
                    category.setUpdatedTime(LocalDateTime.now());
                    return category;
                })
                .collect(Collectors.toList());
        
        boolean result = updateBatchById(categories);
        if (result) {
            log.info("批量删除分类成功，删除数量：{}", categoryIds.size());
        }
        return result;
    }
    
    @Override
    public CategoryVO getCategoryDetail(Long categoryId) {
        log.info("获取分类详情，分类ID：{}", categoryId);
        
        Category category = getById(categoryId);
        if (category == null || category.getDeleted()) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        return convertToVO(category);
    }
    
    @Override
    public List<CategoryVO> getAllCategories(Integer status) {
        log.info("获取所有分类列表，状态：{}", status);
        
        List<Category> categories = list();
        if (status != null) {
            categories = categories.stream()
                    .filter(category -> category.getStatus().equals(status))
                    .collect(Collectors.toList());
        }
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryTreeVO> getCategoryTree(Integer status) {
        log.info("获取分类树形结构，状态：{}", status);
        
        List<Category> allCategories = list();
        if (status != null) {
            allCategories = allCategories.stream()
                    .filter(category -> category.getStatus().equals(status))
                    .collect(Collectors.toList());
        }
        return buildCategoryTree(allCategories, 0L);
    }
    
    @Override
    public List<CategoryVO> getCategoriesByParent(Long parentId, Integer status) {
        log.info("获取子分类列表，父分类ID：{}，状态：{}", parentId, status);
        
        List<Category> categories = categoryMapper.selectByParentId(parentId, status);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryVO> getCategoriesByLevel(Integer level, Integer status) {
        log.info("根据层级获取分类列表，层级：{}，状态：{}", level, status);
        
        List<Category> categories = categoryMapper.selectByLevel(level, status);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryVO> getRootCategories(Integer status) {
        log.info("获取根分类列表，状态：{}", status);
        
        List<Category> categories = categoryMapper.selectRootCategories(status);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryVO> getCategoryPath(Long categoryId) {
        log.info("获取分类路径，分类ID：{}", categoryId);
        
        List<Long> ancestorIds = categoryMapper.selectAncestorIds(categoryId);
        ancestorIds.add(categoryId); // 添加当前分类
        
        List<Category> categories = listByIds(ancestorIds);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryVO> getAncestorCategories(Long categoryId) {
        log.info("获取祖先分类，分类ID：{}", categoryId);
        
        List<Long> ancestorIds = categoryMapper.selectAncestorIds(categoryId);
        if (CollUtil.isEmpty(ancestorIds)) {
            return CollUtil.newArrayList();
        }
        
        List<Category> categories = listByIds(ancestorIds);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryVO> getDescendantCategories(Long categoryId) {
        log.info("获取后代分类，分类ID：{}", categoryId);
        
        List<Long> descendantIds = categoryMapper.selectDescendantIds(categoryId);
        if (CollUtil.isEmpty(descendantIds)) {
            return CollUtil.newArrayList();
        }
        
        List<Category> categories = listByIds(descendantIds);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateCategoryStatus(Long categoryId, Integer status) {
        log.info("更新分类状态，分类ID：{}，新状态：{}", categoryId, status);
        
        // 检查分类是否存在
        Category category = getById(categoryId);
        if (category == null || category.getDeleted()) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        // 更新状态
        int result = categoryMapper.updateStatus(categoryId, status);
        boolean success = result > 0;
        
        if (success) {
            log.info("分类状态更新成功，分类ID：{}", categoryId);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateCategoryStatus(List<Long> categoryIds, Integer status) {
        log.info("批量更新分类状态，分类ID列表：{}，新状态：{}", categoryIds, status);
        
        if (CollUtil.isEmpty(categoryIds)) {
            return true;
        }
        
        int result = categoryMapper.batchUpdateStatus(categoryIds, status);
        boolean success = result > 0;
        
        if (success) {
            log.info("批量更新分类状态成功，更新数量：{}", result);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateCategorySortOrder(Long categoryId, Integer sortOrder) {
        log.info("更新分类排序，分类ID：{}，排序值：{}", categoryId, sortOrder);
        
        int result = categoryMapper.updateSortOrder(categoryId, sortOrder);
        boolean success = result > 0;
        
        if (success) {
            log.info("分类排序更新成功，分类ID：{}", categoryId);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateCategorySortOrder(List<CategoryService.CategorySortUpdateDTO> sortUpdates) {
        log.info("批量更新分类排序，更新数量：{}", sortUpdates.size());
        
        if (CollUtil.isEmpty(sortUpdates)) {
            return true;
        }
        
        int result = categoryMapper.batchUpdateSortOrder(sortUpdates);
        boolean success = result > 0;
        
        if (success) {
            log.info("批量更新分类排序成功，更新数量：{}", result);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean moveCategory(Long categoryId, Long newParentId) {
        log.info("移动分类，分类ID：{}，新父分类ID：{}", categoryId, newParentId);
        
        // 检查分类是否存在
        Category category = getById(categoryId);
        if (category == null || category.getDeleted()) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        // 检查新父分类是否存在（如果不是移动到根级别）
        if (newParentId != null && newParentId > 0) {
            Category newParentCategory = getById(newParentId);
            if (newParentCategory == null || newParentCategory.getDeleted()) {
                throw new BusinessException(ResultCode.PARENT_CATEGORY_NOT_FOUND);
            }
            
            // 检查是否会形成循环引用
            List<Long> descendantIds = categoryMapper.selectDescendantIds(categoryId);
            if (descendantIds.contains(newParentId)) {
                throw new BusinessException(ResultCode.CATEGORY_CIRCULAR_REFERENCE);
            }
            
            category.setParentId(newParentId);
            category.setLevel(newParentCategory.getLevel() + 1);
        } else {
            category.setParentId(0L);
            category.setLevel(1);
        }
        
        category.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(category);
        if (result) {
            log.info("分类移动成功，分类ID：{}", categoryId);
        }
        return result;
    }
    
    @Override
    public Boolean checkCategoryNameAvailable(String name, Long parentId, Long excludeId) {
        log.info("检查分类名称是否可用，名称：{}，父分类ID：{}，排除ID：{}", name, parentId, excludeId);
        
        return categoryMapper.countByNameAndParent(name, parentId, excludeId) == 0;
    }
    
    @Override
    public Boolean checkCategoryCanDelete(Long categoryId) {
        log.info("检查分类是否可以删除，分类ID：{}", categoryId);
        
        // 检查是否有子分类
        int childCount = categoryMapper.countChildren(categoryId);
        if (childCount > 0) {
            return false;
        }
        
        // 检查是否有关联商品（这里需要调用商品服务或者直接查询商品表）
        // 暂时返回true，实际项目中需要检查商品关联
        return true;
    }
    
    @Override
    public List<CategoryVO> getHotCategories(Integer limit) {
        log.info("获取热门分类列表，限制数量：{}", limit);
        
        // 这里可以根据商品数量、销量等指标来确定热门分类
        // 暂时返回根分类，实际项目中需要根据业务逻辑实现
        List<Category> categories = categoryMapper.selectRootCategories(1);
        return categories.stream()
                .limit(limit != null ? limit : 10)
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CategoryVO> searchCategories(String keyword, Integer status) {
        log.info("搜索分类，关键词：{}，状态：{}", keyword, status);
        
        if (StrUtil.isBlank(keyword)) {
            return CollUtil.newArrayList();
        }
        
        List<Category> categories = categoryMapper.searchByKeyword(keyword);
        return categories.stream()
                .filter(category -> status == null || status.equals(category.getStatus()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public CategoryService.CategoryStatisticsVO getCategoryStatistics(Long categoryId) {
        log.info("获取分类统计信息，分类ID：{}", categoryId);
        
        Category category = getById(categoryId);
        if (category == null || category.getDeleted()) {
            throw new BusinessException(ResultCode.CATEGORY_NOT_FOUND);
        }
        
        CategoryService.CategoryStatisticsVO statistics = new CategoryService.CategoryStatisticsVO();
        statistics.setCategoryId(categoryId);
        statistics.setCategoryName(category.getName());
        
        // 统计子分类数量
        int childCount = categoryMapper.countChildren(categoryId);
        statistics.setChildrenCount(childCount);
        
        // 统计商品数量（这里需要调用商品服务或者直接查询商品表）
        // 暂时设置为0，实际项目中需要实现
        statistics.setProductCount(0);
        statistics.setLevel(category.getLevel());
        
        return statistics;
    }
    
    /**
     * 构建分类树形结构
     */
    private List<CategoryTreeVO> buildCategoryTree(List<Category> allCategories, Long parentId) {
        return allCategories.stream()
                .filter(category -> parentId.equals(category.getParentId()))
                .map(category -> {
                    CategoryTreeVO vo = convertToTreeVO(category);
                    List<CategoryTreeVO> children = buildCategoryTree(allCategories, category.getId());
                    vo.setChildren(children);
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 转换创建DTO为实体对象
     */
    private Category convertToEntity(CategoryCreateDTO createDTO) {
        Category category = new Category();
        BeanUtil.copyProperties(createDTO, category);
        return category;
    }
    
    /**
     * 转换实体对象为VO
     */
    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtil.copyProperties(category, vo);
        return vo;
    }
    
    /**
     * 转换实体对象为树形VO
     */
    private CategoryTreeVO convertToTreeVO(Category category) {
        CategoryTreeVO vo = new CategoryTreeVO();
        BeanUtil.copyProperties(category, vo);
        return vo;
    }
}