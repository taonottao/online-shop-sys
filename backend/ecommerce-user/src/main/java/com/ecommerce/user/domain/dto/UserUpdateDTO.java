package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDate;

/**
 * 用户信息更新数据传输对象
 * 用于接收用户更新个人信息时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class UserUpdateDTO {

    /**
     * 用户ID
     * 必填，用于标识要更新的用户
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 昵称
     * 可选，长度1-50位
     */
    @Size(max = 50, message = "昵称长度不能超过50位")
    private String nickname;

    /**
     * 邮箱
     * 可选，必须是有效的邮箱格式
     */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100位")
    private String email;

    /**
     * 头像URL
     * 可选，长度不超过500位
     */
    @Size(max = 500, message = "头像URL长度不能超过500位")
    private String avatarUrl;

    /**
     * 性别
     * 可选，0-未知，1-男，2-女
     */
    @Min(value = 0, message = "性别值不正确")
    @Max(value = 2, message = "性别值不正确")
    private Integer gender;

    /**
     * 生日
     * 可选
     */
    private LocalDate birthday;

    /**
     * 个人简介
     * 可选，长度不超过200位
     */
    @Size(max = 200, message = "个人简介长度不能超过200位")
    private String bio;

    /**
     * 所在城市
     * 可选，长度不超过50位
     */
    @Size(max = 50, message = "所在城市长度不能超过50位")
    private String city;

    /**
     * 职业
     * 可选，长度不超过50位
     */
    @Size(max = 50, message = "职业长度不能超过50位")
    private String profession;

    // 手动添加getter方法（临时解决Lombok问题）
    public String getEmail() {
        return email;
    }

    public String getNickname() {
        return nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getGender() {
        return gender;
    }

    public LocalDate getBirthday() {
        return birthday;
    }
}