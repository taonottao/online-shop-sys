package com.ecommerce.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.product.domain.entity.Brand;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 品牌数据访问层
 * 提供品牌的基础CRUD操作和查询功能
 */
@Mapper
public interface BrandMapper extends BaseMapper<Brand> {
    
    /**
     * 分页查询品牌列表
     * @param page 分页参数
     * @param name 品牌名称（模糊查询，可选）
     * @param status 品牌状态（可选）
     * @return 品牌分页列表
     */
    @Select("<script>" +
            "SELECT * FROM brand WHERE deleted = 0 " +
            "<if test='name != null and name != \"\"'>" +
            "AND (name LIKE CONCAT('%', #{name}, '%') OR name_en LIKE CONCAT('%', #{name}, '%'))" +
            "</if> " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time DESC" +
            "</script>")
    IPage<Brand> selectPageByCondition(Page<Brand> page, @Param("name") String name, @Param("status") Integer status);
    
    /**
     * 根据首字母查询品牌列表
     * @param firstLetter 首字母
     * @param status 品牌状态（可选）
     * @return 品牌列表
     */
    @Select("<script>" +
            "SELECT * FROM brand WHERE deleted = 0 " +
            "AND first_letter = #{firstLetter} " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, name ASC" +
            "</script>")
    List<Brand> selectByFirstLetter(@Param("firstLetter") String firstLetter, @Param("status") Integer status);
    
    /**
     * 获取所有首字母列表
     * @return 首字母列表
     */
    @Select("SELECT DISTINCT first_letter FROM brand " +
            "WHERE deleted = 0 AND status = 1 AND first_letter IS NOT NULL " +
            "ORDER BY first_letter ASC")
    List<String> selectAllFirstLetters();
    
    /**
     * 更新品牌状态
     * @param brandId 品牌ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE brand SET status = #{status}, updated_time = NOW() " +
            "WHERE id = #{brandId} AND deleted = 0")
    int updateStatus(@Param("brandId") Long brandId, @Param("status") Integer status);
    
    /**
     * 批量更新品牌状态
     * @param brandIds 品牌ID列表
     * @param status 新状态
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE brand SET status = #{status}, updated_time = NOW() " +
            "WHERE deleted = 0 AND id IN " +
            "<foreach collection='brandIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("brandIds") List<Long> brandIds, @Param("status") Integer status);
    
    /**
     * 更新品牌排序
     * @param brandId 品牌ID
     * @param sortOrder 排序值
     * @return 影响行数
     */
    @Update("UPDATE brand SET sort_order = #{sortOrder}, updated_time = NOW() " +
            "WHERE id = #{brandId} AND deleted = 0")
    int updateSortOrder(@Param("brandId") Long brandId, @Param("sortOrder") Integer sortOrder);
    
    /**
     * 检查品牌名称是否存在
     * @param name 品牌名称
     * @param excludeId 排除的品牌ID（用于更新时检查）
     * @return 存在的品牌数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM brand WHERE deleted = 0 " +
            "AND (name = #{name} OR name_en = #{name}) " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    /**
     * 获取热门品牌列表（根据商品数量排序）
     * @param limit 限制数量
     * @return 热门品牌列表
     */
    @Select("SELECT b.*, COUNT(p.id) as product_count " +
            "FROM brand b " +
            "LEFT JOIN product p ON b.id = p.brand_id AND p.deleted = 0 AND p.status = 1 " +
            "WHERE b.deleted = 0 AND b.status = 1 " +
            "GROUP BY b.id " +
            "ORDER BY product_count DESC, b.sort_order ASC " +
            "LIMIT #{limit}")
    List<Brand> selectHotBrands(@Param("limit") Integer limit);
    
    /**
     * 获取推荐品牌列表
     * @param limit 限制数量
     * @return 推荐品牌列表
     */
    @Select("SELECT * FROM brand WHERE deleted = 0 AND status = 1 AND is_recommend = 1 " +
            "ORDER BY sort_order ASC, created_time DESC LIMIT #{limit}")
    List<Brand> selectRecommendBrands(@Param("limit") Integer limit);
    
