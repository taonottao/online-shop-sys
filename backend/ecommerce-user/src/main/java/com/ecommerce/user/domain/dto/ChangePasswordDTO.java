package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 修改密码数据传输对象
 * 用于接收修改密码请求数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class ChangePasswordDTO {

    /**
     * 原密码
     * 必填
     */
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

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
    public String getOldPassword() {
        return oldPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}