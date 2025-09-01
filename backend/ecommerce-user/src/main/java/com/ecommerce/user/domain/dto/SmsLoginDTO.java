package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * 短信登录数据传输对象
 * 用于接收短信验证码登录请求数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class SmsLoginDTO {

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

    // 手动添加getter方法以解决Lombok问题
    public String getPhone() {
        return phone;
    }

    public String getSmsCode() {
        return smsCode;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setSmsCode(String smsCode) {
        this.smsCode = smsCode;
    }
}