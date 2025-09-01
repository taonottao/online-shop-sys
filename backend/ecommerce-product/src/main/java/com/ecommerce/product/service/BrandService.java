package com.ecommerce.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.product.domain.dto.BrandCreateDTO;
import com.ecommerce.product.domain.dto.BrandQueryDTO;
import com.ecommerce.product.domain.dto.BrandUpdateDTO;
import com.ecommerce.product.domain.vo.BrandVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 品牌服务接口
 * 提供品牌管理的核心业务功能
 */
public interface BrandService {
    
    /**
     * 创建品牌
     * @param createDTO 品牌创建信息
     * @return 品牌ID
     */
    Long createBrand(BrandCreateDTO createDTO);
    
    /**
     * 更新品牌信息
     * @param brandId 品牌ID
     * @param updateDTO 品牌更新信息
     * @return 是否成功
     */
    Boolean updateBrand(Long brandId, BrandUpdateDTO updateDTO);
    
    /**
     * 删除品牌（逻辑删除）
     * @param brandId 品牌ID
     * @return 是否成功
     */
    Boolean deleteBrand(Long brandId);
    
    /**
     * 批量删除品牌
     * @param brandIds 品牌ID列表
     * @return 是否成功
     */
    Boolean batchDeleteBrands(List<Long> brandIds);
    
    /**
     * 根据ID获取品牌详情
     * @param brandId 品牌ID
     * @return 品牌详情
     */
    BrandVO getBrandDetail(Long brandId);
    
    /**
     * 分页查询品牌列表
     * @param queryDTO 查询条件
     * @return 品牌分页列表
     */
    IPage<BrandVO> getBrandPage(BrandQueryDTO queryDTO);
    
    /**
     * 获取所有品牌列表
     * @param status 品牌状态（可选）
     * @return 品牌列表
     */
    List<BrandVO> getAllBrands(Integer status);
    
    /**
     * 根据首字母获取品牌列表
     * @param firstLetter 首字母
     * @param status 品牌状态（可选）
     * @return 品牌列表
     */
    List<BrandVO> getBrandsByFirstLetter(String firstLetter, Integer status);
    
    /**
     * 获取所有首字母列表
     * @return 首字母列表
     */
    List<String> getAllFirstLetters();
    
    /**
     * 根据分类ID获取相关品牌列表
     * @param categoryId 分类ID
     * @param limit 限制数量
     * @return 品牌列表
     */
    List<BrandVO> getBrandsByCategory(Long categoryId, Integer limit);
    
    /**
     * 搜索品牌
     * @param keyword 搜索关键词
     * @param status 品牌状态（可选）
     * @return 品牌列表
     */
    List<BrandVO> searchBrands(String keyword, Integer status);
    
    /**
     * 更新品牌状态
     * @param brandId 品牌ID
     * @param status 新状态（1-启用，0-禁用）
     * @return 是否成功
     */
    Boolean updateBrandStatus(Long brandId, Integer status);
    
    /**
     * 批量更新品牌状态
     * @param brandIds 品牌ID列表
     * @param status 新状态
     * @return 是否成功
     */
    Boolean batchUpdateBrandStatus(List<Long> brandIds, Integer status);
    
    /**
     * 更新品牌排序
     * @param brandId 品牌ID
     * @param sortOrder 排序值
     * @return 是否成功
     */
    Boolean updateBrandSortOrder(Long brandId, Integer sortOrder);
    
    /**
     * 批量更新品牌排序
     * @param sortUpdates 排序更新列表
     * @return 是否成功
     */
    Boolean batchUpdateBrandSortOrder(List<BrandSortUpdateDTO> sortUpdates);
    
    /**
     * 获取热门品牌列表（根据商品数量排序）
     * @param limit 限制数量
     * @return 热门品牌列表
     */
    List<BrandVO> getHotBrands(Integer limit);
    
    /**
     * 获取推荐品牌列表
     * @param limit 限制数量
     * @return 推荐品牌列表
     */
    List<BrandVO> getRecommendBrands(Integer limit);
    
    /**
     * 上传品牌Logo
     * @param file Logo文件
     * @return Logo URL
     */
    String uploadBrandLogo(MultipartFile file);
    
    /**
     * 检查品牌名称是否可用
     * @param name 品牌名称
     * @param excludeId 排除的品牌ID（用于更新时检查）
     * @return 是否可用
     */
    Boolean checkBrandNameAvailable(String name, Long excludeId);
    
    /**
     * 检查品牌是否可以删除（没有关联商品）
     * @param brandId 品牌ID
     * @return 是否可以删除
     */
    Boolean checkBrandCanDelete(Long brandId);
    
    /**
     * 获取品牌统计信息
     * @param brandId 品牌ID
     * @return 统计信息
     */
    BrandStatisticsVO getBrandStatistics(Long brandId);
    
    /**
     * 获取品牌分组统计（按首字母分组）
     * @return 品牌分组统计
     */
    List<BrandGroupStatisticsVO> getBrandGroupStatistics();
    
    /**
     * 品牌排序更新DTO
     */
    class BrandSortUpdateDTO {
        private Long brandId;
        private Integer sortOrder;
        
        public BrandSortUpdateDTO() {}
        
        public BrandSortUpdateDTO(Long brandId, Integer sortOrder) {
            this.brandId = brandId;
            this.sortOrder = sortOrder;
        }
        
        public Long getBrandId() {
            return brandId;
        }
        
        public void setBrandId(Long brandId) {
            this.brandId = brandId;
        }
        
        public Integer getSortOrder() {
            return sortOrder;
        }
        
        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }
    }
    
    /**
     * 品牌统计信息VO
     */
    class BrandStatisticsVO {
        private Long brandId;
        private String brandName;
        private Integer productCount;
        private Integer salesCount;
        
        public BrandStatisticsVO() {}
        
        public BrandStatisticsVO(Long brandId, String brandName, Integer productCount, Integer salesCount) {
            this.brandId = brandId;
            this.brandName = brandName;
            this.productCount = productCount;
            this.salesCount = salesCount;
        }
        
        public Long getBrandId() {
            return brandId;
        }
        
        public void setBrandId(Long brandId) {
            this.brandId = brandId;
        }
        
        public String getBrandName() {
            return brandName;
        }
        
        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }
        
        public Integer getProductCount() {
            return productCount;
        }
        
        public void setProductCount(Integer productCount) {
            this.productCount = productCount;
        }
        
        public Integer getSalesCount() {
            return salesCount;
        }
        
        public void setSalesCount(Integer salesCount) {
            this.salesCount = salesCount;
        }
    }
    
    /**
     * 品牌分组统计VO
     */
    class BrandGroupStatisticsVO {
        private String firstLetter;
        private Integer brandCount;
        private List<BrandVO> brands;
        
        public BrandGroupStatisticsVO() {}
        
        public BrandGroupStatisticsVO(String firstLetter, Integer brandCount, List<BrandVO> brands) {
            this.firstLetter = firstLetter;
            this.brandCount = brandCount;
            this.brands = brands;
        }
        
        public String getFirstLetter() {
            return firstLetter;
        }
        
        public void setFirstLetter(String firstLetter) {
            this.firstLetter = firstLetter;
        }
        
        public Integer getBrandCount() {
            return brandCount;
        }
        
        public void setBrandCount(Integer brandCount) {
            this.brandCount = brandCount;
        }
        
        public List<BrandVO> getBrands() {
            return brands;
        }
        
        public void setBrands(List<BrandVO> brands) {
            this.brands = brands;
        }
    }
}