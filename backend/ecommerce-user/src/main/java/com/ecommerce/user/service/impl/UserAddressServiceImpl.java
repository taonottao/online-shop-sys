package com.ecommerce.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.ecommerce.user.domain.dto.UserAddressDTO;
import com.ecommerce.user.domain.entity.UserAddress;
import com.ecommerce.user.domain.vo.UserAddressVO;
import com.ecommerce.common.result.Result;
import com.ecommerce.user.mapper.UserAddressMapper;
import com.ecommerce.user.service.UserAddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户地址服务实现类
 * 实现用户地址管理相关的所有业务逻辑
 */
@Service
@Transactional
public class UserAddressServiceImpl implements UserAddressService {
    
    @Autowired
    private UserAddressMapper userAddressMapper;
    
    // 用户地址数量限制
    private static final int MAX_ADDRESS_COUNT = 20;
    
    @Override
    public Result<List<UserAddressVO>> getUserAddresses(Long userId) {
        List<UserAddress> addresses = userAddressMapper.findByUserId(userId);
        
        List<UserAddressVO> addressVOs = addresses.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return Result.success(addressVOs);
    }
    
    @Override
    public Result<UserAddressVO> getAddressById(Long userId, Long addressId) {
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null) {
            return Result.error("地址不存在");
        }
        
        // 检查地址是否属于当前用户
        if (!userAddressMapper.existsByIdAndUserId(addressId, userId)) {
            return Result.error("地址不存在或无权访问");
        }
        
