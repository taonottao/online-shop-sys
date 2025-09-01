package com.ecommerce.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.product.domain.dto.ProductCreateDTO;
import com.ecommerce.product.domain.dto.ProductQueryDTO;
import com.ecommerce.product.domain.dto.ProductUpdateDTO;
import com.ecommerce.product.domain.vo.ProductDetailVO;
import com.ecommerce.product.domain.vo.ProductStockVO;
import com.ecommerce.product.domain.dto.ProductStockUpdateDTO;
import com.ecommerce.product.domain.vo.ProductVO;
import com.ecommerce.product.domain.vo.ProductListVO;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务接口
 * 提供商品管理的核心业务功能
 */
public interface ProductService {
    
    /**
     * 创建商品
     * @param createDTO 商品创建信息
     * @return 商品ID
     */
    Long createProduct(ProductCreateDTO createDTO);
    
    /**
     * 更新商品信息
     * @param productId 商品ID
     * @param updateDTO 商品更新信息
     * @return 是否成功
     */
    Boolean updateProduct(Long productId, ProductUpdateDTO updateDTO);
    
    /**
     * 删除商品（逻辑删除）
     * @param productId 商品ID
     * @return 是否成功
     */
    Boolean deleteProduct(Long productId);
    
    /**
     * 批量删除商品
     * @param productIds 商品ID列表
     * @return 是否成功
     */
    Boolean batchDeleteProducts(List<Long> productIds);
    
    /**
     * 根据ID获取商品详情
     * @param productId 商品ID
     * @return 商品详情
     */
    ProductVO getProductDetail(Long productId);
    
    /**
     * 分页查询商品列表
     * @param queryDTO 查询条件
     * @return 商品分页列表
     */
    IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPage(ProductQueryDTO queryDTO);
    
    /**
     * 根据分类ID分页查询商品
     * @param categoryId 分类ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPageByCategory(Long categoryId, Integer pageNum, Integer pageSize, Integer status);
    
    /**
     * 根据品牌ID分页查询商品
     * @param brandId 品牌ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPageByBrand(Long brandId, Integer pageNum, Integer pageSize, Integer status);
    
    /**
     * 根据价格区间分页查询商品
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    IPage<com.ecommerce.product.domain.vo.ProductListVO> getProductPageByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, 
                                                    Integer pageNum, Integer pageSize, Integer status);
    
    /**
     * 搜索商品
     * @param keyword 搜索关键词
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    IPage<com.ecommerce.product.domain.vo.ProductListVO> searchProducts(String keyword, Integer pageNum, Integer pageSize, Integer status);
    
    /**
     * 更新商品状态
     * @param productId 商品ID
     * @param status 新状态（1-上架，0-下架）
     * @return 是否成功
     */
    Boolean updateProductStatus(Long productId, Integer status);
    
    /**
     * 批量更新商品状态
     * @param productIds 商品ID列表
     * @param status 新状态
     * @return 是否成功
     */
    Boolean batchUpdateProductStatus(List<Long> productIds, Integer status);
    
    /**
     * 更新商品库存
     * @param productId 商品ID
     * @param quantity 库存变化量（正数增加，负数减少）
     * @return 是否成功
     */
    Boolean updateProductStock(Long productId, Integer quantity);
    
    /**
     * 批量更新商品库存
     * @param stockUpdates 库存更新列表（商品ID和变化量的映射）
     * @return 是否成功
     */
    Boolean batchUpdateProductStock(List<ProductStockUpdateDTO> stockUpdates);
    
    /**
     * 更新商品销量
     * @param productId 商品ID
     * @param quantity 销量增加数量
     * @return 是否成功
     */
    Boolean updateProductSales(Long productId, Integer quantity);
    
    /**
     * 获取热销商品列表
     * @param limit 限制数量
     * @return 热销商品列表
     */
    List<com.ecommerce.product.domain.vo.ProductListVO> getHotProducts(Integer limit);
    
    /**
     * 获取推荐商品列表
     * @param limit 限制数量
     * @return 推荐商品列表
     */
    List<com.ecommerce.product.domain.vo.ProductListVO> getRecommendProducts(Integer limit);
    
    /**
     * 获取新品列表
     * @param limit 限制数量
     * @return 新品列表
     */
    List<com.ecommerce.product.domain.vo.ProductListVO> getNewProducts(Integer limit);
    
    /**
     * 上传商品图片
     * @param file 图片文件
     * @return 图片URL
     */
    String uploadProductImage(MultipartFile file);
    
    /**
     * 批量上传商品图片
     * @param files 图片文件列表
     * @return 图片URL列表
     */
    List<String> batchUploadProductImages(List<MultipartFile> files);
    
    /**
     * 检查商品名称是否可用
     * @param name 商品名称
     * @param excludeId 排除的商品ID（用于更新时检查）
     * @return 是否可用
     */
    Boolean checkProductNameAvailable(String name, Long excludeId);
    
    /**
     * 获取商品库存信息
     * @param productId 商品ID
     * @return 商品库存信息
     */
    ProductStockVO getProductStock(Long productId);
    
    /**
     * 批量获取商品库存信息
     * @param productIds 商品ID列表
     * @return 商品库存映射（商品ID -> 库存数量）
     */
    List<ProductStockVO> batchGetProductStock(List<Long> productIds);
    
    /**
     * 检查商品库存是否充足
     * @param productId 商品ID
     * @param quantity 需要的数量
     * @return 是否充足
     */
    Boolean checkProductStockSufficient(Long productId, Integer quantity);
    
    /**
     * 商品库存更新DTO
     */
    class ProductStockUpdateDTO {
        private Long productId;
        private Integer quantity;
        
        public ProductStockUpdateDTO() {}
        
        public ProductStockUpdateDTO(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
        
        public Long getProductId() {
            return productId;
        }
        
        public void setProductId(Long productId) {
            this.productId = productId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
    
    /**
     * 商品库存VO
     */
    class ProductStockVO {
        private Long productId;
        private String productName;
        private Integer stock;
        private Integer availableStock;
        private Integer lockedStock;
        
        public ProductStockVO() {}
        
        public ProductStockVO(Long productId, String productName, Integer stock) {
            this.productId = productId;
            this.productName = productName;
            this.stock = stock;
        }
        
        public Long getProductId() {
            return productId;
        }
        
        public void setProductId(Long productId) {
            this.productId = productId;
        }
        
        public String getProductName() {
            return productName;
        }
        
        public void setProductName(String productName) {
            this.productName = productName;
        }
        
        public Integer getStock() {
            return stock;
        }
        
        public void setStock(Integer stock) {
            this.stock = stock;
        }
        
        public Integer getAvailableStock() {
            return availableStock;
        }
        
        public void setAvailableStock(Integer availableStock) {
            this.availableStock = availableStock;
        }
        
        public Integer getLockedStock() {
            return lockedStock;
        }
        
        public void setLockedStock(Integer lockedStock) {
            this.lockedStock = lockedStock;
        }
    }
}