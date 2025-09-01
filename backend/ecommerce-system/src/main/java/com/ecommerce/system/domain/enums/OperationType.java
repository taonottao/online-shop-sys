package com.ecommerce.system.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作类型枚举
 * 定义系统中各种操作类型，用于操作日志记录
 * 
 * @author ecommerce-system
 * @since 2024
 */
@Getter
@AllArgsConstructor
public enum OperationType {

    /**
     * 查询操作
     */
    SELECT(1, "查询", "SELECT"),

    /**
     * 新增操作
     */
    INSERT(2, "新增", "INSERT"),

    /**
     * 更新操作
     */
    UPDATE(3, "更新", "UPDATE"),

    /**
     * 删除操作
     */
    DELETE(4, "删除", "DELETE"),

    /**
     * 登录操作
     */
    LOGIN(5, "登录", "LOGIN"),

    /**
     * 登出操作
     */
    LOGOUT(6, "登出", "LOGOUT"),

    /**
     * 注册操作
     */
    REGISTER(7, "注册", "REGISTER"),

    /**
     * 重置密码
     */
    RESET_PASSWORD(8, "重置密码", "RESET_PASSWORD"),

    /**
     * 修改密码
     */
    CHANGE_PASSWORD(9, "修改密码", "CHANGE_PASSWORD"),

    /**
     * 上传文件
     */
    UPLOAD(10, "上传", "UPLOAD"),

    /**
     * 下载文件
     */
    DOWNLOAD(11, "下载", "DOWNLOAD"),

    /**
     * 导入数据
     */
    IMPORT(12, "导入", "IMPORT"),

    /**
     * 导出数据
     */
    EXPORT(13, "导出", "EXPORT"),

    /**
     * 审核操作
     */
    AUDIT(14, "审核", "AUDIT"),

    /**
     * 发布操作
     */
    PUBLISH(15, "发布", "PUBLISH"),

    /**
     * 下架操作
     */
    UNPUBLISH(16, "下架", "UNPUBLISH"),

    /**
     * 启用操作
     */
    ENABLE(17, "启用", "ENABLE"),

    /**
     * 禁用操作
     */
    DISABLE(18, "禁用", "DISABLE"),

    /**
     * 锁定操作
     */
    LOCK(19, "锁定", "LOCK"),

    /**
     * 解锁操作
     */
    UNLOCK(20, "解锁", "UNLOCK"),

    /**
     * 支付操作
     */
    PAYMENT(21, "支付", "PAYMENT"),

    /**
     * 退款操作
     */
    REFUND(22, "退款", "REFUND"),

    /**
     * 发货操作
     */
    SHIP(23, "发货", "SHIP"),

    /**
     * 收货操作
     */
    RECEIVE(24, "收货", "RECEIVE"),

    /**
     * 评价操作
     */
    REVIEW(25, "评价", "REVIEW"),

    /**
     * 取消操作
     */
    CANCEL(26, "取消", "CANCEL"),

    /**
     * 配置操作
     */
    CONFIG(27, "配置", "CONFIG"),

    /**
     * 备份操作
     */
    BACKUP(28, "备份", "BACKUP"),

    /**
     * 恢复操作
     */
    RESTORE(29, "恢复", "RESTORE"),

    /**
     * 清理操作
     */
    CLEAN(30, "清理", "CLEAN");

    /**
     * 操作码
     */
    private final Integer code;

    /**
     * 操作名称
     */
    private final String name;

    /**
     * 操作标识
     */
    private final String identifier;

