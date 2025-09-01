package com.ecommerce.user.controller;

import com.ecommerce.user.domain.dto.UserAddressDTO;
import com.ecommerce.user.domain.vo.UserAddressVO;
import com.ecommerce.common.result.Result;
import com.ecommerce.user.service.UserAddressService;
import com.ecommerce.user.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 用户地址控制器
 * 提供用户地址管理相关的REST API接口
 */
@Tag(name = "用户地址管理", description = "用户收货地址的增删改查接口")
@RestController
@RequestMapping("/api/user/address")
@Validated
@PreAuthorize("hasRole('USER')")
public class UserAddressController {
    
    @Autowired
    private UserAddressService userAddressService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 获取当前用户的地址列表
     */
    @Operation(summary = "获取地址列表", description = "获取当前用户的所有收货地址")
    @GetMapping
    public Result<List<UserAddressVO>> getUserAddresses(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return userAddressService.getUserAddresses(userId);
    }
    
    /**
     * 根据地址ID获取地址详情
     */
    @Operation(summary = "获取地址详情", description = "根据地址ID获取地址详细信息")
    @GetMapping("/{addressId}")
    public Result<UserAddressVO> getAddressById(
            HttpServletRequest request,
            @Parameter(description = "地址ID") @PathVariable @NotNull Long addressId) {
        Long userId = getCurrentUserId(request);
        return userAddressService.getAddressById(userId, addressId);
    }
    
    /**
     * 获取默认地址
     */
    @Operation(summary = "获取默认地址", description = "获取当前用户的默认收货地址")
    @GetMapping("/default")
    public Result<UserAddressVO> getDefaultAddress(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return userAddressService.getDefaultAddress(userId);
    }
    
    /**
     * 添加新地址
     */
    @Operation(summary = "添加地址", description = "为当前用户添加新的收货地址")
    @PostMapping
    public Result<UserAddressVO> addAddress(
            HttpServletRequest request,
            @Valid @RequestBody UserAddressDTO addressDTO) {
        Long userId = getCurrentUserId(request);
        return userAddressService.addAddress(userId, addressDTO);
    }
    
    /**
     * 更新地址信息
     */
    @Operation(summary = "更新地址", description = "更新指定地址的信息")
    @PutMapping("/{addressId}")
    public Result<UserAddressVO> updateAddress(
            HttpServletRequest request,
            @Parameter(description = "地址ID") @PathVariable @NotNull Long addressId,
            @Valid @RequestBody UserAddressDTO addressDTO) {
        Long userId = getCurrentUserId(request);
        return userAddressService.updateAddress(userId, addressId, addressDTO);
    }
    
    /**
     * 删除地址
     */
    @Operation(summary = "删除地址", description = "删除指定的收货地址")
    @DeleteMapping("/{addressId}")
    public Result<Void> deleteAddress(
            HttpServletRequest request,
            @Parameter(description = "地址ID") @PathVariable @NotNull Long addressId) {
        Long userId = getCurrentUserId(request);
        return userAddressService.deleteAddress(userId, addressId);
    }
    
    /**
     * 设置默认地址
     */
    @Operation(summary = "设置默认地址", description = "将指定地址设置为默认收货地址")
    @PutMapping("/{addressId}/default")
    public Result<Void> setDefaultAddress(
            HttpServletRequest request,
            @Parameter(description = "地址ID") @PathVariable @NotNull Long addressId) {
        Long userId = getCurrentUserId(request);
        return userAddressService.setDefaultAddress(userId, addressId);
    }
    
    /**
     * 检查地址数量限制
     */
    @Operation(summary = "检查地址数量", description = "检查当前用户是否还能添加新地址")
    @GetMapping("/check-limit")
    public Result<Boolean> checkAddressLimit(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return userAddressService.checkAddressLimit(userId);
    }
    
    /**
     * 从请求中获取当前用户ID
     * @param request HTTP请求
     * @return 用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return jwtUtils.getUserIdFromToken(token);
    }
    
    /**
     * 从请求头中提取JWT令牌
     * @param request HTTP请求
     * @return JWT令牌
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}