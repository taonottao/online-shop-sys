package com.ecommerce.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.user.domain.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户地址数据访问层
 * 提供用户地址相关的数据库操作方法
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
    
    /**
     * 根据用户ID查询地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    @Select("SELECT * FROM user_addresses WHERE user_id = #{userId} AND deleted = 0 ORDER BY is_default DESC, created_time DESC")
    List<UserAddress> findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    @Select("SELECT * FROM user_addresses WHERE user_id = #{userId} AND is_default = 1 AND deleted = 0")
    UserAddress findDefaultByUserId(@Param("userId") Long userId);
    
    /**
     * 取消用户的所有默认地址
     * @param userId 用户ID
     * @return 影响行数
     */
    @Update("UPDATE user_addresses SET is_default = 0, updated_time = NOW() WHERE user_id = #{userId} AND deleted = 0")
    int clearDefaultByUserId(@Param("userId") Long userId);
    
    /**
     * 设置默认地址
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 影响行数
     */
    @Update("UPDATE user_addresses SET is_default = 1, updated_time = NOW() WHERE id = #{addressId} AND user_id = #{userId} AND deleted = 0")
    int setDefaultAddress(@Param("addressId") Long addressId, @Param("userId") Long userId);
    
    /**
     * 检查地址是否属于指定用户
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否属于该用户
     */
    @Select("SELECT COUNT(*) > 0 FROM user_addresses WHERE id = #{addressId} AND user_id = #{userId} AND deleted = 0")
    boolean existsByIdAndUserId(@Param("addressId") Long addressId, @Param("userId") Long userId);
    
    /**
     * 统计用户地址数量
     * @param userId 用户ID
     * @return 地址数量
     */
    @Select("SELECT COUNT(*) FROM user_addresses WHERE user_id = #{userId} AND deleted = 0")
    int countByUserId(@Param("userId") Long userId);
}