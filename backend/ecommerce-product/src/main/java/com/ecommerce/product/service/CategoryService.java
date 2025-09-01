package com.ecommerce.product.service;

import com.ecommerce.product.domain.dto.CategoryCreateDTO;
import com.ecommerce.product.domain.dto.CategoryUpdateDTO;
import com.ecommerce.product.domain.vo.CategoryTreeVO;
import com.ecommerce.product.domain.vo.CategoryVO;

import java.util.List;

/**
 * 分类服务接口
 * 提供分类管理的核心业务功能
 */
public interface CategoryService {
    
    /**
     * 创建分类
     * @param createDTO 分类创建信息
     * @return 分类ID
     */
    Long createCategory(CategoryCreateDTO createDTO);
    
    /**
     * 更新分类信息
     * @param categoryId 分类ID
     * @param updateDTO 分类更新信息
     * @return 是否成功
     */
    Boolean updateCategory(Long categoryId, CategoryUpdateDTO updateDTO);
    
    /**
     * 删除分类（逻辑删除）
     * @param categoryId 分类ID
     * @return 是否成功
     */
    Boolean deleteCategory(Long categoryId);
    
    /**
     * 批量删除分类
     * @param categoryIds 分类ID列表
     * @return 是否成功
     */
    Boolean batchDeleteCategories(List<Long> categoryIds);
    
    /**
     * 根据ID获取分类详情
     * @param categoryId 分类ID
     * @return 分类详情
     */
    CategoryVO getCategoryDetail(Long categoryId);
    
    /**
     * 获取所有分类列表
     * @param status 分类状态（可选）
     * @return 分类列表
     */
    List<CategoryVO> getAllCategories(Integer status);
    
    /**
     * 获取分类树形结构
     * @param status 分类状态（可选）
     * @return 分类树
     */
    List<CategoryTreeVO> getCategoryTree(Integer status);
    
    /**
     * 根据父分类ID获取子分类列表
     * @param parentId 父分类ID
     * @param status 分类状态（可选）
     * @return 子分类列表
     */
    List<CategoryVO> getCategoriesByParent(Long parentId, Integer status);
    
    /**
     * 根据层级获取分类列表
     * @param level 分类层级
     * @param status 分类状态（可选）
     * @return 分类列表
     */
    List<CategoryVO> getCategoriesByLevel(Integer level, Integer status);
    
    /**
     * 获取根分类列表（一级分类）
     * @param status 分类状态（可选）
     * @return 根分类列表
     */
    List<CategoryVO> getRootCategories(Integer status);
    
    /**
     * 获取分类路径（从根到当前分类）
     * @param categoryId 分类ID
     * @return 分类路径列表
     */
    List<CategoryVO> getCategoryPath(Long categoryId);
    
    /**
     * 获取分类的所有祖先分类
     * @param categoryId 分类ID
     * @return 祖先分类列表
     */
    List<CategoryVO> getAncestorCategories(Long categoryId);
    
    /**
     * 获取分类的所有后代分类
     * @param categoryId 分类ID
     * @return 后代分类列表
     */
    List<CategoryVO> getDescendantCategories(Long categoryId);
    
    /**
     * 更新分类状态
     * @param categoryId 分类ID
     * @param status 新状态（1-启用，0-禁用）
     * @return 是否成功
     */
    Boolean updateCategoryStatus(Long categoryId, Integer status);
    
    /**
     * 批量更新分类状态
     * @param categoryIds 分类ID列表
     * @param status 新状态
     * @return 是否成功
     */
    Boolean batchUpdateCategoryStatus(List<Long> categoryIds, Integer status);
    
    /**
     * 更新分类排序
     * @param categoryId 分类ID
     * @param sortOrder 排序值
     * @return 是否成功
     */
    Boolean updateCategorySortOrder(Long categoryId, Integer sortOrder);
    
    /**
     * 批量更新分类排序
     * @param sortUpdates 排序更新列表
     * @return 是否成功
     */
    Boolean batchUpdateCategorySortOrder(List<CategorySortUpdateDTO> sortUpdates);
    
    /**
     * 移动分类到新的父分类下
     * @param categoryId 分类ID
     * @param newParentId 新父分类ID
     * @return 是否成功
     */
    Boolean moveCategory(Long categoryId, Long newParentId);
    
    /**
     * 检查分类名称是否可用（同级别下）
     * @param name 分类名称
     * @param parentId 父分类ID
     * @param excludeId 排除的分类ID（用于更新时检查）
     * @return 是否可用
     */
    Boolean checkCategoryNameAvailable(String name, Long parentId, Long excludeId);
    
    /**
     * 检查分类是否可以删除（没有子分类和商品）
     * @param categoryId 分类ID
     * @return 是否可以删除
     */
    Boolean checkCategoryCanDelete(Long categoryId);
    
    /**
     * 获取热门分类列表（根据商品数量排序）
     * @param limit 限制数量
     * @return 热门分类列表
     */
    List<CategoryVO> getHotCategories(Integer limit);
    
    /**
     * 搜索分类
     * @param keyword 搜索关键词
     * @param status 分类状态（可选）
     * @return 分类列表
     */
    List<CategoryVO> searchCategories(String keyword, Integer status);
    
    /**
     * 获取分类统计信息
     * @param categoryId 分类ID
     * @return 统计信息
     */
    CategoryStatisticsVO getCategoryStatistics(Long categoryId);
    
    /**
     * 分类排序更新DTO
     */
    class CategorySortUpdateDTO {
        private Long categoryId;
        private Integer sortOrder;
        
        public CategorySortUpdateDTO() {}
        
        public CategorySortUpdateDTO(Long categoryId, Integer sortOrder) {
            this.categoryId = categoryId;
            this.sortOrder = sortOrder;
        }
        
        public Long getCategoryId() {
            return categoryId;
        }
        
        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }
        
        public Integer getSortOrder() {
            return sortOrder;
        }
        
        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }
    }
    
    /**
     * 分类统计信息VO
     */
    class CategoryStatisticsVO {
        private Long categoryId;
        private String categoryName;
        private Integer productCount;
        private Integer childrenCount;
        private Integer level;
        
        public CategoryStatisticsVO() {}
        
        public CategoryStatisticsVO(Long categoryId, String categoryName, Integer productCount, 
                                   Integer childrenCount, Integer level) {
            this.categoryId = categoryId;
            this.categoryName = categoryName;
            this.productCount = productCount;
            this.childrenCount = childrenCount;
            this.level = level;
        }
        
        public Long getCategoryId() {
            return categoryId;
        }
        
        public void setCategoryId(Long categoryId) {
            this.categoryId = categoryId;
        }
        
        public String getCategoryName() {
            return categoryName;
        }
        
        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }
        
        public Integer getProductCount() {
            return productCount;
        }
        
        public void setProductCount(Integer productCount) {
            this.productCount = productCount;
        }
        
        public Integer getChildrenCount() {
            return childrenCount;
        }
        
        public void setChildrenCount(Integer childrenCount) {
            this.childrenCount = childrenCount;
        }
        
        public Integer getLevel() {
            return level;
        }
        
        public void setLevel(Integer level) {
            this.level = level;
        }
    }
}