        UserAddressVO addressVO = convertToVO(address);
        return Result.success(addressVO);
    }
    
    @Override
    public Result<UserAddressVO> getDefaultAddress(Long userId) {
        UserAddress defaultAddress = userAddressMapper.findDefaultByUserId(userId);
        if (defaultAddress == null) {
            return Result.error("未设置默认地址");
        }
        
        UserAddressVO addressVO = convertToVO(defaultAddress);
        return Result.success(addressVO);
    }
    
    @Override
    public Result<UserAddressVO> addAddress(Long userId, UserAddressDTO addressDTO) {
        // 参数验证
        Result<Void> validationResult = validateAddressDTO(addressDTO);
        if (!validationResult.isSuccess()) {
            return Result.error(validationResult.getMessage());
        }
        
        // 检查地址数量限制
        Result<Boolean> limitResult = checkAddressLimit(userId);
        if (!limitResult.isSuccess()) {
            return Result.error(limitResult.getMessage());
        }
        if (!limitResult.getData()) {
            return Result.error("地址数量已达上限（" + MAX_ADDRESS_COUNT + "个）");
        }
        
        // 创建地址
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(addressDTO, address);
        address.setUserId(userId);
        address.setCreatedTime(LocalDateTime.now());
        address.setUpdatedTime(LocalDateTime.now());
        
        // 如果是第一个地址或者设置为默认地址，则设为默认
        int addressCount = userAddressMapper.countByUserId(userId);
        if (addressCount == 0 || (addressDTO.getIsDefault() != null && addressDTO.getIsDefault().equals(1))) {
            // 先取消其他默认地址
            userAddressMapper.clearDefaultByUserId(userId);
            address.setIsDefault(true);
        } else {
            address.setIsDefault(false);
        }
        
        userAddressMapper.insert(address);
        
        UserAddressVO addressVO = convertToVO(address);
        return Result.success(addressVO);
    }
    
    @Override
    public Result<UserAddressVO> updateAddress(Long userId, Long addressId, UserAddressDTO addressDTO) {
        // 参数验证
        Result<Void> validationResult = validateAddressDTO(addressDTO);
        if (!validationResult.isSuccess()) {
            return Result.error(validationResult.getMessage());
        }
        
        // 检查地址是否存在且属于当前用户
        UserAddress existingAddress = userAddressMapper.selectById(addressId);
        if (existingAddress == null) {
            return Result.error("地址不存在");
        }
        
        if (!userAddressMapper.existsByIdAndUserId(addressId, userId)) {
            return Result.error("无权修改该地址");
        }
        
        // 更新地址信息
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(addressDTO, address);
        address.setId(addressId);
        address.setUserId(userId);
        address.setUpdatedTime(LocalDateTime.now());
        
        // 处理默认地址设置
        if (addressDTO.getIsDefault() != null && addressDTO.getIsDefault().equals(1)) {
            // 先取消其他默认地址
            userAddressMapper.clearDefaultByUserId(userId);
            address.setIsDefault(true);
        } else {
            address.setIsDefault(existingAddress.getIsDefault());
        }
        
        userAddressMapper.updateById(address);
        
        UserAddressVO addressVO = convertToVO(address);
        return Result.success(addressVO);
    }
    
    @Override
    public Result<Void> deleteAddress(Long userId, Long addressId) {
        // 检查地址是否存在且属于当前用户
        UserAddress address = userAddressMapper.selectById(addressId);
        if (address == null) {
            return Result.error("地址不存在");
        }
        
        if (!userAddressMapper.existsByIdAndUserId(addressId, userId)) {
            return Result.error("无权删除该地址");
        }
        
        // 删除地址
        userAddressMapper.deleteById(addressId);
        
        // 如果删除的是默认地址，需要重新设置默认地址
        if (address.getIsDefault()) {
            List<UserAddress> remainingAddresses = userAddressMapper.findByUserId(userId);
            if (!remainingAddresses.isEmpty()) {
                // 将第一个地址设为默认
                userAddressMapper.setDefaultAddress(remainingAddresses.get(0).getId(), userId);
            }
        }
        
        return Result.success("地址删除成功");
    }
    
    @Override
    public Result<Void> setDefaultAddress(Long userId, Long addressId) {
        // 检查地址是否存在且属于当前用户
        if (!userAddressMapper.existsByIdAndUserId(addressId, userId)) {
            return Result.error("地址不存在或无权访问");
        }
        
        // 先取消所有默认地址
        userAddressMapper.clearDefaultByUserId(userId);
        
        // 设置新的默认地址
        userAddressMapper.setDefaultAddress(addressId, userId);
        
        return Result.success("默认地址设置成功");
    }
    
    @Override
    public Result<Boolean> checkAddressLimit(Long userId) {
        int count = userAddressMapper.countByUserId(userId);
        boolean canAdd = count < MAX_ADDRESS_COUNT;
        return Result.success(canAdd);
    }
    
    /**
     * 验证地址DTO参数
     * @param addressDTO 地址DTO
     * @return 验证结果
     */
    private Result<Void> validateAddressDTO(UserAddressDTO addressDTO) {
        if (StrUtil.isBlank(addressDTO.getReceiverName())) {
            return Result.error("收货人姓名不能为空");
        }
        
        if (StrUtil.isBlank(addressDTO.getReceiverPhone())) {
            return Result.error("收货人手机号不能为空");
        }
        
        // 验证手机号格式
        if (!addressDTO.getReceiverPhone().matches("^1[3-9]\\d{9}$")) {
            return Result.error("手机号格式不正确");
        }
        
        if (StrUtil.isBlank(addressDTO.getProvince())) {
            return Result.error("省份不能为空");
        }
        
        if (StrUtil.isBlank(addressDTO.getCity())) {
            return Result.error("城市不能为空");
        }
        
        if (StrUtil.isBlank(addressDTO.getDistrict())) {
            return Result.error("区县不能为空");
        }
        
        if (StrUtil.isBlank(addressDTO.getDetailAddress())) {
            return Result.error("详细地址不能为空");
        }
        
        // 验证收货人姓名长度
        if (addressDTO.getReceiverName().length() > 50) {
            return Result.error("收货人姓名长度不能超过50个字符");
        }
        
        // 验证详细地址长度
        if (addressDTO.getDetailAddress().length() > 200) {
            return Result.error("详细地址长度不能超过200个字符");
        }
        
        return Result.success("参数验证通过");
    }
    
    /**
     * 将UserAddress实体转换为UserAddressVO
     * @param address 地址实体
     * @return 地址VO
     */
    private UserAddressVO convertToVO(UserAddress address) {
        UserAddressVO addressVO = new UserAddressVO();
        BeanUtils.copyProperties(address, addressVO);
        return addressVO;
    }
}