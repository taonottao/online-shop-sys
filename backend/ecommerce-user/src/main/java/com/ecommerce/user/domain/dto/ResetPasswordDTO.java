package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * 重置密码数据传输对象
 * 用于接收重置密码请求数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ResetPasswordDTO {

    /**
     * 手机号
     * 必填，必须是有效的手机号格式
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 短信验证码
     * 必填，4-6位数字
     */
    @NotBlank(message = "验证码不能为空")
    @Size(min = 4, max = 6, message = "验证码长度不正确")
    private String smsCode;

    /**
     * 新密码
     * 必填，长度6-20位
     */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20位之间")
    private String newPassword;

    /**
     * 确认新密码
     * 必填，必须与新密码一致
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    // 手动添加getter和setter方法以解决Lombok问题
    public String getPhone() {
        return phone;
    }

    public String getSmsCode() {
        return smsCode;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setSmsCode(String smsCode) {
        this.smsCode = smsCode;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}