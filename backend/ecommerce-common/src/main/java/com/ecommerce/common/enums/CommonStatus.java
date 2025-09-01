package com.ecommerce.common.enums;

/**
 * 通用状态枚举
 * 定义系统中通用的状态类型
 * 
 * @author ecommerce-system
 * @since 2024
 */
public enum CommonStatus {

    /**
     * 启用状态
     */
    ENABLED(1, "启用", "正常可用状态"),

    /**
     * 禁用状态
     */
    DISABLED(0, "禁用", "不可用状态"),

    /**
     * 激活状态
     */
    ACTIVE(1, "激活", "已激活状态"),

    /**
     * 未激活状态
     */
    INACTIVE(0, "未激活", "未激活状态"),

    /**
     * 显示状态
     */
    VISIBLE(1, "显示", "可见状态"),

    /**
     * 隐藏状态
     */
    HIDDEN(0, "隐藏", "隐藏状态"),

    /**
     * 有效状态
     */
    VALID(1, "有效", "有效状态"),

    /**
     * 无效状态
     */
    INVALID(0, "无效", "无效状态"),

    /**
     * 成功状态
     */
    SUCCESS(1, "成功", "操作成功"),

    /**
     * 失败状态
     */
    FAILED(0, "失败", "操作失败"),

    /**
     * 是
     */
    YES(1, "是", "肯定状态"),

    /**
     * 否
     */
    NO(0, "否", "否定状态");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态名称
     */
    private final String name;

    /**
     * 状态描述
     */
    private final String description;
    
    /**
     * 构造器
     * 
     * @param code 状态码
     * @param name 状态名称
     * @param description 状态描述
     */
    CommonStatus(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
    
    /**
     * 获取状态码
     * 
     * @return 状态码
     */
    public Integer getCode() {
        return code;
    }
    
    /**
     * 获取状态名称
     * 
     * @return 状态名称
     */
    public String getName() {
        return name;
    }
    
    /**
     * 获取状态描述
     * 
     * @return 状态描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static CommonStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CommonStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 根据名称获取枚举
     * 
     * @param name 状态名称
     * @return 对应的枚举，如果不存在则返回null
     */
    public static CommonStatus getByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        for (CommonStatus status : values()) {
            if (status.getName().equals(name.trim())) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为启用状态
     * 
     * @return 是否启用
     */
    public boolean isEnabled() {
        return this == ENABLED;
    }

    /**
     * 判断是否为禁用状态
     * 
     * @return 是否禁用
     */
    public boolean isDisabled() {
        return this == DISABLED;
    }

    /**
     * 判断是否为激活状态
     * 
     * @return 是否激活
     */
    public boolean isActive() {
        return this == ACTIVE;
    }

    /**
     * 判断是否为未激活状态
     * 
     * @return 是否未激活
     */
    public boolean isInactive() {
        return this == INACTIVE;
    }

    /**
     * 判断是否为显示状态
     * 
     * @return 是否显示
     */
    public boolean isVisible() {
        return this == VISIBLE;
    }

    /**
     * 判断是否为隐藏状态
     * 
     * @return 是否隐藏
     */
    public boolean isHidden() {
        return this == HIDDEN;
    }

    /**
     * 判断是否为有效状态
     * 
     * @return 是否有效
     */
    public boolean isValid() {
        return this == VALID;
    }

    /**
     * 判断是否为无效状态
     * 
     * @return 是否无效
     */
    public boolean isInvalid() {
        return this == INVALID;
    }

    /**
     * 判断是否为成功状态
     * 
     * @return 是否成功
     */
    public boolean isSuccess() {
        return this == SUCCESS;
    }

    /**
     * 判断是否为失败状态
     * 
     * @return 是否失败
     */
    public boolean isFailed() {
        return this == FAILED;
    }

    /**
     * 判断是否为肯定状态
     * 
     * @return 是否为是
     */
    public boolean isYes() {
        return this == YES;
    }

    /**
     * 判断是否为否定状态
     * 
     * @return 是否为否
     */
    public boolean isNo() {
        return this == NO;
    }

    /**
     * 判断是否为正向状态（值为1的状态）
     * 
     * @return 是否为正向状态
     */
    public boolean isPositive() {
        return this.code == 1;
    }

    /**
     * 判断是否为负向状态（值为0的状态）
     * 
     * @return 是否为负向状态
     */
    public boolean isNegative() {
        return this.code == 0;
    }

    /**
     * 获取相反的状态
     * 
     * @return 相反的状态，如果没有对应的相反状态则返回null
     */
    public CommonStatus getOpposite() {
        switch (this) {
            case ENABLED:
                return DISABLED;
            case DISABLED:
                return ENABLED;
            case ACTIVE:
                return INACTIVE;
            case INACTIVE:
                return ACTIVE;
            case VISIBLE:
                return HIDDEN;
            case HIDDEN:
                return VISIBLE;
            case VALID:
                return INVALID;
            case INVALID:
                return VALID;
            case SUCCESS:
                return FAILED;
            case FAILED:
                return SUCCESS;
            case YES:
                return NO;
            case NO:
                return YES;
            default:
                return null;
        }
    }

    /**
     * 根据布尔值获取对应的状态
     * 
     * @param value 布尔值
     * @param positiveStatus 正向状态
     * @param negativeStatus 负向状态
     * @return 对应的状态
     */
    public static CommonStatus fromBoolean(Boolean value, CommonStatus positiveStatus, CommonStatus negativeStatus) {
        if (value == null) {
            return null;
        }
        return value ? positiveStatus : negativeStatus;
    }

    /**
     * 转换为布尔值
     * 
     * @return 布尔值，正向状态返回true，负向状态返回false
     */
    public Boolean toBoolean() {
        return this.code == 1;
    }

    /**
     * 获取状态描述信息
     * 
     * @param code 状态码
     * @return 状态描述，如果不存在则返回"未知状态"
     */
    public static String getDescription(Integer code) {
        CommonStatus status = getByCode(code);
        return status != null ? status.getDescription() : "未知状态";
    }
}