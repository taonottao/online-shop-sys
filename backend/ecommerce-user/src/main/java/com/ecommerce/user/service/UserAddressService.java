package com.ecommerce.user.service;

import com.ecommerce.user.domain.dto.UserAddressDTO;
import com.ecommerce.user.domain.vo.UserAddressVO;
import com.ecommerce.common.result.Result;

import java.util.List;

/**
 * 用户地址服务接口
 * 提供用户地址管理相关的业务操作
 */
public interface UserAddressService {
    
    /**
     * 获取用户地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    Result<List<UserAddressVO>> getUserAddresses(Long userId);
    
    /**
     * 根据地址ID获取地址详情
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 地址详情
     */
    Result<UserAddressVO> getAddressById(Long userId, Long addressId);
    
    /**
     * 获取用户默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    Result<UserAddressVO> getDefaultAddress(Long userId);
    
    /**
     * 添加用户地址
     * @param userId 用户ID
     * @param addressDTO 地址信息
     * @return 添加结果
     */
    Result<UserAddressVO> addAddress(Long userId, UserAddressDTO addressDTO);
    
    /**
     * 更新用户地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @param addressDTO 地址信息
     * @return 更新结果
     */
    Result<UserAddressVO> updateAddress(Long userId, Long addressId, UserAddressDTO addressDTO);
    
    /**
     * 删除用户地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 删除结果
     */
    Result<Void> deleteAddress(Long userId, Long addressId);
    
    /**
     * 设置默认地址
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 设置结果
     */
    Result<Void> setDefaultAddress(Long userId, Long addressId);
    
    /**
     * 检查用户地址数量是否超过限制
     * @param userId 用户ID
     * @return 检查结果
     */
    Result<Boolean> checkAddressLimit(Long userId);
}