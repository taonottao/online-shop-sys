package com.ecommerce.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志实体类
 * 对应数据库表：operation_logs
 * 用于记录系统的操作日志
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operation_logs")
public class OperationLog extends BaseEntity {

    /**
     * 操作用户ID
     * 关联用户表，可为空（匿名操作）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 操作用户名
     * 冗余存储，便于查询
     */
    @TableField("username")
    private String username;

    /**
     * 操作模块
     * 如：用户管理、商品管理、订单管理等
     */
    @TableField("module")
    private String module;

    /**
     * 操作类型
     * 如：新增、修改、删除、查询、登录、登出等
     */
    @TableField("operation_type")
    private String operationType;

    /**
     * 操作描述
     * 具体的操作内容描述
     */
    @TableField("description")
    private String description;

    /**
     * 请求方法
     * HTTP请求方法：GET、POST、PUT、DELETE等
     */
    @TableField("method")
    private String method;

    /**
     * 请求URL
     * 完整的请求地址
     */
    @TableField("url")
    private String url;

    /**
     * 请求参数
     * JSON格式存储请求参数
     */
    @TableField("params")
    private String params;

    /**
     * 返回结果
     * JSON格式存储返回结果（可能很大，建议限制长度）
     */
    @TableField("result")
    private String result;

    /**
     * 操作状态
     * 0-失败，1-成功
     */
    @TableField("status")
    private Integer status;

    /**
     * 错误信息
     * 操作失败时的错误描述
     */
    @TableField("error_msg")
    private String errorMsg;

    /**
     * 执行时间（毫秒）
     * 操作的执行耗时
     */
    @TableField("execution_time")
    private Long executionTime;

    /**
     * 操作IP
     * 发起操作的客户端IP地址
     */
    @TableField("ip")
    private String ip;

    /**
     * 用户代理
     * 客户端的User-Agent信息
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 操作地点
     * 根据IP解析的地理位置
     */
    @TableField("location")
    private String location;

    /**
     * 业务ID
     * 关联的业务数据ID，便于追踪
     */
    @TableField("business_id")
    private Long businessId;

    /**
     * 业务类型
     * 关联的业务数据类型
     */
    @TableField("business_type")
    private String businessType;
}