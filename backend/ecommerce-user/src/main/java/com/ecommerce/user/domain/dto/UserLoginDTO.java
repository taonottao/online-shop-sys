package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 用户登录数据传输对象
 * 用于接收用户登录时提交的数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class UserLoginDTO {

    /**
     * 登录账号
     * 可以是用户名、邮箱或手机号
     */
    @NotBlank(message = "登录账号不能为空")
    @Size(max = 50, message = "登录账号长度不能超过50位")
    private String account;

    /**
     * 密码
     * 必填，长度6-20位
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20位之间")
    private String password;

    /**
     * 验证码
     * 可选，当需要验证码时必填
     */
    private String captcha;

    /**
     * 验证码标识
     * 用于标识验证码的唯一性
     */
    private String captchaKey;

    /**
     * 是否记住我
     * 默认false，如果为true则延长登录有效期
     */
    private Boolean rememberMe = false;

    /**
     * 登录类型
     * 1-密码登录，2-短信验证码登录，3-邮箱验证码登录
     */
    private Integer loginType = 1;

    /**
     * 客户端类型
     * 1-Web，2-Android，3-iOS，4-小程序
     */
    private Integer clientType = 1;
}