package com.ecommerce.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.product.domain.entity.Product;
import com.ecommerce.product.domain.dto.ProductQueryDTO;
import com.ecommerce.product.service.ProductService.ProductStockUpdateDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品数据访问层
 * 提供商品的基础CRUD操作和复杂查询功能
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    
    /**
     * 根据条件分页查询商品
     * @param page 分页参数
     * @param queryDTO 查询条件
     * @return 商品分页列表
     */
    @Select("<script>" +
            "SELECT * FROM product WHERE deleted = 0 " +
            "<if test='queryDTO.name != null and queryDTO.name != \"\">" +
            "AND name LIKE CONCAT('%', #{queryDTO.name}, '%') " +
            "</if>" +
            "<if test='queryDTO.categoryId != null'>" +
            "AND category_id = #{queryDTO.categoryId} " +
            "</if>" +
            "<if test='queryDTO.brandId != null'>" +
            "AND brand_id = #{queryDTO.brandId} " +
            "</if>" +
            "<if test='queryDTO.status != null'>" +
            "AND status = #{queryDTO.status} " +
            "</if>" +
            "<if test='queryDTO.minPrice != null'>" +
            "AND price >= #{queryDTO.minPrice} " +
            "</if>" +
            "<if test='queryDTO.maxPrice != null'>" +
            "AND price <= #{queryDTO.maxPrice} " +
            "</if>" +
            "ORDER BY sort_order ASC, created_time DESC" +
            "</script>")
    IPage<Product> selectPageByCondition(Page<Product> page, @Param("queryDTO") ProductQueryDTO queryDTO);
    
    /**
     * 根据分类ID分页查询商品
     * @param page 分页参数
     * @param categoryId 分类ID
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    @Select("<script>" +
            "SELECT * FROM product WHERE deleted = 0 " +
            "AND category_id = #{categoryId} " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time DESC" +
            "</script>")
    IPage<Product> selectPageByCategory(Page<Product> page, @Param("categoryId") Long categoryId, @Param("status") Integer status);
    
    /**
     * 根据品牌ID分页查询商品
     * @param page 分页参数
     * @param brandId 品牌ID
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    @Select("<script>" +
            "SELECT * FROM product WHERE deleted = 0 " +
            "AND brand_id = #{brandId} " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time DESC" +
            "</script>")
    IPage<Product> selectPageByBrand(Page<Product> page, @Param("brandId") Long brandId, @Param("status") Integer status);
    
    /**
     * 根据价格区间分页查询商品
     * @param page 分页参数
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    @Select("<script>" +
            "SELECT * FROM product WHERE deleted = 0 " +
            "<if test='minPrice != null'>AND price >= #{minPrice}</if> " +
            "<if test='maxPrice != null'>AND price <= #{maxPrice}</if> " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time DESC" +
            "</script>")
    IPage<Product> selectPageByPriceRange(Page<Product> page, @Param("minPrice") BigDecimal minPrice, 
                                         @Param("maxPrice") BigDecimal maxPrice, @Param("status") Integer status);
    
    /**
     * 根据关键词搜索商品
     * @param page 分页参数
     * @param keyword 搜索关键词
     * @param status 商品状态（可选）
     * @return 商品分页列表
     */
    @Select("<script>" +
            "SELECT * FROM product WHERE deleted = 0 " +
            "AND (name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR description LIKE CONCAT('%', #{keyword}, '%') " +
            "OR keywords LIKE CONCAT('%', #{keyword}, '%')) " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time DESC" +
            "</script>")
    IPage<Product> selectPageByKeyword(Page<Product> page, @Param("keyword") String keyword, @Param("status") Integer status);
    
    /**
     * 更新商品库存
     * @param productId 商品ID
     * @param quantity 库存变化量（正数增加，负数减少）
     * @return 影响行数
     */
    @Update("UPDATE product SET stock = stock + #{quantity}, updated_time = NOW() " +
            "WHERE id = #{productId} AND deleted = 0")
    int updateStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 批量更新商品库存
     * @param stockUpdates 库存更新列表
     * @return 影响行数
     */
    @Update("<script>" +
            "<foreach collection='stockUpdates' item='item' separator=';'>" +
            "UPDATE product SET stock = stock + #{item.quantity}, updated_time = NOW() " +
            "WHERE id = #{item.productId} AND deleted = 0" +
            "</foreach>" +
            "</script>")
    int batchUpdateStock(@Param("stockUpdates") List<ProductStockUpdateDTO> stockUpdates);
    
    /**
     * 更新商品销量
     * @param productId 商品ID
     * @param quantity 销量增加数量
     * @return 影响行数
     */
    @Update("UPDATE product SET sales_count = sales_count + #{quantity}, updated_time = NOW() " +
            "WHERE id = #{productId} AND deleted = 0")
    int updateSales(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 更新商品销量
     * @param productId 商品ID
     * @param quantity 销量增加数量
     * @return 影响行数
     */
    @Update("UPDATE product SET sales_count = sales_count + #{quantity}, updated_time = NOW() " +
            "WHERE id = #{productId} AND deleted = 0")
    int updateSalesCount(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    
    /**
     * 更新商品状态
     * @param productId 商品ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE product SET status = #{status}, updated_time = NOW() " +
            "WHERE id = #{productId} AND deleted = 0")
    int updateStatus(@Param("productId") Long productId, @Param("status") Integer status);
    
    /**
     * 批量更新商品状态
     * @param productIds 商品ID列表
     * @param status 新状态
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE product SET status = #{status}, updated_time = NOW() " +
            "WHERE deleted = 0 AND id IN " +
            "<foreach collection='productIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("productIds") List<Long> productIds, @Param("status") Integer status);
    
    /**
     * 获取热销商品列表
     * @param limit 限制数量
     * @return 热销商品列表
     */
    @Select("SELECT * FROM product WHERE deleted = 0 AND status = 1 " +
            "ORDER BY sales_count DESC, created_time DESC LIMIT #{limit}")
    List<Product> selectHotProducts(@Param("limit") Integer limit);
    
    /**
     * 获取推荐商品列表
     * @param limit 限制数量
     * @return 推荐商品列表
     */
    @Select("SELECT * FROM product WHERE deleted = 0 AND status = 1 AND is_recommend = 1 " +
            "ORDER BY sort_order ASC, created_time DESC LIMIT #{limit}")
    List<Product> selectRecommendProducts(@Param("limit") Integer limit);
    
    /**
     * 获取新品列表
     * @param limit 限制数量
     * @return 新品列表
     */
    @Select("SELECT * FROM product WHERE deleted = 0 AND status = 1 " +
            "ORDER BY created_time DESC LIMIT #{limit}")
    List<Product> selectNewProducts(@Param("limit") Integer limit);
    
    /**
     * 检查商品名称是否存在
     * @param name 商品名称
     * @param excludeId 排除的商品ID（用于更新时检查）
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) > 0 FROM product WHERE deleted = 0 AND name = #{name} " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    boolean existsByName(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    /**
     * 检查商品名称是否存在
     * @param name 商品名称
     * @param excludeId 排除的商品ID（用于更新时检查）
     * @return 存在的商品数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM product WHERE deleted = 0 AND name = #{name} " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    /**
     * 根据分类ID统计商品数量
     * @param categoryId 分类ID
     * @return 商品数量
     */
    @Select("SELECT COUNT(*) FROM product WHERE deleted = 0 AND category_id = #{categoryId}")
    int countByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * 根据品牌ID统计商品数量
     * @param brandId 品牌ID
     * @return 商品数量
     */
    @Select("SELECT COUNT(*) FROM product WHERE deleted = 0 AND brand_id = #{brandId}")
    int countByBrand(@Param("brandId") Long brandId);
}