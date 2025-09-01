package com.ecommerce.common.enums;

/**
 * 错误码枚举
 * 定义系统中的各种错误码
 * 
 * @author ecommerce-system
 * @since 2024
 */
public enum ErrorCode {

    // ========== 通用错误码 ==========
    /**
     * 操作成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 系统异常
     */
    SYSTEM_ERROR(500, "系统异常"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 参数缺失
     */
    PARAM_MISSING(400001, "参数缺失"),

    /**
     * 参数格式错误
     */
    PARAM_FORMAT_ERROR(400002, "参数格式错误"),

    /**
     * 参数值无效
     */
    PARAM_INVALID(400003, "参数值无效"),

    /**
     * 请求方法不支持
     */
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    /**
     * 请求路径不存在
     */
    NOT_FOUND(404, "请求路径不存在"),

    /**
     * 请求超时
     */
    REQUEST_TIMEOUT(408, "请求超时"),

    /**
     * 服务器繁忙
     */
    SERVER_BUSY(503, "服务器繁忙"),

    // ========== 认证授权错误码 ==========
    /**
     * 未登录
     */
    UNAUTHORIZED(401, "未登录"),

    /**
     * 无权限
     */
    FORBIDDEN(403, "无权限"),

    /**
     * 登录失败
     */
    LOGIN_FAILED(401001, "登录失败"),

    /**
     * 用户名或密码错误
     */
    USERNAME_PASSWORD_ERROR(401002, "用户名或密码错误"),

    /**
     * 账户被锁定
     */
    ACCOUNT_LOCKED(401003, "账户被锁定"),

    /**
     * 账户被禁用
     */
    ACCOUNT_DISABLED(401004, "账户被禁用"),

    /**
     * Token无效
     */
    TOKEN_INVALID(401005, "Token无效"),

    /**
     * Token过期
     */
    TOKEN_EXPIRED(401006, "Token过期"),

    /**
     * 刷新Token无效
     */
    REFRESH_TOKEN_INVALID(401007, "刷新Token无效"),

    // ========== 用户相关错误码 ==========
    /**
     * 用户不存在
     */
    USER_NOT_FOUND(10001, "用户不存在"),

    /**
     * 用户已存在
     */
    USER_ALREADY_EXISTS(10002, "用户已存在"),

    /**
     * 手机号已注册
     */
    PHONE_ALREADY_REGISTERED(10003, "手机号已注册"),

    /**
     * 邮箱已注册
     */
    EMAIL_ALREADY_REGISTERED(10004, "邮箱已注册"),

    /**
     * 验证码错误
     */
    VERIFICATION_CODE_ERROR(10005, "验证码错误"),

    /**
     * 验证码已过期
     */
    VERIFICATION_CODE_EXPIRED(10006, "验证码已过期"),

    /**
     * 密码格式不正确
     */
    PASSWORD_FORMAT_ERROR(10007, "密码格式不正确"),

    /**
     * 原密码错误
     */
    OLD_PASSWORD_ERROR(10008, "原密码错误"),

    // ========== 商品相关错误码 ==========
    /**
     * 商品不存在
     */
    PRODUCT_NOT_FOUND(20001, "商品不存在"),

    /**
     * 商品已下架
     */
    PRODUCT_OFF_SALE(20002, "商品已下架"),

    /**
     * 商品库存不足
     */
    PRODUCT_STOCK_INSUFFICIENT(20003, "商品库存不足"),

    /**
     * 商品价格异常
     */
    PRODUCT_PRICE_ERROR(20004, "商品价格异常"),

    /**
     * 商品分类不存在
     */
    CATEGORY_NOT_FOUND(20005, "商品分类不存在"),

    /**
     * 商品规格不存在
     */
    PRODUCT_SKU_NOT_FOUND(20006, "商品规格不存在"),

    // ========== 订单相关错误码 ==========
    /**
     * 订单不存在
     */
    ORDER_NOT_FOUND(30001, "订单不存在"),

    /**
     * 订单状态异常
     */
    ORDER_STATUS_ERROR(30002, "订单状态异常"),

    /**
     * 订单已取消
     */
    ORDER_CANCELLED(30003, "订单已取消"),

    /**
     * 订单已支付
     */
    ORDER_ALREADY_PAID(30004, "订单已支付"),

    /**
     * 订单金额异常
     */
    ORDER_AMOUNT_ERROR(30005, "订单金额异常"),

    /**
     * 订单超时
     */
    ORDER_TIMEOUT(30006, "订单超时"),

    /**
     * 购物车为空
     */
    CART_EMPTY(30007, "购物车为空"),

    /**
     * 购物车商品不存在
     */
    CART_ITEM_NOT_FOUND(30008, "购物车商品不存在"),

    // ========== 支付相关错误码 ==========
    /**
     * 支付失败
     */
    PAYMENT_FAILED(40001, "支付失败"),

    /**
     * 支付方式不支持
     */
    PAYMENT_METHOD_NOT_SUPPORTED(40002, "支付方式不支持"),

    /**
     * 支付金额异常
     */
    PAYMENT_AMOUNT_ERROR(40003, "支付金额异常"),

    /**
     * 余额不足
     */
    BALANCE_INSUFFICIENT(40004, "余额不足"),

    /**
     * 退款失败
     */
    REFUND_FAILED(40005, "退款失败"),

    /**
     * 退款金额异常
     */
    REFUND_AMOUNT_ERROR(40006, "退款金额异常"),

    // ========== 评价相关错误码 ==========
    /**
     * 评价不存在
     */
    REVIEW_NOT_FOUND(50001, "评价不存在"),

    /**
     * 已评价过
     */
    ALREADY_REVIEWED(50002, "已评价过"),

    /**
     * 评价内容不能为空
     */
    REVIEW_CONTENT_EMPTY(50003, "评价内容不能为空"),

    /**
     * 评价等级无效
     */
    REVIEW_RATING_INVALID(50004, "评价等级无效"),

    // ========== 文件相关错误码 ==========
    /**
     * 文件上传失败
     */
    FILE_UPLOAD_FAILED(60001, "文件上传失败"),

    /**
     * 文件格式不支持
     */
    FILE_FORMAT_NOT_SUPPORTED(60002, "文件格式不支持"),

    /**
     * 文件大小超限
     */
    FILE_SIZE_EXCEEDED(60003, "文件大小超限"),

    /**
     * 文件不存在
     */
    FILE_NOT_FOUND(60004, "文件不存在"),

    // ========== 数据库相关错误码 ==========
    /**
     * 数据库连接失败
     */
    DATABASE_CONNECTION_FAILED(70001, "数据库连接失败"),

    /**
     * 数据插入失败
     */
    DATABASE_INSERT_FAILED(70002, "数据插入失败"),

    /**
     * 数据更新失败
     */
    DATABASE_UPDATE_FAILED(70003, "数据更新失败"),

    /**
     * 数据删除失败
     */
    DATABASE_DELETE_FAILED(70004, "数据删除失败"),

    /**
     * 数据查询失败
     */
    DATABASE_QUERY_FAILED(70005, "数据查询失败"),

    /**
     * 数据已存在
     */
    DATA_ALREADY_EXISTS(70006, "数据已存在"),

    /**
     * 数据不存在
     */
    DATA_NOT_FOUND(70007, "数据不存在"),

    // ========== 第三方服务错误码 ==========
    /**
     * 短信发送失败
     */
    SMS_SEND_FAILED(80001, "短信发送失败"),

    /**
     * 邮件发送失败
     */
    EMAIL_SEND_FAILED(80002, "邮件发送失败"),

    /**
     * 第三方接口调用失败
     */
    THIRD_PARTY_API_FAILED(80003, "第三方接口调用失败"),

    /**
     * 微信接口调用失败
     */
    WECHAT_API_FAILED(80004, "微信接口调用失败"),

    /**
     * 支付宝接口调用失败
     */
    ALIPAY_API_FAILED(80005, "支付宝接口调用失败");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;

    /**
     * 构造器
     * 
     * @param code 错误码
     * @param message 错误信息
     */
    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 获取错误码
     * 
     * @return 错误码
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 获取错误信息
     * 
     * @return 错误信息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 根据错误码获取枚举
     * 
     * @param code 错误码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static ErrorCode getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ErrorCode errorCode : values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return null;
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
     * 判断是否为系统错误
     * 
     * @return 是否为系统错误
     */
    public boolean isSystemError() {
        return this.code >= 500 && this.code < 600;
    }

    /**
     * 判断是否为客户端错误
     * 
     * @return 是否为客户端错误
     */
    public boolean isClientError() {
        return this.code >= 400 && this.code < 500;
    }

    /**
     * 判断是否为业务错误
     * 
     * @return 是否为业务错误
     */
    public boolean isBusinessError() {
        return this.code >= 10000;
    }

    /**
     * 获取错误信息
     * 
     * @param code 错误码
     * @return 错误信息，如果不存在则返回"未知错误"
     */
    public static String getMessage(Integer code) {
        ErrorCode errorCode = getByCode(code);
        return errorCode != null ? errorCode.getMessage() : "未知错误";
    }

    /**
     * 创建带参数的错误信息
     * 
     * @param params 参数
     * @return 格式化后的错误信息
     */
    public String formatMessage(Object... params) {
        if (params == null || params.length == 0) {
            return this.message;
        }
        return String.format(this.message, params);
    }
}