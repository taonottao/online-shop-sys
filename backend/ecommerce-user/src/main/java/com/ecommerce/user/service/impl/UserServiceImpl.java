package com.ecommerce.user.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.user.domain.dto.*;
import com.ecommerce.user.domain.entity.User;
import com.ecommerce.user.domain.vo.LoginVO;
import com.ecommerce.user.domain.vo.TokenVO;
import com.ecommerce.user.domain.vo.UserVO;
import com.ecommerce.user.domain.enums.UserStatus;
import com.ecommerce.common.result.Result;
import com.ecommerce.user.mapper.UserMapper;
import com.ecommerce.user.service.UserService;
import com.ecommerce.user.utils.JwtUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 实现用户注册、登录、信息管理等核心业务逻辑
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // Redis键前缀
    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final String SMS_LIMIT_PREFIX = "sms:limit:";
    private static final String LOGIN_ATTEMPT_PREFIX = "login:attempt:";
    
    // 短信验证码有效期（分钟）
    private static final int SMS_CODE_EXPIRE_MINUTES = 5;
    // 短信发送限制（每分钟）
    private static final int SMS_SEND_LIMIT_PER_MINUTE = 1;
    // 登录失败锁定时间（分钟）
    private static final int LOGIN_LOCK_MINUTES = 15;
    // 最大登录失败次数
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    
    @Override
    public Result<UserVO> register(UserRegisterDTO registerDTO) {
        // 参数验证
        Result<Void> validationResult = validateRegisterDTO(registerDTO);
        if (!validationResult.isSuccess()) {
            return Result.error(validationResult.getMessage());
        }
        
        // 检查用户名是否已存在
        if (userMapper.existsByUsername(registerDTO.getUsername())) {
            return Result.error("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (StrUtil.isNotBlank(registerDTO.getPhone()) && userMapper.existsByPhone(registerDTO.getPhone())) {
            return Result.error("手机号已被注册");
        }
        
        // 检查邮箱是否已存在
        if (StrUtil.isNotBlank(registerDTO.getEmail()) && userMapper.existsByEmail(registerDTO.getEmail())) {
            return Result.error("邮箱已被注册");
        }
        
        // 验证短信验证码（如果是手机号注册）
        if (StrUtil.isNotBlank(registerDTO.getPhone())) {
            Result<Void> smsResult = verifySmsCode(registerDTO.getPhone(), registerDTO.getVerifyCode(), "register");
            if (!smsResult.isSuccess()) {
                return Result.error("短信验证码错误或已过期");
            }
        }
        
        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setStatus(UserStatus.ACTIVE.ordinal());
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        
        userMapper.insert(user);
        
        // 清除短信验证码
        if (StrUtil.isNotBlank(registerDTO.getPhone())) {
            redisTemplate.delete(SMS_CODE_PREFIX + registerDTO.getPhone());
        }
        
        UserVO userVO = convertToVO(user);
        return Result.success("注册成功", userVO);
    }
    
    @Override
    public Result<LoginVO> login(UserLoginDTO loginDTO) {
        // 参数验证
        if (StrUtil.isBlank(loginDTO.getAccount()) || StrUtil.isBlank(loginDTO.getPassword())) {
            return Result.error("用户名和密码不能为空");
        }
        
        // 检查登录失败次数
        String attemptKey = LOGIN_ATTEMPT_PREFIX + loginDTO.getAccount();
        Integer attempts = (Integer) redisTemplate.opsForValue().get(attemptKey);
        if (attempts != null && attempts >= MAX_LOGIN_ATTEMPTS) {
            return Result.error("登录失败次数过多，请" + LOGIN_LOCK_MINUTES + "分钟后再试");
        }
        
        // 查找用户
        User user = userMapper.findByUsernameOrPhoneOrEmail(loginDTO.getAccount());
        if (user == null) {
            // 记录登录失败次数
            recordLoginAttempt(loginDTO.getAccount());
            return Result.error("用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus().equals(UserStatus.FROZEN.ordinal())) {
            return Result.error("账户已被冻结，请联系客服");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            // 记录登录失败次数
            recordLoginAttempt(loginDTO.getAccount());
            return Result.error("用户名或密码错误");
        }
        
        // 登录成功，清除失败记录
        redisTemplate.delete(attemptKey);
        
        // 更新最后登录时间
        userMapper.updateLastLoginTime(user.getId());
        
        // 生成JWT令牌
        String accessToken = jwtUtils.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getUsername());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setUserInfo(convertToVO(user));
        
        return Result.success("登录成功", loginVO);
    }
    
    @Override
    public Result<LoginVO> smsLogin(SmsLoginDTO smsLoginDTO) {
        // 参数验证
        if (StrUtil.isBlank(smsLoginDTO.getPhone()) || StrUtil.isBlank(smsLoginDTO.getSmsCode())) {
            return Result.error("手机号和验证码不能为空");
        }
        
        // 验证短信验证码
        Result<Void> smsResult = verifySmsCode(smsLoginDTO.getPhone(), smsLoginDTO.getSmsCode(), "login");
        if (!smsResult.isSuccess()) {
            return Result.error("短信验证码错误或已过期");
        }
        
        // 查找用户
        User user = userMapper.findByPhone(smsLoginDTO.getPhone());
        if (user == null) {
            return Result.error("手机号未注册");
        }
        
        // 检查用户状态
        if (user.getStatus().equals(UserStatus.FROZEN.ordinal())) {
            return Result.error("账户已被冻结，请联系客服");
        }
        
        // 更新最后登录时间
        userMapper.updateLastLoginTime(user.getId());
        
        // 生成JWT令牌
        String accessToken = jwtUtils.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getUsername());
        
        // 清除短信验证码
        redisTemplate.delete(SMS_CODE_PREFIX + smsLoginDTO.getPhone());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setUserInfo(convertToVO(user));
        
        return Result.success("登录成功", loginVO);
    }
    
    @Override
    public Result<TokenVO> refreshToken(String refreshToken) {
        try {
            // 验证刷新令牌
            if (!jwtUtils.isValidTokenFormat(refreshToken) || !"refresh".equals(jwtUtils.getTokenTypeFromToken(refreshToken))) {
                return Result.error("刷新令牌无效");
            }
            
            // 从令牌中获取用户信息
            String username = jwtUtils.getUsernameFromToken(refreshToken);
            Long userId = jwtUtils.getUserIdFromToken(refreshToken);
            String role = jwtUtils.getRolesFromToken(refreshToken);
            
            // 生成新的访问令牌
            String newAccessToken = jwtUtils.generateAccessToken(userId, username, role);
            
            TokenVO tokenVO = new TokenVO();
            tokenVO.setAccessToken(newAccessToken);
            
            return Result.success("令牌刷新成功", tokenVO);
        } catch (Exception e) {
            return Result.error("刷新令牌失败");
        }
    }
    
    @Override
    public Result<Void> logout(Long userId) {
        // 这里可以将令牌加入黑名单，暂时简单返回成功
        // TODO: 实现令牌黑名单机制
        return Result.success("退出登录成功");
    }
    
    @Override
    public Result<UserVO> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        UserVO userVO = convertToVO(user);
        return Result.success(userVO);
    }
    
    @Override
    public Result<UserVO> updateUserInfo(Long userId, UserUpdateDTO updateDTO) {
        // 参数验证
        Result<Void> validationResult = validateUpdateDTO(updateDTO);
        if (!validationResult.isSuccess()) {
            return Result.error(validationResult.getMessage());
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 检查邮箱是否已被其他用户使用
        if (StrUtil.isNotBlank(updateDTO.getEmail()) && !updateDTO.getEmail().equals(user.getEmail())) {
            if (userMapper.existsByEmail(updateDTO.getEmail())) {
                return Result.error("邮箱已被其他用户使用");
            }
        }
        
        // 更新用户信息
        User updateUser = new User();
        updateUser.setId(userId);
        if (StrUtil.isNotBlank(updateDTO.getNickname())) {
            updateUser.setNickname(updateDTO.getNickname());
        }
        if (StrUtil.isNotBlank(updateDTO.getEmail())) {
            updateUser.setEmail(updateDTO.getEmail());
        }
        if (updateDTO.getGender() != null) {
            updateUser.setGender(updateDTO.getGender());
        }
        if (updateDTO.getBirthday() != null) {
            updateUser.setBirthday(updateDTO.getBirthday());
        }
        if (StrUtil.isNotBlank(updateDTO.getAvatarUrl())) {
            updateUser.setAvatar(updateDTO.getAvatarUrl());
        }
        updateUser.setUpdatedTime(LocalDateTime.now());
        
        userMapper.updateById(updateUser);
        
        // 返回更新后的用户信息
        User updatedUser = userMapper.selectById(userId);
        UserVO userVO = convertToVO(updatedUser);
        return Result.success("用户信息更新成功", userVO);
    }
    
    @Override
    public Result<Void> changePassword(Long userId, ChangePasswordDTO changePasswordDTO) {
        // 参数验证
        if (StrUtil.isBlank(changePasswordDTO.getOldPassword()) || StrUtil.isBlank(changePasswordDTO.getNewPassword())) {
            return Result.error("旧密码和新密码不能为空");
        }
        
        if (changePasswordDTO.getNewPassword().length() < 6 || changePasswordDTO.getNewPassword().length() > 20) {
            return Result.error("新密码长度必须在6-20位之间");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            return Result.error("旧密码错误");
        }
        
        // 检查新密码是否与旧密码相同
        if (passwordEncoder.matches(changePasswordDTO.getNewPassword(), user.getPassword())) {
            return Result.error("新密码不能与旧密码相同");
        }
        
        // 更新密码
        String encodedPassword = passwordEncoder.encode(changePasswordDTO.getNewPassword());
        userMapper.updatePassword(userId, encodedPassword);
        
        return Result.success("密码修改成功");
    }
    
    @Override
    public Result<Void> resetPassword(ResetPasswordDTO resetPasswordDTO) {
        // 参数验证
        if (StrUtil.isBlank(resetPasswordDTO.getPhone()) || StrUtil.isBlank(resetPasswordDTO.getSmsCode()) 
                || StrUtil.isBlank(resetPasswordDTO.getNewPassword())) {
            return Result.error("手机号、验证码和新密码不能为空");
        }
        
        if (resetPasswordDTO.getNewPassword().length() < 6 || resetPasswordDTO.getNewPassword().length() > 20) {
            return Result.error("新密码长度必须在6-20位之间");
        }
        
        // 验证短信验证码
        Result<Void> smsResult = verifySmsCode(resetPasswordDTO.getPhone(), resetPasswordDTO.getSmsCode(), "reset");
        if (!smsResult.isSuccess()) {
            return Result.error("短信验证码错误或已过期");
        }
        
        // 查找用户
        User user = userMapper.findByPhone(resetPasswordDTO.getPhone());
        if (user == null) {
            return Result.error("手机号未注册");
        }
        
        // 更新密码
        String encodedPassword = passwordEncoder.encode(resetPasswordDTO.getNewPassword());
        userMapper.updatePassword(user.getId(), encodedPassword);
        
        // 清除短信验证码
        redisTemplate.delete(SMS_CODE_PREFIX + resetPasswordDTO.getPhone());
        
        return Result.success("密码重置成功");
    }
    
    @Override
    public Result<Void> sendSmsCode(String phone, String type) {
        // 验证手机号格式
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("手机号格式不正确");
        }
        
        // 检查发送频率限制
        String limitKey = SMS_LIMIT_PREFIX + phone;
        if (redisTemplate.hasKey(limitKey)) {
            return Result.error("发送过于频繁，请稍后再试");
        }
        
        // 生成6位数字验证码
        String smsCode = RandomUtil.randomNumbers(6);
        
        // 存储验证码到Redis
        String codeKey = SMS_CODE_PREFIX + phone;
        redisTemplate.opsForValue().set(codeKey, smsCode, SMS_CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        // 设置发送频率限制
        redisTemplate.opsForValue().set(limitKey, "1", 1, TimeUnit.MINUTES);
        
        // TODO: 调用短信服务发送验证码
        // smsService.sendCode(phone, smsCode);
        
        // 开发环境下打印验证码（生产环境需要删除）
        System.out.println("短信验证码[" + phone + "]: " + smsCode);
        
        return Result.success("验证码发送成功");
    }
    
    @Override
    public Result<Void> verifySmsCode(String phone, String code, String type) {
        String codeKey = SMS_CODE_PREFIX + phone;
        String storedCode = (String) redisTemplate.opsForValue().get(codeKey);
        
        boolean isValid = StrUtil.isNotBlank(storedCode) && storedCode.equals(code);
        if (isValid) {
            // 验证成功后删除验证码
            redisTemplate.delete(codeKey);
            return Result.success("验证码验证成功");
        } else {
            return Result.error("验证码错误或已过期");
        }
    }
    
    @Override
    public Result<Void> freezeUser(Long userId, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getStatus().equals(UserStatus.FROZEN.ordinal())) {
            return Result.error("用户已被冻结");
        }
        
        userMapper.updateUserStatus(userId, UserStatus.FROZEN.ordinal());
        return Result.success("用户冻结成功");
    }
    
    @Override
    public Result<Void> unfreezeUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getStatus().equals(UserStatus.ACTIVE.ordinal())) {
            return Result.error("用户未被冻结");
        }
        
        userMapper.updateUserStatus(userId, UserStatus.ACTIVE.ordinal());
        return Result.success("用户解冻成功");
    }
    
    @Override
    public Result<IPage<UserVO>> getUserList(UserQueryDTO queryDTO) {
        // TODO: 实现用户列表查询
        return Result.error("功能暂未实现");
    }
    
    @Override
    public Result<Boolean> checkUsername(String username) {
        boolean exists = userMapper.existsByUsername(username);
        return Result.success(!exists);
    }
    
    @Override
    public Result<Boolean> checkPhone(String phone) {
        boolean exists = userMapper.existsByPhone(phone);
        return Result.success(!exists);
    }
    
    @Override
    public Result<Boolean> checkEmail(String email) {
        boolean exists = userMapper.existsByEmail(email);
        return Result.success(!exists);
    }
    
    /**
     * 验证注册DTO参数
     * @param registerDTO 注册DTO
     * @return 验证结果
     */
    private Result<Void> validateRegisterDTO(UserRegisterDTO registerDTO) {
        if (StrUtil.isBlank(registerDTO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        
        if (registerDTO.getUsername().length() < 3 || registerDTO.getUsername().length() > 20) {
            return Result.error("用户名长度必须在3-20位之间");
        }
        
        if (!registerDTO.getUsername().matches("^[a-zA-Z0-9_]+$")) {
            return Result.error("用户名只能包含字母、数字和下划线");
        }
        
        if (StrUtil.isBlank(registerDTO.getPassword())) {
            return Result.error("密码不能为空");
        }
        
        if (registerDTO.getPassword().length() < 6 || registerDTO.getPassword().length() > 20) {
            return Result.error("密码长度必须在6-20位之间");
        }
        
        // 验证手机号格式（如果提供）
        if (StrUtil.isNotBlank(registerDTO.getPhone()) && !registerDTO.getPhone().matches("^1[3-9]\\d{9}$")) {
            return Result.error("手机号格式不正确");
        }
        
        // 验证邮箱格式（如果提供）
        if (StrUtil.isNotBlank(registerDTO.getEmail()) && !registerDTO.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return Result.error("邮箱格式不正确");
        }
        
        return Result.success();
    }
    
    /**
     * 验证更新DTO参数
     * @param updateDTO 更新DTO
     * @return 验证结果
     */
    private Result<Void> validateUpdateDTO(UserUpdateDTO updateDTO) {
        // 验证昵称长度（如果提供）
        if (StrUtil.isNotBlank(updateDTO.getNickname()) && updateDTO.getNickname().length() > 50) {
            return Result.error("昵称长度不能超过50个字符");
        }
        
        // 验证邮箱格式（如果提供）
        if (StrUtil.isNotBlank(updateDTO.getEmail()) && !updateDTO.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return Result.error("邮箱格式不正确");
        }
        
        return Result.success(null);
    }
    
    /**
     * 记录登录失败次数
     * @param username 用户名
     */
    private void recordLoginAttempt(String username) {
        String attemptKey = LOGIN_ATTEMPT_PREFIX + username;
        Integer attempts = (Integer) redisTemplate.opsForValue().get(attemptKey);
        attempts = attempts == null ? 1 : attempts + 1;
        redisTemplate.opsForValue().set(attemptKey, attempts, LOGIN_LOCK_MINUTES, TimeUnit.MINUTES);
    }
    

    
    /**
     * 将User实体转换为UserVO
     * @param user 用户实体
     * @return 用户VO
     */
    private UserVO convertToVO(User user) {
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        // 不返回密码等敏感信息
        return userVO;
    }
}