package com.ecommerce.order.feign;

import com.ecommerce.common.result.Result;
import com.ecommerce.user.domain.vo.UserVO;
import com.ecommerce.user.domain.vo.UserAddressVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 用户服务Feign客户端
 * 用于调用用户服务的相关接口
 *
 * @author ecommerce
 * @since 2024-01-20
 */
@FeignClient(name = "ecommerce-user", fallback = UserFeignClientFallback.class)
public interface UserFeignClient {

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/api/users/{userId}")
    Result<UserVO> getUserById(@PathVariable("userId") Long userId);

    /**
     * 批量获取用户信息
     *
     * @param userIds 用户ID列表
     * @return 用户信息列表
     */
    @PostMapping("/api/users/batch")
    Result<List<UserVO>> getUsersByIds(@RequestBody List<Long> userIds);

    /**
     * 根据用户ID获取用户地址列表
     *
     * @param userId 用户ID
     * @return 用户地址列表
     */
    @GetMapping("/api/users/{userId}/addresses")
    Result<List<UserAddressVO>> getUserAddresses(@PathVariable("userId") Long userId);

    /**
     * 根据地址ID获取用户地址详情
     *
     * @param addressId 地址ID
     * @return 用户地址详情
     */
    @GetMapping("/api/addresses/{addressId}")
    Result<UserAddressVO> getAddressById(@PathVariable("addressId") Long addressId);

    /**
     * 获取用户默认地址
     *
     * @param userId 用户ID
     * @return 默认地址
     */
    @GetMapping("/api/users/{userId}/addresses/default")
    Result<UserAddressVO> getDefaultAddress(@PathVariable("userId") Long userId);

    /**
     * 验证用户是否存在
     *
     * @param userId 用户ID
     * @return 是否存在
     */
    @GetMapping("/api/users/{userId}/exists")
    Result<Boolean> userExists(@PathVariable("userId") Long userId);

    /**
     * 验证地址是否属于指定用户
     *
     * @param userId 用户ID
     * @param addressId 地址ID
     * @return 是否属于该用户
     */
    @GetMapping("/api/users/{userId}/addresses/{addressId}/validate")
    Result<Boolean> validateUserAddress(@PathVariable("userId") Long userId, @PathVariable("addressId") Long addressId);
}