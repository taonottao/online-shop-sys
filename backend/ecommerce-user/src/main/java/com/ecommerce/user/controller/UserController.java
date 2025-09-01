package com.ecommerce.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.user.domain.dto.*;
import com.ecommerce.user.domain.vo.*;
import com.ecommerce.common.result.Result;
import com.ecommerce.user.service.UserService;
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
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用户控制器
 * 提供用户相关的REST API接口
 */
@Tag(name = "用户管理", description = "用户注册、登录、信息管理等接口")
@RestController
@RequestMapping("/api/user")
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 用户注册
     */
    @Operation(summary = "用户注册", description = "支持用户名+密码注册，可选绑定手机号和邮箱")
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }
    
    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "支持用户名/手机号/邮箱+密码登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        return userService.login(loginDTO);
    }
    
    /**
     * 短信验证码登录
     */
    @Operation(summary = "短信验证码登录", description = "使用手机号+短信验证码登录")
    @PostMapping("/sms-login")
    public Result<LoginVO> smsLogin(@Valid @RequestBody SmsLoginDTO smsLoginDTO) {
        return userService.smsLogin(smsLoginDTO);
    }
    
    /**
     * 刷新令牌
     */
    @Operation(summary = "刷新访问令牌", description = "使用刷新令牌获取新的访问令牌")
    @PostMapping("/refresh-token")
    public Result<TokenVO> refreshToken(@RequestBody @Valid RefreshTokenDTO refreshTokenDTO) {
        return userService.refreshToken(refreshTokenDTO.getRefreshToken());
    }
    
    /**
     * 用户注销
     */
    @Operation(summary = "用户注销", description = "注销当前登录用户")
    @PostMapping("/logout")
    @PreAuthorize("hasRole('USER')")
    public Result<Void> logout(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return userService.logout(userId);
    }
    
    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @GetMapping("/info")
    @PreAuthorize("hasRole('USER')")
    public Result<UserVO> getUserInfo(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        return userService.getUserInfo(userId);
    }
    
    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "更新当前用户的基本信息")
    @PutMapping("/info")
    @PreAuthorize("hasRole('USER')")
    public Result<UserVO> updateUserInfo(
            HttpServletRequest request,
            @Valid @RequestBody UserUpdateDTO updateDTO) {
        Long userId = getCurrentUserId(request);
        return userService.updateUserInfo(userId, updateDTO);
    }
    
    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "用户修改登录密码")
    @PutMapping("/password")
    @PreAuthorize("hasRole('USER')")
    public Result<Void> changePassword(
            HttpServletRequest request,
            @Valid @RequestBody ChangePasswordDTO changePasswordDTO) {
        Long userId = getCurrentUserId(request);
        return userService.changePassword(userId, changePasswordDTO);
    }
    
    /**
     * 重置密码
     */
    @Operation(summary = "重置密码", description = "通过手机号+短信验证码重置密码")
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO resetPasswordDTO) {
        return userService.resetPassword(resetPasswordDTO);
    }
    
    /**
     * 发送短信验证码
     */
    @Operation(summary = "发送短信验证码", description = "发送短信验证码，支持注册、登录、重置密码等场景")
    @PostMapping("/sms-code")
    public Result<Void> sendSmsCode(
            @Parameter(description = "手机号") @RequestParam @NotBlank String phone,
            @Parameter(description = "验证码类型：register-注册，login-登录，reset-重置密码") 
            @RequestParam @NotBlank String type) {
        return userService.sendSmsCode(phone, type);
    }
    
    /**
     * 检查用户名是否可用
     */
    @Operation(summary = "检查用户名可用性", description = "检查用户名是否已被注册")
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(
            @Parameter(description = "用户名") @RequestParam @NotBlank String username) {
        return userService.checkUsername(username);
    }
    
    /**
     * 检查手机号是否可用
     */
    @Operation(summary = "检查手机号可用性", description = "检查手机号是否已被注册")
    @GetMapping("/check-phone")
    public Result<Boolean> checkPhone(
            @Parameter(description = "手机号") @RequestParam @NotBlank String phone) {
        return userService.checkPhone(phone);
    }
    
    /**
     * 检查邮箱是否可用
     */
    @Operation(summary = "检查邮箱可用性", description = "检查邮箱是否已被注册")
    @GetMapping("/check-email")
    public Result<Boolean> checkEmail(
            @Parameter(description = "邮箱") @RequestParam @NotBlank String email) {
        return userService.checkEmail(email);
    }
    
    // ==================== 管理员接口 ====================
    
    /**
     * 分页查询用户列表（管理员）
     */
    @Operation(summary = "分页查询用户列表", description = "管理员查询用户列表，支持条件筛选")
    @GetMapping("/admin/list")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<IPage<UserVO>> getUserList(@Valid UserQueryDTO queryDTO) {
        return userService.getUserList(queryDTO);
    }
    
    /**
     * 冻结用户（管理员）
     */
    @Operation(summary = "冻结用户", description = "管理员冻结指定用户账户")
    @PutMapping("/admin/{userId}/freeze")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> freezeUser(
            @Parameter(description = "用户ID") @PathVariable @NotNull Long userId,
            @Parameter(description = "冻结原因") @RequestParam String reason) {
        return userService.freezeUser(userId, reason);
    }
    
    /**
     * 解冻用户（管理员）
     */
    @Operation(summary = "解冻用户", description = "管理员解冻指定用户账户")
    @PutMapping("/admin/{userId}/unfreeze")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> unfreezeUser(
            @Parameter(description = "用户ID") @PathVariable @NotNull Long userId) {
        return userService.unfreezeUser(userId);
    }
    
    /**
     * 根据用户ID获取用户信息（管理员）
     */
    @Operation(summary = "获取用户信息", description = "管理员根据用户ID获取用户详细信息")
    @GetMapping("/admin/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserVO> getUserById(
            @Parameter(description = "用户ID") @PathVariable @NotNull Long userId) {
        return userService.getUserInfo(userId);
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