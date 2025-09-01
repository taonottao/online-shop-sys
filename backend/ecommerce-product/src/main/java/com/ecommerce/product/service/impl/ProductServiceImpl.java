package com.ecommerce.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.product.domain.dto.ProductStockUpdateDTO;
import com.ecommerce.product.domain.dto.ProductCreateDTO;
import com.ecommerce.product.domain.dto.ProductQueryDTO;
import com.ecommerce.product.domain.dto.ProductUpdateDTO;
import com.ecommerce.product.domain.entity.Product;
import com.ecommerce.product.domain.enums.ProductStatus;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.result.ResultCode;
import com.ecommerce.common.utils.FileUploadUtil;
import com.ecommerce.product.domain.vo.ProductVO;
import com.ecommerce.product.domain.vo.ProductListVO;
import com.ecommerce.product.domain.vo.ProductStockVO;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 * 实现商品管理的所有业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {
    
    private final ProductMapper productMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProduct(ProductCreateDTO createDTO) {
        log.info("创建商品，商品名称：{}", createDTO.getName());
        
        // 检查商品名称是否已存在
        if (!checkProductNameAvailable(createDTO.getName(), null)) {
            throw new BusinessException(ResultCode.PRODUCT_NAME_EXISTS);
        }
        
        // 转换为实体对象
        Product product = convertToEntity(createDTO);
        product.setStatus(ProductStatus.DRAFT.getCode());
        product.setCreatedTime(LocalDateTime.now());
        product.setUpdatedTime(LocalDateTime.now());
        
        // 保存商品
        if (!save(product)) {
            throw new BusinessException(ResultCode.PRODUCT_CREATE_FAILED);
        }
        
        log.info("商品创建成功，商品ID：{}", product.getId());
        return product.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProduct(Long productId, ProductUpdateDTO updateDTO) {
        log.info("更新商品信息，商品ID：{}", productId);
        
        // 检查商品是否存在
        Product existingProduct = getById(productId);
        if (existingProduct == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        // 检查商品名称是否已存在（排除当前商品）
        if (StrUtil.isNotBlank(updateDTO.getName()) && 
            !checkProductNameAvailable(updateDTO.getName(), productId)) {
            throw new BusinessException(ResultCode.PRODUCT_NAME_EXISTS);
        }
        
        // 更新商品信息
        Product product = new Product();
        BeanUtil.copyProperties(updateDTO, product);
        product.setId(productId);
        product.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(product);
        if (result) {
            log.info("商品信息更新成功，商品ID：{}", productId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteProduct(Long productId) {
        log.info("删除商品，商品ID：{}", productId);
        
        // 检查商品是否存在
        Product product = getById(productId);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        // 逻辑删除
        product.setDeleted(true);
        product.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(product);
        if (result) {
            log.info("商品删除成功，商品ID：{}", productId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteProducts(List<Long> productIds) {
        log.info("批量删除商品，商品ID列表：{}", productIds);
        
        if (CollUtil.isEmpty(productIds)) {
            return true;
        }
        
        // 批量逻辑删除
        List<Product> products = productIds.stream()
                .map(id -> {
                    Product product = new Product();
                    product.setId(id);
                    product.setDeleted(true);
                    product.setUpdatedTime(LocalDateTime.now());
                    return product;
                })
                .collect(Collectors.toList());
        
        boolean result = updateBatchById(products);
        if (result) {
            log.info("批量删除商品成功，删除数量：{}", productIds.size());
        }
        return result;
    }
    
    @Override
    public ProductVO getProductDetail(Long productId) {
        log.info("获取商品详情，商品ID：{}", productId);
        
        Product product = getById(productId);
        if (product == null || product.getDeleted()) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        return convertToVO(product);
    }
    
    @Override
    public IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPage(ProductQueryDTO queryDTO) {
        log.info("分页查询商品列表，查询条件：{}", queryDTO);
        
        // 构建分页对象
        Page<Product> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        // 执行分页查询
        IPage<Product> productPage = productMapper.selectPageByCondition(page, queryDTO);
        
        // 转换为VO
        IPage<com.ecommerce.product.domain.vo.ProductListVO> result = new Page<>();
        BeanUtil.copyProperties(productPage, result);
        result.setRecords(productPage.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList()));
        
        return result;
    }
    
    @Override
    public IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPageByCategory(Long categoryId, Integer pageNum, Integer pageSize, Integer status) {
        log.info("根据分类ID分页查询商品，分类ID：{}，页码：{}，每页数量：{}，状态：{}", categoryId, pageNum, pageSize, status);
        
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setCategoryId(categoryId);
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(status);
        
        return getProductPage(queryDTO);
    }
    
    @Override
    public IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPageByBrand(Long brandId, Integer pageNum, Integer pageSize, Integer status) {
        log.info("根据品牌ID分页查询商品，品牌ID：{}，页码：{}，每页数量：{}，状态：{}", brandId, pageNum, pageSize, status);
        
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setBrandId(brandId);
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(status);
        
        return getProductPage(queryDTO);
    }
    
    @Override
    public IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPageByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, 
                                                           Integer pageNum, Integer pageSize, Integer status) {
        log.info("根据价格区间分页查询商品，价格区间：{}-{}，页码：{}，每页数量：{}，状态：{}", minPrice, maxPrice, pageNum, pageSize, status);
        
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setMinPrice(minPrice);
        queryDTO.setMaxPrice(maxPrice);
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(status);
        
        return getProductPage(queryDTO);
    }
    
    @Override
    public IPage<com.ecommerce.product.domain.vo.ProductListVO> searchProducts(String keyword, Integer pageNum, Integer pageSize, Integer status) {
        log.info("搜索商品，关键词：{}，页码：{}，每页数量：{}，状态：{}", keyword, pageNum, pageSize, status);
        
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setKeyword(keyword);
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(status);
        
        return getProductPage(queryDTO);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProductStatus(Long productId, Integer status) {
        log.info("更新商品状态，商品ID：{}，新状态：{}", productId, status);
        
        // 检查商品是否存在
        Product product = getById(productId);
        if (product == null || product.getDeleted()) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        // 更新状态
        product.setStatus(status);
        product.setUpdatedTime(LocalDateTime.now());
        
        boolean result = updateById(product);
        if (result) {
            log.info("商品状态更新成功，商品ID：{}", productId);
        }
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateProductStatus(List<Long> productIds, Integer status) {
        log.info("批量更新商品状态，商品ID列表：{}，新状态：{}", productIds, status);
        
        if (CollUtil.isEmpty(productIds)) {
            return true;
        }
        
        int result = productMapper.batchUpdateStatus(productIds, status);
        boolean success = result > 0;
        
        if (success) {
            log.info("批量更新商品状态成功，更新数量：{}", result);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProductStock(Long productId, Integer stock) {
        log.info("更新商品库存，商品ID：{}，新库存：{}", productId, stock);
        
        // 检查商品是否存在
        Product product = getById(productId);
        if (product == null || product.getDeleted()) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        // 更新库存
        int result = productMapper.updateStock(productId, stock);
        boolean success = result > 0;
        
        if (success) {
            log.info("商品库存更新成功，商品ID：{}", productId);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchUpdateProductStock(List<ProductStockUpdateDTO> stockUpdates) {
        log.info("批量更新商品库存，更新数量：{}", stockUpdates.size());
        
        if (CollUtil.isEmpty(stockUpdates)) {
            return true;
        }
        
        int result = productMapper.batchUpdateStock(stockUpdates);
        boolean success = result > 0;
        
        if (success) {
            log.info("批量更新商品库存成功，更新数量：{}", result);
        }
        return success;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateProductSales(Long productId, Integer sales) {
        log.info("更新商品销量，商品ID：{}，新销量：{}", productId, sales);
        
        int result = productMapper.updateSales(productId, sales);
        boolean success = result > 0;
        
        if (success) {
            log.info("商品销量更新成功，商品ID：{}", productId);
        }
        return success;
    }
    
    @Override
    public List<com.ecommerce.product.domain.vo.ProductListVO> getHotProducts(Integer limit) {
        log.info("获取热销商品列表，限制数量：{}", limit);
        
        List<Product> products = productMapper.selectHotProducts(limit);
        return products.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<com.ecommerce.product.domain.vo.ProductListVO> getRecommendProducts(Integer limit) {
        log.info("获取推荐商品列表，限制数量：{}", limit);
        
        List<Product> products = productMapper.selectRecommendProducts(limit);
        return products.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<com.ecommerce.product.domain.vo.ProductListVO> getNewProducts(Integer limit) {
        log.info("获取新品商品列表，限制数量：{}", limit);
        
        List<Product> products = productMapper.selectNewProducts(limit);
        return products.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public String uploadProductImage(MultipartFile file) {
        log.info("上传商品图片，文件名：{}", file.getOriginalFilename());
        
        try {
            String imageUrl = FileUploadUtil.uploadImage(file, "product");
            log.info("商品图片上传成功，图片URL：{}", imageUrl);
            return imageUrl;
        } catch (Exception e) {
            log.error("商品图片上传失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }
    
    @Override
    public List<String> batchUploadProductImages(List<MultipartFile> files) {
        log.info("批量上传商品图片，文件数量：{}", files.size());
        
        return files.stream()
                .map(this::uploadProductImage)
                .collect(Collectors.toList());
    }
    
    @Override
    public Boolean checkProductNameAvailable(String name, Long excludeId) {
        log.info("检查商品名称是否可用，名称：{}，排除ID：{}", name, excludeId);
        
        return !productMapper.existsByName(name, excludeId);
    }
    
    @Override
    public ProductStockVO getProductStock(Long productId) {
        log.info("获取商品库存信息，商品ID：{}", productId);
        
        Product product = getById(productId);
        if (product == null || product.getDeleted()) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        ProductStockVO stockVO = new ProductStockVO();
        stockVO.setProductId(product.getId());
        stockVO.setStock(product.getStock());
        stockVO.setAvailableStock(product.getStock() - product.getLockedStock());
        stockVO.setLockedStock(product.getLockedStock());
        return stockVO;
    }
    
    @Override
    public List<ProductStockVO> batchGetProductStock(List<Long> productIds) {
        log.info("批量获取商品库存信息，商品ID列表：{}", productIds);
        
        if (CollUtil.isEmpty(productIds)) {
            return CollUtil.newArrayList();
        }
        
        List<Product> products = listByIds(productIds);
        return products.stream()
                .filter(product -> !product.getDeleted())
                .map(product -> {
                    ProductStockVO stockVO = new ProductStockVO();
                    stockVO.setProductId(product.getId());
                    stockVO.setStock(product.getStock());
                    stockVO.setAvailableStock(product.getStock() - product.getLockedStock());
                    stockVO.setLockedStock(product.getLockedStock());
                    return stockVO;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public Boolean checkProductStockSufficient(Long productId, Integer quantity) {
        log.info("检查商品库存是否充足，商品ID：{}，需要数量：{}", productId, quantity);
        
        Product product = getById(productId);
        if (product == null || product.getDeleted()) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        int availableStock = product.getStock() - product.getLockedStock();
        return availableStock >= quantity;
    }
    
    /**
     * 转换创建DTO为实体对象
     */
    private Product convertToEntity(ProductCreateDTO createDTO) {
        Product product = new Product();
        BeanUtil.copyProperties(createDTO, product);
        return product;
    }
    
    /**
     * 转换实体对象为VO
     */
    private ProductVO convertToVO(Product product) {
        ProductVO vo = new ProductVO();
        BeanUtil.copyProperties(product, vo);
        return vo;
    }
    
    /**
     * 转换实体对象为列表VO
     */
    private com.ecommerce.product.domain.vo.ProductListVO convertToListVO(Product product) {
        com.ecommerce.product.domain.vo.ProductListVO vo = new com.ecommerce.product.domain.vo.ProductListVO();
        BeanUtil.copyProperties(product, vo);
        return vo;
    }
}