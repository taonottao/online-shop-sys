package com.ecommerce.user.service.impl;

import com.ecommerce.user.domain.entity.User;
import com.ecommerce.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Spring Security用户详情服务实现
 * 用于JWT认证时加载用户信息
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 根据用户名查询用户
        User user = userMapper.findByUsername(username);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        // 检查用户状态
        if ("FROZEN".equals(user.getStatus())) {
            throw new UsernameNotFoundException("用户已被冻结: " + username);
        }
        
        // 构建用户权限
        Collection<GrantedAuthority> authorities = buildUserAuthorities(user.getRole());
        
        // 返回Spring Security的UserDetails对象
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            "ACTIVE".equals(user.getStatus()), // enabled
            true, // accountNonExpired
            true, // credentialsNonExpired
            !"FROZEN".equals(user.getStatus()), // accountNonLocked
            authorities
        );
    }
    
    /**
     * 构建用户权限列表
     * @param role 用户角色
     * @return 权限列表
     */
    private Collection<GrantedAuthority> buildUserAuthorities(String role) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // 添加角色权限
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        
        // 根据角色添加具体权限
        switch (role) {
            case "ADMIN":
                authorities.add(new SimpleGrantedAuthority("user:read"));
                authorities.add(new SimpleGrantedAuthority("user:write"));
                authorities.add(new SimpleGrantedAuthority("user:delete"));
                authorities.add(new SimpleGrantedAuthority("admin:read"));
                authorities.add(new SimpleGrantedAuthority("admin:write"));
                break;
            case "USER":
                authorities.add(new SimpleGrantedAuthority("user:read"));
                authorities.add(new SimpleGrantedAuthority("user:write"));
                break;
            default:
                authorities.add(new SimpleGrantedAuthority("user:read"));
                break;
        }
        
        return authorities;
    }
    
    /**
     * 根据用户ID加载用户详情
     * @param userId 用户ID
     * @return 用户详情
     */
    public UserDetails loadUserByUserId(Long userId) {
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + userId);
        }
        
        return loadUserByUsername(user.getUsername());
    }
    
    /**
     * 根据手机号加载用户详情
     * @param phone 手机号
     * @return 用户详情
     */
    public UserDetails loadUserByPhone(String phone) {
        User user = userMapper.findByPhone(phone);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + phone);
        }
        
        return loadUserByUsername(user.getUsername());
    }
    
    /**
     * 根据邮箱加载用户详情
     * @param email 邮箱
     * @return 用户详情
     */
    public UserDetails loadUserByEmail(String email) {
        User user = userMapper.findByEmail(email);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + email);
        }
        
        return loadUserByUsername(user.getUsername());
    }
}