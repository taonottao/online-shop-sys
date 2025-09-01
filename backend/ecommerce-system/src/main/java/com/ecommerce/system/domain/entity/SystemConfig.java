package com.ecommerce.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体类
 * 对应数据库表：system_configs
 * 用于存储系统的各种配置参数
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_configs")
public class SystemConfig extends BaseEntity {

    /**
     * 配置键
     * 配置项的唯一标识
     */
    @TableField("config_key")
    private String configKey;

    /**
     * 配置值
     * 配置项的具体值
     */
    @TableField("config_value")
    private String configValue;

    /**
     * 配置名称
     * 配置项的显示名称
     */
    @TableField("config_name")
    private String configName;

    /**
     * 配置分组
     * 用于对配置项进行分类管理
     */
    @TableField("config_group")
    private String configGroup;

    /**
     * 配置描述
     * 配置项的详细说明
     */
    @TableField("description")
    private String description;

    /**
     * 配置类型
     * 1-字符串，2-数字，3-布尔值，4-JSON，5-文件路径
     */
    @TableField("config_type")
    private Integer configType;

    /**
     * 是否系统配置
     * true-系统配置（不可删除），false-用户配置
     */
    @TableField("is_system")
    private Boolean isSystem;

    /**
     * 是否启用
     * true-启用，false-禁用
     */
    @TableField("is_enabled")
    private Boolean isEnabled;

    /**
     * 排序号
     * 数值越小排序越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}