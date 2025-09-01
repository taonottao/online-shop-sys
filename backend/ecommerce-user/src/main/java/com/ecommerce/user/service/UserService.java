package com.ecommerce.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ecommerce.user.domain.dto.*;
import com.ecommerce.user.domain.vo.*;
import com.ecommerce.common.result.Result;

/**
 * 用户服务接口
 * 定义用户相关的业务操作方法
 */
public interface UserService {
    
    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    Result<UserVO> register(UserRegisterDTO registerDTO);
    
    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return 登录结果（包含令牌）
     */
    Result<LoginVO> login(UserLoginDTO loginDTO);
    
    /**
     * 短信验证码登录
     * @param smsLoginDTO 短信登录信息
     * @return 登录结果
     */
    Result<LoginVO> smsLogin(SmsLoginDTO smsLoginDTO);
    
    /**
     * 刷新令牌
     * @param refreshToken 刷新令牌
     * @return 新的访问令牌
     */
    Result<TokenVO> refreshToken(String refreshToken);
    
    /**
     * 用户注销
     * @param userId 用户ID
     * @return 注销结果
     */
    Result<Void> logout(Long userId);
    
    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    Result<UserVO> getUserInfo(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param updateDTO 更新信息
     * @return 更新结果
     */
    Result<UserVO> updateUserInfo(Long userId, UserUpdateDTO updateDTO);
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param changePasswordDTO 密码修改信息
     * @return 修改结果
     */
    Result<Void> changePassword(Long userId, ChangePasswordDTO changePasswordDTO);
    
    /**
     * 重置密码
     * @param resetPasswordDTO 密码重置信息
     * @return 重置结果
     */
    Result<Void> resetPassword(ResetPasswordDTO resetPasswordDTO);
    
    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param type 验证码类型（register/login/reset）
     * @return 发送结果
     */
    Result<Void> sendSmsCode(String phone, String type);
    
    /**
     * 验证短信验证码
     * @param phone 手机号
     * @param code 验证码
     * @param type 验证码类型
     * @return 验证结果
     */
    Result<Void> verifySmsCode(String phone, String code, String type);
    
    /**
     * 冻结用户账户
     * @param userId 用户ID
     * @param reason 冻结原因
     * @return 冻结结果
     */
    Result<Void> freezeUser(Long userId, String reason);
    
    /**
     * 解冻用户账户
     * @param userId 用户ID
     * @return 解冻结果
     */
    Result<Void> unfreezeUser(Long userId);
    
    /**
     * 分页查询用户列表（管理员功能）
     * @param queryDTO 查询条件
     * @return 用户分页列表
     */
    Result<IPage<UserVO>> getUserList(UserQueryDTO queryDTO);
    
    /**
     * 检查用户名是否可用
     * @param username 用户名
     * @return 是否可用
     */
    Result<Boolean> checkUsername(String username);
    
    /**
     * 检查手机号是否可用
     * @param phone 手机号
     * @return 是否可用
     */
    Result<Boolean> checkPhone(String phone);
    
    /**
     * 检查邮箱是否可用
     * @param email 邮箱
     * @return 是否可用
     */
    Result<Boolean> checkEmail(String email);
}