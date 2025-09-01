package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDate;

/**
 * 用户注册数据传输对象
 * 用于接收用户注册时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class UserRegisterDTO {

    /**
     * 用户名
     * 必填，长度3-20位，只能包含字母、数字、下划线
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20位之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字、下划线")
    private String username;

    /**
     * 邮箱
     * 必填，必须是有效的邮箱格式
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 手机号
     * 必填，必须是有效的手机号格式
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 密码
     * 必填，长度6-20位
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20位之间")
    private String password;

    /**
     * 确认密码
     * 必填，必须与密码一致
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    /**
     * 昵称
     * 可选，长度1-50位
     */
    @Size(max = 50, message = "昵称长度不能超过50位")
    private String nickname;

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
     * 验证码
     * 必填，用于验证手机号或邮箱
     */
    @NotBlank(message = "验证码不能为空")
    @Size(min = 4, max = 6, message = "验证码长度不正确")
    private String verifyCode;

    /**
     * 验证码类型
     * 1-短信验证码，2-邮箱验证码
     */
    @NotNull(message = "验证码类型不能为空")
    @Min(value = 1, message = "验证码类型不正确")
    @Max(value = 2, message = "验证码类型不正确")
    private Integer verifyType;

    /**
     * 是否同意用户协议
     * 必须为true
     */
    @NotNull(message = "必须同意用户协议")
    @AssertTrue(message = "必须同意用户协议")
    private Boolean agreeTerms;

    // 手动添加getter方法以解决Lombok问题
    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public String getNickname() {
        return nickname;
    }

    public Integer getGender() {
        return gender;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public String getVerifyCode() {
        return verifyCode;
    }

    public Integer getVerifyType() {
        return verifyType;
    }

    public Boolean getAgreeTerms() {
        return agreeTerms;
    }
}