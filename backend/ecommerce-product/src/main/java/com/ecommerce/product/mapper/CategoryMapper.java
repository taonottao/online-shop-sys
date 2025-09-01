package com.ecommerce.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.product.domain.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品分类数据访问层
 * 提供分类的基础CRUD操作和树形结构查询功能
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    
    /**
     * 根据父分类ID查询子分类列表
     * @param parentId 父分类ID
     * @param status 分类状态（可选）
     * @return 子分类列表
     */
    @Select("<script>" +
            "SELECT * FROM category WHERE deleted = 0 " +
            "AND parent_id = #{parentId} " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time ASC" +
            "</script>")
    List<Category> selectByParentId(@Param("parentId") Long parentId, @Param("status") Integer status);
    
    /**
     * 根据层级查询分类列表
     * @param level 分类层级
     * @param status 分类状态（可选）
     * @return 分类列表
     */
    @Select("<script>" +
            "SELECT * FROM category WHERE deleted = 0 " +
            "AND level = #{level} " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time ASC" +
            "</script>")
    List<Category> selectByLevel(@Param("level") Integer level, @Param("status") Integer status);
    
    /**
     * 获取所有根分类（一级分类）
     * @param status 分类状态（可选）
     * @return 根分类列表
     */
    @Select("<script>" +
            "SELECT * FROM category WHERE deleted = 0 " +
            "AND (parent_id = 0 OR parent_id IS NULL) " +
            "<if test='status != null'>AND status = #{status}</if> " +
            "ORDER BY sort_order ASC, created_time ASC" +
            "</script>")
    List<Category> selectRootCategories(@Param("status") Integer status);
    
    /**
     * 获取分类的所有祖先分类ID
     * @param categoryId 分类ID
     * @return 祖先分类ID列表（从根到父级）
     */
    @Select("WITH RECURSIVE category_path AS (" +
            "  SELECT id, parent_id, name, level, 1 as depth " +
            "  FROM category " +
            "  WHERE id = #{categoryId} AND deleted = 0 " +
            "  UNION ALL " +
            "  SELECT c.id, c.parent_id, c.name, c.level, cp.depth + 1 " +
            "  FROM category c " +
            "  INNER JOIN category_path cp ON c.id = cp.parent_id " +
            "  WHERE c.deleted = 0" +
            ") " +
            "SELECT id FROM category_path WHERE id != #{categoryId} ORDER BY depth DESC")
    List<Long> selectAncestorIds(@Param("categoryId") Long categoryId);
    
    /**
     * 获取分类的所有后代分类ID
     * @param categoryId 分类ID
     * @return 后代分类ID列表
     */
    @Select("WITH RECURSIVE category_tree AS (" +
            "  SELECT id, parent_id, name, level " +
            "  FROM category " +
            "  WHERE parent_id = #{categoryId} AND deleted = 0 " +
            "  UNION ALL " +
            "  SELECT c.id, c.parent_id, c.name, c.level " +
            "  FROM category c " +
            "  INNER JOIN category_tree ct ON c.parent_id = ct.id " +
            "  WHERE c.deleted = 0" +
            ") " +
            "SELECT id FROM category_tree")
    List<Long> selectDescendantIds(@Param("categoryId") Long categoryId);
    
    /**
     * 更新分类状态
     * @param categoryId 分类ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE category SET status = #{status}, updated_time = NOW() " +
            "WHERE id = #{categoryId} AND deleted = 0")
    int updateStatus(@Param("categoryId") Long categoryId, @Param("status") Integer status);
    
    /**
     * 批量更新分类状态
     * @param categoryIds 分类ID列表
     * @param status 新状态
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE category SET status = #{status}, updated_time = NOW() " +
            "WHERE deleted = 0 AND id IN " +
            "<foreach collection='categoryIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("categoryIds") List<Long> categoryIds, @Param("status") Integer status);
    
    /**
     * 更新分类排序
     * @param categoryId 分类ID
     * @param sortOrder 排序值
     * @return 影响行数
     */
    @Update("UPDATE category SET sort_order = #{sortOrder}, updated_time = NOW() " +
            "WHERE id = #{categoryId} AND deleted = 0")
    int updateSortOrder(@Param("categoryId") Long categoryId, @Param("sortOrder") Integer sortOrder);
    
    /**
     * 检查分类名称是否存在（同级别下）
     * @param name 分类名称
     * @param parentId 父分类ID
     * @param excludeId 排除的分类ID（用于更新时检查）
     * @return 存在的分类数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM category WHERE deleted = 0 " +
            "AND name = #{name} AND parent_id = #{parentId} " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    int countByNameAndParent(@Param("name") String name, @Param("parentId") Long parentId, @Param("excludeId") Long excludeId);
    
    /**
     * 统计分类下的子分类数量
     * @param parentId 父分类ID
     * @return 子分类数量
     */
    @Select("SELECT COUNT(*) FROM category WHERE deleted = 0 AND parent_id = #{parentId}")
    int countChildren(@Param("parentId") Long parentId);
    
    /**
     * 获取分类路径（从根到当前分类）
     * @param categoryId 分类ID
     * @return 分类路径列表
     */
    @Select("WITH RECURSIVE category_path AS (" +
            "  SELECT id, parent_id, name, level, CAST(name AS TEXT) as path " +
            "  FROM category " +
            "  WHERE id = #{categoryId} AND deleted = 0 " +
            "  UNION ALL " +
            "  SELECT c.id, c.parent_id, c.name, c.level, CONCAT(c.name, ' > ', cp.path) " +
            "  FROM category c " +
            "  INNER JOIN category_path cp ON c.id = cp.parent_id " +
            "  WHERE c.deleted = 0" +
            ") " +
            "SELECT * FROM category_path ORDER BY level")
    List<Category> selectCategoryPath(@Param("categoryId") Long categoryId);
    
    /**
     * 获取热门分类（根据商品数量排序）
     * @param limit 限制数量
     * @return 热门分类列表
     */
    @Select("SELECT c.*, COUNT(p.id) as product_count " +
            "FROM category c " +
            "LEFT JOIN product p ON c.id = p.category_id AND p.deleted = 0 AND p.status = 1 " +
            "WHERE c.deleted = 0 AND c.status = 1 " +
            "GROUP BY c.id " +
            "ORDER BY product_count DESC, c.sort_order ASC " +
            "LIMIT #{limit}")
    List<Category> selectHotCategories(@Param("limit") Integer limit);
    
    /**
     * 批量更新分类排序
     * @param sortUpdates 排序更新列表
     * @return 影响行数
     */
    @Update("<script>" +
            "<foreach collection='sortUpdates' item='item' separator=';'>" +
            "UPDATE category SET sort_order = #{item.sortOrder}, updated_time = NOW() " +
            "WHERE id = #{item.categoryId} AND deleted = 0" +
            "</foreach>" +
            "</script>")
    int batchUpdateSortOrder(@Param("sortUpdates") List<com.ecommerce.product.service.CategoryService.CategorySortUpdateDTO> sortUpdates);
    
    /**
     * 根据关键词搜索分类
     * @param keyword 搜索关键词
     * @return 分类列表
     */
    @Select("SELECT * FROM category WHERE deleted = 0 " +
            "AND (name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR description LIKE CONCAT('%', #{keyword}, '%') " +
            "OR seo_keywords LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY sort_order ASC, created_time ASC")
    List<Category> searchByKeyword(@Param("keyword") String keyword);
}