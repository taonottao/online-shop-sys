package com.ecommerce.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户信息视图对象
 * 用于返回用户信息给前端，不包含敏感信息
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class UserVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱
     * 脱敏处理，只显示部分字符
     */
    private String email;

    /**
     * 手机号
     * 脱敏处理，只显示部分字符
     */
    private String phone;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 性别
     * 0-未知，1-男，2-女
     */
    private Integer gender;

    /**
     * 性别描述
     */
    private String genderDesc;

    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthday;

    /**
     * 账户状态
     * 0-禁用，1-正常，2-锁定
     */
    private Integer status;

    /**
     * 账户状态描述
     */
    private String statusDesc;

    /**
     * 用户类型
     * 1-普通用户，2-VIP用户，3-企业用户
     */
    private Integer userType;

    /**
     * 用户类型描述
     */
    private String userTypeDesc;

    /**
     * 最后登录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;

    /**
     * 用户积分
     */
    private Integer points;

    /**
     * 用户余额
     * 单位：分
     */
    private Long balance;

    /**
     * 用户余额（元）
     * 格式化后的余额，单位：元
     */
    private String balanceYuan;

    /**
     * 注册时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 个人简介
     */
    private String bio;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 职业
     */
    private String profession;

    /**
     * 是否已实名认证
     */
    private Boolean isVerified;

    /**
     * 是否已绑定手机
     */
    private Boolean isPhoneBound;

    /**
     * 是否已绑定邮箱
     */
    private Boolean isEmailBound;

    /**
     * 用户等级
     */
    private Integer level;

    /**
     * 用户等级名称
     */
    private String levelName;

    /**
     * 关注数
     */
    private Integer followCount;

    /**
     * 粉丝数
     */
    private Integer fansCount;

    /**
     * 收藏数
     */
    private Integer favoriteCount;

    /**
     * 购买次数
     */
    private Integer orderCount;

    /**
     * 累计消费金额（元）
     */
    private String totalSpentYuan;
}