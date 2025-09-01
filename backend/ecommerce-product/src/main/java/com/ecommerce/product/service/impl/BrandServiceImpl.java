package com.ecommerce.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.product.domain.dto.BrandCreateDTO;
import com.ecommerce.product.domain.dto.BrandQueryDTO;
import com.ecommerce.product.domain.dto.BrandUpdateDTO;
import com.ecommerce.product.domain.entity.Brand;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.result.ResultCode;
import com.ecommerce.common.utils.FileUploadUtil;
import com.ecommerce.product.domain.vo.BrandVO;
import com.ecommerce.product.mapper.BrandMapper;
import com.ecommerce.product.service.BrandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 品牌服务实现类
 * 实现品牌管理的所有业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BrandServiceImpl extends ServiceImpl<BrandMapper, Brand> implements BrandService {
    
    private final BrandMapper brandMapper;
    private final FileUploadUtil fileUploadUtil;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBrand(BrandCreateDTO createDTO) {
        log.info("创建品牌，品牌名称：{}", createDTO.getName());
        
        // 检查品牌名称是否已存在
        if (!checkBrandNameAvailable(createDTO.getName(), null)) {
            throw new BusinessException(ResultCode.BRAND_NAME_EXISTS);
        }
        
        // 转换为实体对象
        Brand brand = convertToEntity(createDTO);
        brand.setCreatedTime(LocalDateTime.now());
        brand.setUpdatedTime(LocalDateTime.now());
        
        // 保存品牌
        if (!save(brand)) {
            throw new BusinessException(ResultCode.BRAND_CREATE_FAILED);
        }
        
        log.info("品牌创建成功，品牌ID：{}", brand.getId());
        return brand.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBrand(Long brandId, BrandUpdateDTO updateDTO) {
        log.info("更新品牌信息，品牌ID：{}", brandId);
        
        // 检查品牌是否存在
        Brand existingBrand = getById(brandId);
        if (existingBrand == null || existingBrand.getDeleted()) {
            throw new BusinessException(ResultCode.BRAND_NOT_FOUND);
        }
        
        // 检查品牌名称是否已存在（排除当前品牌）
        if (StrUtil.isNotBlank(updateDTO.getName()) && 
            !checkBrandNameAvailable(updateDTO.getName(), brandId)) {
            throw new BusinessException(ResultCode.BRAND_NAME_EXISTS);
        }
        
        // 更新品牌信息
        Brand brand = new Brand();
        BeanUtil.copyProperties(updateDTO, brand);
        brand.setId(brandId);
        brand.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(brand);
        if (result) {
            log.info("品牌信息更新成功，品牌ID：{}", brandId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteBrand(Long brandId) {
        log.info("删除品牌，品牌ID：{}", brandId);
        
        // 检查品牌是否存在
        Brand brand = getById(brandId);
        if (brand == null || brand.getDeleted()) {
            throw new BusinessException(ResultCode.BRAND_NOT_FOUND);
        }
        
        // 检查是否可以删除
        if (!checkBrandCanDelete(brandId)) {
            throw new BusinessException(ResultCode.BRAND_HAS_PRODUCTS);
        }
        
        // 逻辑删除
        brand.setDeleted(true);
        brand.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(brand);
        if (result) {
            log.info("品牌删除成功，品牌ID：{}", brandId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteBrands(List<Long> brandIds) {
        log.info("批量删除品牌，品牌ID列表：{}", brandIds);
        
        if (CollUtil.isEmpty(brandIds)) {
            return true;
        }
        
        // 检查所有品牌是否可以删除
        for (Long brandId : brandIds) {
            if (!checkBrandCanDelete(brandId)) {
                throw new BusinessException(ResultCode.BRAND_HAS_PRODUCTS);
            }
        }
        
        // 批量逻辑删除
        List<Brand> brands = brandIds.stream()
                .map(id -> {
                    Brand brand = new Brand();
                    brand.setId(id);
                    brand.setDeleted(true);
                    brand.setUpdatedTime(LocalDateTime.now());
                    return brand;
                })
                .collect(Collectors.toList());
        
        boolean result = updateBatchById(brands);
        if (result) {
            log.info("批量删除品牌成功，删除数量：{}", brandIds.size());
        }
        return result;
    }
    
    @Override
    public BrandVO getBrandDetail(Long brandId) {
        log.info("获取品牌详情，品牌ID：{}", brandId);
        
        Brand brand = getById(brandId);
        if (brand == null || brand.getDeleted()) {
            throw new BusinessException(ResultCode.BRAND_NOT_FOUND);
        }
        
        return convertToVO(brand);
    }
    
    @Override
    public IPage<BrandVO> getBrandPage(BrandQueryDTO queryDTO) {
        log.info("分页查询品牌列表，查询条件：{}", queryDTO);
        
        // 构建分页对象
        Page<Brand> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 执行分页查询
        IPage<Brand> brandPage = brandMapper.selectBrandPage(page, queryDTO);
        
        // 转换为VO
        IPage<BrandVO> result = new Page<>();
        BeanUtil.copyProperties(brandPage, result);
        result.setRecords(brandPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return result;
    }
    
    @Override
    public List<BrandVO> getAllBrands(Integer status) {
        log.info("获取所有品牌列表，状态：{}", status);
        
        List<Brand> brands = brandMapper.selectAllBrands(status);
        return brands.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BrandVO> getBrandsByFirstLetter(String firstLetter, Integer status) {
        log.info("根据首字母获取品牌列表，首字母：{}，状态：{}", firstLetter, status);
        
        List<Brand> brands = brandMapper.selectByFirstLetter(firstLetter, status);
        return brands.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<String> getAllFirstLetters() {
        log.info("获取所有首字母列表");
        
        return brandMapper.selectAllFirstLetters();
    }
    
    @Override
    public List<BrandVO> getBrandsByCategory(Long categoryId, Integer limit) {
        log.info("根据分类ID获取相关品牌列表，分类ID：{}，限制数量：{}", categoryId, limit);
        
        List<Brand> brands = brandMapper.selectBrandsByCategory(categoryId, limit);
        return brands.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BrandVO> searchBrands(String keyword, Integer status) {
        log.info("搜索品牌，关键词：{}，状态：{}", keyword, status);
        
        if (StrUtil.isBlank(keyword)) {
            return CollUtil.newArrayList();
        }
        
        List<Brand> brands = brandMapper.searchByKeyword(keyword, status);
        return brands.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBrandStatus(Long brandId, Integer status) {
        log.info("更新品牌状态，品牌ID：{}，新状态：{}", brandId, status);
        
        // 检查品牌是否存在
        Brand brand = getById(brandId);
        if (brand == null || brand.getDeleted()) {
            throw new BusinessException(ResultCode.BRAND_NOT_FOUND);
        }
        
        // 更新状态
        int result = brandMapper.updateStatus(brandId, status);
        boolean success = result > 0;
        
        if (success) {
            log.info("品牌状态更新成功，品牌ID：{}", brandId);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateBrandStatus(List<Long> brandIds, Integer status) {
        log.info("批量更新品牌状态，品牌ID列表：{}，新状态：{}", brandIds, status);
        
        if (CollUtil.isEmpty(brandIds)) {
            return true;
        }
        
        int result = brandMapper.batchUpdateStatus(brandIds, status);
        boolean success = result > 0;
        
        if (success) {
            log.info("批量更新品牌状态成功，更新数量：{}", result);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateBrandSortOrder(Long brandId, Integer sortOrder) {
        log.info("更新品牌排序，品牌ID：{}，排序值：{}", brandId, sortOrder);
        
        int result = brandMapper.updateSortOrder(brandId, sortOrder);
        boolean success = result > 0;
        
        if (success) {
            log.info("品牌排序更新成功，品牌ID：{}", brandId);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateBrandSortOrder(List<BrandSortUpdateDTO> sortUpdates) {
        log.info("批量更新品牌排序，更新数量：{}", sortUpdates.size());
        
        if (CollUtil.isEmpty(sortUpdates)) {
            return true;
        }
        
        int result = brandMapper.batchUpdateSortOrder(sortUpdates);
        boolean success = result > 0;
        
        if (success) {
            log.info("批量更新品牌排序成功，更新数量：{}", result);
        }
        return success;
    }
    
    @Override
    public List<BrandVO> getHotBrands(Integer limit) {
        log.info("获取热门品牌列表，限制数量：{}", limit);
        
        List<Brand> brands = brandMapper.selectHotBrands(limit);
        return brands.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BrandVO> getRecommendBrands(Integer limit) {
        log.info("获取推荐品牌列表，限制数量：{}", limit);
        
        List<Brand> brands = brandMapper.selectRecommendBrands(limit);
        return brands.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public String uploadBrandLogo(MultipartFile file) {
        log.info("上传品牌Logo，文件名：{}", file.getOriginalFilename());
        
        try {
            String logoUrl = fileUploadUtil.uploadImage(file, "brand");
            log.info("品牌Logo上传成功，Logo URL：{}", logoUrl);
            return logoUrl;
        } catch (Exception e) {
            log.error("品牌Logo上传失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }
    
    @Override
    public Boolean checkBrandNameAvailable(String name, Long excludeId) {
        log.info("检查品牌名称是否可用，名称：{}，排除ID：{}", name, excludeId);
        
        return !brandMapper.existsByName(name, excludeId);
    }
    
    @Override
    public Boolean checkBrandCanDelete(Long brandId) {
        log.info("检查品牌是否可以删除，品牌ID：{}", brandId);
        
        // 检查是否有关联商品（这里需要调用商品服务或者直接查询商品表）
        // 暂时返回true，实际项目中需要检查商品关联
        return true;
    }
    
    @Override
    public BrandStatisticsVO getBrandStatistics(Long brandId) {
        log.info("获取品牌统计信息，品牌ID：{}", brandId);
        
        Brand brand = getById(brandId);
        if (brand == null || brand.getDeleted()) {
            throw new BusinessException(ResultCode.BRAND_NOT_FOUND);
        }
        
        BrandStatisticsVO statistics = new BrandStatisticsVO();
        statistics.setBrandId(brandId);
        statistics.setBrandName(brand.getName());
        
        // 统计商品数量和销量（这里需要调用商品服务或者直接查询商品表）
        // 暂时设置为0，实际项目中需要实现
        statistics.setProductCount(0);
        statistics.setSalesCount(0);
        
        return statistics;
    }
    
    @Override
    public List<BrandGroupStatisticsVO> getBrandGroupStatistics() {
        log.info("获取品牌分组统计");
        
        List<String> firstLetters = getAllFirstLetters();
        return firstLetters.stream()
                .map(letter -> {
                    List<BrandVO> brands = getBrandsByFirstLetter(letter, 1); // 只获取启用的品牌
                    return new BrandGroupStatisticsVO(letter, brands.size(), brands);
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 转换创建DTO为实体对象
     */
    private Brand convertToEntity(BrandCreateDTO createDTO) {
        Brand brand = new Brand();
        BeanUtil.copyProperties(createDTO, brand);
        return brand;
    }
    
    /**
     * 转换实体对象为VO
     */
    private BrandVO convertToVO(Brand brand) {
        BrandVO vo = new BrandVO();
        BeanUtil.copyProperties(brand, vo);
        return vo;
    }
}