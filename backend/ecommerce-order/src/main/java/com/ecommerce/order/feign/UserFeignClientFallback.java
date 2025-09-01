package com.ecommerce.order.feign;

import com.ecommerce.common.result.Result;
import com.ecommerce.user.domain.vo.UserVO;
import com.ecommerce.user.domain.vo.UserAddressVO;
import com.ecommerce.common.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用户服务Feign客户端降级处理
 * 当用户服务不可用时提供默认实现
 *
 * @author ecommerce
 * @since 2024-01-20
 */
@Component
public class UserFeignClientFallback implements UserFeignClient {

    private static final Logger log = LoggerFactory.getLogger(UserFeignClientFallback.class);

    @Override
    public Result<UserVO> getUserById(Long userId) {
        log.error("调用用户服务获取用户信息失败，用户ID: {}", userId);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }

    @Override
    public Result<List<UserVO>> getUsersByIds(List<Long> userIds) {
        log.error("调用用户服务批量获取用户信息失败，用户ID列表: {}", userIds);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }

    @Override
    public Result<List<UserAddressVO>> getUserAddresses(Long userId) {
        log.error("调用用户服务获取用户地址列表失败，用户ID: {}", userId);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }

    @Override
    public Result<UserAddressVO> getAddressById(Long addressId) {
        log.error("调用用户服务获取地址详情失败，地址ID: {}", addressId);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }

    @Override
    public Result<UserAddressVO> getDefaultAddress(Long userId) {
        log.error("调用用户服务获取默认地址失败，用户ID: {}", userId);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }

    @Override
    public Result<Boolean> userExists(Long userId) {
        log.error("调用用户服务验证用户是否存在失败，用户ID: {}", userId);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }

    @Override
    public Result<Boolean> validateUserAddress(Long userId, Long addressId) {
        log.error("调用用户服务验证地址归属失败，用户ID: {}, 地址ID: {}", userId, addressId);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(), "用户服务暂时不可用");
    }
}