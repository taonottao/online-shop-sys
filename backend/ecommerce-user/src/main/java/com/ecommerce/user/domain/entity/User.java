package com.ecommerce.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecommerce.common.domain.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：users
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class User extends BaseEntity {

    /**
     * 用户名
     * 唯一标识，用于登录
     */
    @TableField("username")
    private String username;

    /**
     * 邮箱
     * 唯一标识，用于登录和找回密码
     */
    @TableField("email")
    private String email;

    /**
     * 手机号
     * 唯一标识，用于登录和验证
     */
    @TableField("phone")
    private String phone;

    /**
     * 密码
     * 存储加密后的密码
     */
    @TableField("password")
    private String password;

    /**
     * 昵称
     * 用户显示名称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 头像URL
     * 用户头像图片地址
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 性别
     * 0-未知，1-男，2-女
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 生日
     */
    @TableField("birthday")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthday;

    /**
     * 账户状态
     * 0-正常，1-禁用，2-锁定
     */
    @TableField("status")
    private Integer status;

    /**
     * 用户类型
     * 0-普通用户，1-VIP用户，2-企业用户
     */
    @TableField("user_type")
    private Integer userType;

    /**
     * 用户角色
     * USER-普通用户，ADMIN-管理员
     */
    @TableField("role")
    private String role;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    @TableField("last_login_ip")
    private String lastLoginIp;

    /**
     * 用户积分
     */
    @TableField("points")
    private Integer points;

    /**
     * 用户余额（分）
     * 使用分为单位避免精度问题
     */
    @TableField("balance")
    private Long balance;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    // 手动添加getter方法（临时解决Lombok问题）
    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Integer getStatus() {
        return status;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}