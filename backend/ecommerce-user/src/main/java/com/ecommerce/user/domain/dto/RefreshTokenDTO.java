package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 刷新令牌数据传输对象
 * 用于接收刷新令牌请求数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class RefreshTokenDTO {

    /**
     * 刷新令牌
     * 必填
     */
    @NotBlank(message = "刷新令牌不能为空")
    private String refreshToken;

    // 手动添加getter和setter方法以解决Lombok问题
    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}