    /**
     * 根据操作码获取枚举
     * 
     * @param code 操作码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static OperationType getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OperationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据标识获取枚举
     * 
     * @param identifier 操作标识
     * @return 对应的枚举，如果不存在则返回null
     */
    public static OperationType getByIdentifier(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        for (OperationType type : values()) {
            if (type.getIdentifier().equalsIgnoreCase(identifier.trim())) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为数据库操作
     * 
     * @return 是否为数据库操作
     */
    public boolean isDatabaseOperation() {
        return this == SELECT || this == INSERT || this == UPDATE || this == DELETE;
    }

    /**
     * 判断是否为认证操作
     * 
     * @return 是否为认证操作
     */
    public boolean isAuthOperation() {
        return this == LOGIN || this == LOGOUT || this == REGISTER || 
               this == RESET_PASSWORD || this == CHANGE_PASSWORD;
    }

    /**
     * 判断是否为文件操作
     * 
     * @return 是否为文件操作
     */
    public boolean isFileOperation() {
        return this == UPLOAD || this == DOWNLOAD || this == IMPORT || this == EXPORT;
    }

    /**
     * 判断是否为状态操作
     * 
     * @return 是否为状态操作
     */
    public boolean isStatusOperation() {
        return this == AUDIT || this == PUBLISH || this == UNPUBLISH || 
               this == ENABLE || this == DISABLE || this == LOCK || this == UNLOCK;
    }

    /**
     * 判断是否为业务操作
     * 
     * @return 是否为业务操作
     */
    public boolean isBusinessOperation() {
        return this == PAYMENT || this == REFUND || this == SHIP || 
               this == RECEIVE || this == REVIEW || this == CANCEL;
    }

    /**
     * 判断是否为系统操作
     * 
     * @return 是否为系统操作
     */
    public boolean isSystemOperation() {
        return this == CONFIG || this == BACKUP || this == RESTORE || this == CLEAN;
    }

    /**
     * 判断是否为写操作
     * 
     * @return 是否为写操作
     */
    public boolean isWriteOperation() {
        return this != SELECT && this != DOWNLOAD;
    }

    /**
     * 判断是否为读操作
     * 
     * @return 是否为读操作
     */
    public boolean isReadOperation() {
        return this == SELECT || this == DOWNLOAD;
    }

    /**
     * 判断是否为敏感操作
     * 
     * @return 是否为敏感操作
     */
    public boolean isSensitiveOperation() {
        return this == DELETE || this == RESET_PASSWORD || this == CHANGE_PASSWORD ||
               this == DISABLE || this == LOCK || this == REFUND || this == CANCEL ||
               this == BACKUP || this == RESTORE || this == CLEAN;
    }

    /**
     * 判断是否需要记录详细日志
     * 
     * @return 是否需要记录详细日志
     */
    public boolean needDetailLog() {
        return isSensitiveOperation() || isBusinessOperation() || isAuthOperation();
    }

    /**
     * 获取操作风险等级
     * 
     * @return 风险等级（1-5，数字越大风险越高）
     */
    public Integer getRiskLevel() {
        switch (this) {
            case DELETE:
            case CLEAN:
            case RESTORE:
                return 5; // 最高风险
            case RESET_PASSWORD:
            case DISABLE:
            case LOCK:
            case REFUND:
                return 4; // 高风险
            case UPDATE:
            case CHANGE_PASSWORD:
            case CANCEL:
            case BACKUP:
                return 3; // 中等风险
            case INSERT:
            case ENABLE:
            case UNLOCK:
            case PAYMENT:
            case SHIP:
                return 2; // 低风险
            case SELECT:
            case LOGIN:
            case LOGOUT:
            case DOWNLOAD:
            case RECEIVE:
            case REVIEW:
            default:
                return 1; // 最低风险
        }
    }

    /**
     * 获取操作颜色
     * 用于前端显示
     * 
     * @return 操作颜色
     */
    public String getColor() {
        switch (getRiskLevel()) {
            case 5:
                return "#f5222d"; // 红色
            case 4:
                return "#fa541c"; // 橙红色
            case 3:
                return "#faad14"; // 黄色
            case 2:
                return "#1890ff"; // 蓝色
            case 1:
            default:
                return "#52c41a"; // 绿色
        }
    }

    /**
     * 获取操作图标
     * 用于前端显示
     * 
     * @return 操作图标
     */
    public String getIcon() {
        switch (this) {
            case SELECT:
                return "search";
            case INSERT:
                return "plus";
            case UPDATE:
                return "edit";
            case DELETE:
                return "delete";
            case LOGIN:
                return "login";
            case LOGOUT:
                return "logout";
            case REGISTER:
                return "user-add";
            case RESET_PASSWORD:
            case CHANGE_PASSWORD:
                return "key";
            case UPLOAD:
                return "upload";
            case DOWNLOAD:
                return "download";
            case IMPORT:
                return "import";
            case EXPORT:
                return "export";
            case AUDIT:
                return "audit";
            case PUBLISH:
                return "eye";
            case UNPUBLISH:
                return "eye-invisible";
            case ENABLE:
                return "check";
            case DISABLE:
                return "stop";
            case LOCK:
                return "lock";
            case UNLOCK:
                return "unlock";
            case PAYMENT:
                return "credit-card";
            case REFUND:
                return "dollar";
            case SHIP:
                return "truck";
            case RECEIVE:
                return "inbox";
            case REVIEW:
                return "star";
            case CANCEL:
                return "close";
            case CONFIG:
                return "setting";
            case BACKUP:
                return "save";
            case RESTORE:
                return "reload";
            case CLEAN:
                return "clear";
            default:
                return "file";
        }
    }

    /**
     * 获取操作名称
     * 
     * @param code 操作码
     * @return 操作名称，如果不存在则返回"未知操作"
     */
    public static String getName(Integer code) {
        OperationType type = getByCode(code);
        return type != null ? type.getName() : "未知操作";
    }

    /**
     * 获取所有数据库操作类型
     * 
     * @return 数据库操作类型数组
     */
    public static OperationType[] getDatabaseOperations() {
        return new OperationType[]{SELECT, INSERT, UPDATE, DELETE};
    }

    /**
     * 获取所有认证操作类型
     * 
     * @return 认证操作类型数组
     */
    public static OperationType[] getAuthOperations() {
        return new OperationType[]{LOGIN, LOGOUT, REGISTER, RESET_PASSWORD, CHANGE_PASSWORD};
    }

    /**
     * 获取所有敏感操作类型
     * 
     * @return 敏感操作类型数组
     */
    public static OperationType[] getSensitiveOperations() {
        return new OperationType[]{DELETE, RESET_PASSWORD, CHANGE_PASSWORD, DISABLE, LOCK, REFUND, CANCEL, BACKUP, RESTORE, CLEAN};
    }

    /**
     * 获取所有业务操作类型
     * 
     * @return 业务操作类型数组
     */
    public static OperationType[] getBusinessOperations() {
        return new OperationType[]{PAYMENT, REFUND, SHIP, RECEIVE, REVIEW, CANCEL};
    }
}