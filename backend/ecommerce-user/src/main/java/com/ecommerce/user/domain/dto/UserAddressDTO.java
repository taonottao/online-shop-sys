package com.ecommerce.user.domain.dto;

import lombok.Data;

import javax.validation.constraints.*;

/**
 * 用户地址数据传输对象
 * 用于接收用户地址相关的请求数据
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
public class UserAddressDTO {

    /**
     * 收货人姓名
     * 必填，长度2-20位
     */
    @NotBlank(message = "收货人姓名不能为空")
    @Size(min = 2, max = 20, message = "收货人姓名长度必须在2-20位之间")
    private String receiverName;

    /**
     * 收货人手机号
     * 必填，必须是有效的手机号格式
     */
    @NotBlank(message = "收货人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String receiverPhone;

    /**
     * 省份
     * 必填
     */
    @NotBlank(message = "省份不能为空")
    private String province;

    /**
     * 城市
     * 必填
     */
    @NotBlank(message = "城市不能为空")
    private String city;

    /**
     * 区县
     * 必填
     */
    @NotBlank(message = "区县不能为空")
    private String district;

    /**
     * 详细地址
     * 必填，长度5-100位
     */
    @NotBlank(message = "详细地址不能为空")
    @Size(min = 5, max = 100, message = "详细地址长度必须在5-100位之间")
    private String detailAddress;

    /**
     * 邮政编码
     * 可选，如果提供必须是6位数字
     */
    @Pattern(regexp = "^\\d{6}$", message = "邮政编码必须是6位数字")
    private String postalCode;

    /**
     * 是否设为默认地址
     * 0-否，1-是
     */
    private Integer isDefault;

    /**
     * 地址标签
     * 可选，如：家、公司、学校等
     */
    @Size(max = 20, message = "地址标签长度不能超过20位")
    private String label;

    // 手动添加getter方法以解决Lombok问题
    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public String getProvince() {
        return province;
    }

    public String getCity() {
        return city;
    }

    public String getDistrict() {
        return district;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public String getLabel() {
        return label;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}