    /**
     * 根据分类ID获取相关品牌列表
     * @param categoryId 分类ID
     * @param limit 限制数量
     * @return 品牌列表
     */
    @Select("SELECT DISTINCT b.* FROM brand b " +
            "INNER JOIN product p ON b.id = p.brand_id " +
            "WHERE b.deleted = 0 AND b.status = 1 " +
            "AND p.deleted = 0 AND p.status = 1 " +
            "AND p.category_id = #{categoryId} " +
            "ORDER BY b.sort_order ASC, b.name ASC " +
            "LIMIT #{limit}")
    List<Brand> selectByCategory(@Param("categoryId") Long categoryId, @Param("limit") Integer limit);
    
    /**
     * 搜索品牌（根据关键词）
     * @param keyword 搜索关键词
     * @param status 品牌状态（可选）
     * @return 品牌列表
     */
    @Select("<script>" +
            "SELECT * FROM brand WHERE deleted = 0 " +
            "AND (name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR name_en LIKE CONCAT('%', #{keyword}, '%') " +
            "OR description LIKE CONCAT('%', #{keyword}, '%')) " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY " +
            "CASE " +
            "  WHEN name = #{keyword} THEN 1 " +
            "  WHEN name_en = #{keyword} THEN 2 " +
            "  WHEN name LIKE CONCAT(#{keyword}, '%') THEN 3 " +
            "  WHEN name_en LIKE CONCAT(#{keyword}, '%') THEN 4 " +
            "  ELSE 5 " +
            "END, sort_order ASC" +
            "</script>")
    List<Brand> searchByKeyword(@Param("keyword") String keyword, @Param("status") Integer status);
    
    /**
     * 获取所有品牌列表
     * @param status 品牌状态（可选）
     * @return 品牌列表
     */
    @Select("<script>" +
            "SELECT * FROM brand WHERE deleted = 0 " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, name ASC" +
            "</script>")
    List<Brand> selectAllBrands(@Param("status") Integer status);
    
    /**
     * 根据分类ID获取相关品牌列表
     * @param categoryId 分类ID
     * @param limit 限制数量
     * @return 品牌列表
     */
    @Select("<script>" +
            "SELECT DISTINCT b.* FROM brand b " +
            "INNER JOIN product p ON b.id = p.brand_id " +
            "WHERE b.deleted = 0 AND b.status = 1 " +
            "AND p.deleted = 0 AND p.status = 1 " +
            "AND p.category_id = #{categoryId} " +
            "ORDER BY b.sort_order ASC, b.name ASC " +
            "<if test='limit != null'>LIMIT #{limit}</if>" +
            "</script>")
    List<Brand> selectBrandsByCategory(@Param("categoryId") Long categoryId, @Param("limit") Integer limit);
    
    /**
     * 批量更新品牌排序
     * @param sortUpdates 排序更新列表
     * @return 影响行数
     */
    @Update("<script>" +
            "<foreach collection='sortUpdates' item='item' separator=';'>" +
            "UPDATE brand SET sort_order = #{item.sortOrder}, updated_time = NOW() " +
            "WHERE id = #{item.brandId} AND deleted = 0" +
            "</foreach>" +
            "</script>")
    int batchUpdateSortOrder(@Param("sortUpdates") List<com.ecommerce.product.service.BrandService.BrandSortUpdateDTO> sortUpdates);
    
    /**
     * 检查品牌名称是否存在
     * @param name 品牌名称
     * @param excludeId 排除的品牌ID（用于更新时检查）
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) > 0 FROM brand WHERE deleted = 0 " +
            "AND (name = #{name} OR name_en = #{name}) " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    Boolean existsByName(@Param("name") String name, @Param("excludeId") Long excludeId);
    
    /**
     * 分页查询品牌列表
     * @param page 分页对象
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM brand WHERE deleted = 0 " +
            "<if test='queryDTO.name != null and queryDTO.name != \"\">" +
            "AND (name LIKE CONCAT('%', #{queryDTO.name}, '%') " +
            "OR name_en LIKE CONCAT('%', #{queryDTO.name}, '%'))" +
            "</if>" +
            "<if test='queryDTO.status != null'>AND status = #{queryDTO.status}</if>" +
            "<if test='queryDTO.firstLetter != null and queryDTO.firstLetter != \"\">" +
            "AND first_letter = #{queryDTO.firstLetter}" +
            "</if>" +
            "ORDER BY sort_order ASC, name ASC" +
            "</script>")
    IPage<Brand> selectBrandPage(Page<Brand> page, @Param("queryDTO") com.ecommerce.product.domain.dto.BrandQueryDTO queryDTO);
}