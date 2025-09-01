package com.ecommerce.common.result;

/**
 * 响应结果码枚举
 * 定义系统中常用的响应状态码和对应的消息
 * 遵循HTTP状态码规范，便于前端统一处理
 * 
 * @author ecommerce-system
 * @since 2024
 */
public enum ResultCode {

    // ========== 成功状态码 ==========
    /**
     * 操作成功
     */
    SUCCESS(200, "操作成功"),

    // ========== 客户端错误状态码 4xx ==========
    /**
     * 请求参数错误
     */
    BAD_REQUEST(400, "请求参数错误"),

    /**
     * 未授权访问
     */
    UNAUTHORIZED(401, "未授权访问"),

    /**
     * 访问被禁止
     */
    FORBIDDEN(403, "访问被禁止"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 数据不存在
     */
    DATA_NOT_FOUND(404, "数据不存在"),

    /**
     * 请求方法不允许
     */
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    /**
     * 请求超时
     */
    REQUEST_TIMEOUT(408, "请求超时"),

    /**
     * 资源冲突
     */
    CONFLICT(409, "资源冲突"),

    /**
     * 参数校验失败
     */
    VALIDATION_ERROR(422, "参数校验失败"),

    /**
     * 请求过于频繁
     */
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    // ========== 服务器错误状态码 5xx ==========
    /**
     * 服务器内部错误
     */
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),

    /**
     * 功能未实现
     */
    NOT_IMPLEMENTED(501, "功能未实现"),

    /**
     * 网关错误
     */
    BAD_GATEWAY(502, "网关错误"),

    /**
     * 服务不可用
     */
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    /**
     * 网关超时
     */
    GATEWAY_TIMEOUT(504, "网关超时"),

    // ========== 业务错误状态码 6xxx ==========
    /**
     * 用户不存在
     */
    USER_NOT_FOUND(6001, "用户不存在"),

    /**
     * 用户名或密码错误
     */
    INVALID_CREDENTIALS(6002, "用户名或密码错误"),

    /**
     * 用户已被禁用
     */
    USER_DISABLED(6003, "用户已被禁用"),

    /**
     * 用户名已存在
     */
    USERNAME_EXISTS(6004, "用户名已存在"),

    /**
     * 邮箱已存在
     */
    EMAIL_EXISTS(6005, "邮箱已存在"),

    /**
     * 手机号已存在
     */
    PHONE_EXISTS(6006, "手机号已存在"),

    /**
     * 验证码错误
     */
    INVALID_VERIFICATION_CODE(6007, "验证码错误"),

    /**
     * 验证码已过期
     */
    VERIFICATION_CODE_EXPIRED(6008, "验证码已过期"),

    /**
     * 密码格式不正确
     */
    INVALID_PASSWORD_FORMAT(6009, "密码格式不正确"),

    /**
     * 原密码错误
     */
    INVALID_OLD_PASSWORD(6010, "原密码错误"),

    // ========== 商品相关错误码 61xx ==========
    /**
     * 商品不存在
     */
    PRODUCT_NOT_FOUND(6101, "商品不存在"),

    /**
     * 商品已下架
     */
    PRODUCT_OFF_SHELF(6102, "商品已下架"),

    /**
     * 商品库存不足
     */
    PRODUCT_STOCK_INSUFFICIENT(6103, "商品库存不足"),

    /**
     * 商品SKU不存在
     */
    PRODUCT_SKU_NOT_FOUND(6104, "商品SKU不存在"),

    /**
     * 商品分类不存在
     */
    CATEGORY_NOT_FOUND(6105, "商品分类不存在"),

    /**
     * 商品品牌不存在
     */
    BRAND_NOT_FOUND(6106, "商品品牌不存在"),

    /**
     * 商品规格不存在
     */
    PRODUCT_SPEC_NOT_FOUND(6107, "商品规格不存在"),

    /**
     * 商品名称已存在
     */
    PRODUCT_NAME_EXISTS(6116, "商品名称已存在"),

    /**
     * 商品创建失败
     */
    PRODUCT_CREATE_FAILED(6117, "商品创建失败"),

    /**
     * 分类名称已存在
     */
    CATEGORY_NAME_EXISTS(6108, "分类名称已存在"),

    /**
     * 父分类不存在
     */
    PARENT_CATEGORY_NOT_FOUND(6109, "父分类不存在"),

    /**
     * 分类创建失败
     */
    CATEGORY_CREATE_FAILED(6112, "分类创建失败"),

    /**
     * 分类下存在子分类或商品，无法删除
     */
    CATEGORY_HAS_CHILDREN_OR_PRODUCTS(6110, "分类下存在子分类或商品，无法删除"),

    /**
     * 分类移动会形成循环引用
     */
    CATEGORY_CIRCULAR_REFERENCE(6111, "分类移动会形成循环引用"),

    /**
     * 品牌下存在商品，无法删除
     */
    BRAND_HAS_PRODUCTS(6113, "品牌下存在商品，无法删除"),

    /**
     * 品牌创建失败
     */
    BRAND_CREATE_FAILED(6114, "品牌创建失败"),

    /**
     * 品牌名称已存在
     */
    BRAND_NAME_EXISTS(6115, "品牌名称已存在"),

    // ========== 订单相关错误码 62xx ==========
    /**
     * 订单不存在
     */
    ORDER_NOT_FOUND(6201, "订单不存在"),

    /**
     * 订单状态错误
     */
    ORDER_STATUS_ERROR(6202, "订单状态错误"),

    /**
     * 订单已取消
     */
    ORDER_CANCELLED(6203, "订单已取消"),

    /**
     * 订单已支付
     */
    ORDER_PAID(6204, "订单已支付"),

    /**
     * 订单未支付
     */
    ORDER_UNPAID(6205, "订单未支付"),

    /**
     * 订单已发货
     */
    ORDER_SHIPPED(6206, "订单已发货"),

    /**
     * 订单已完成
     */
    ORDER_COMPLETED(6207, "订单已完成"),

    /**
     * 订单超时
     */
    ORDER_TIMEOUT(6208, "订单超时"),

    /**
     * 订单金额错误
     */
    ORDER_AMOUNT_ERROR(6209, "订单金额错误"),

    // ========== 购物车相关错误码 63xx ==========
    /**
     * 购物车为空
     */
    CART_EMPTY(6301, "购物车为空"),

    /**
     * 购物车商品不存在
     */
    CART_ITEM_NOT_FOUND(6302, "购物车商品不存在"),

    /**
     * 购物车商品数量超限
     */
    CART_ITEM_QUANTITY_LIMIT(6303, "购物车商品数量超限"),

    // ========== 支付相关错误码 64xx ==========
    /**
     * 支付失败
     */
    PAYMENT_FAILED(6401, "支付失败"),

    /**
     * 支付方式不支持
     */
    PAYMENT_METHOD_NOT_SUPPORTED(6402, "支付方式不支持"),

    /**
     * 支付金额错误
     */
    PAYMENT_AMOUNT_ERROR(6403, "支付金额错误"),

    /**
     * 支付超时
     */
    PAYMENT_TIMEOUT(6404, "支付超时"),

    /**
     * 退款失败
     */
    REFUND_FAILED(6405, "退款失败"),

    /**
     * 退款金额错误
     */
    REFUND_AMOUNT_ERROR(6406, "退款金额错误"),

    // ========== 优惠券相关错误码 65xx ==========
    /**
     * 优惠券不存在
     */
    COUPON_NOT_FOUND(6501, "优惠券不存在"),

    /**
     * 优惠券已过期
     */
    COUPON_EXPIRED(6502, "优惠券已过期"),

    /**
     * 优惠券已使用
     */
    COUPON_USED(6503, "优惠券已使用"),

    /**
     * 优惠券不可用
     */
    COUPON_UNAVAILABLE(6504, "优惠券不可用"),

    /**
     * 优惠券使用条件不满足
     */
    COUPON_CONDITION_NOT_MET(6505, "优惠券使用条件不满足"),

    /**
     * 优惠券领取数量已达上限
     */
    COUPON_RECEIVE_LIMIT(6506, "优惠券领取数量已达上限"),

    // ========== 文件上传相关错误码 66xx ==========
    /**
     * 文件上传失败
     */
    FILE_UPLOAD_FAILED(6601, "文件上传失败"),

    /**
     * 文件格式不支持
     */
    FILE_FORMAT_NOT_SUPPORTED(6602, "文件格式不支持"),

    /**
     * 文件大小超限
     */
    FILE_SIZE_LIMIT(6603, "文件大小超限"),

    /**
     * 文件不存在
     */
    FILE_NOT_FOUND(6604, "文件不存在"),

    // ========== 系统配置相关错误码 67xx ==========
    /**
     * 系统配置错误
     */
    SYSTEM_CONFIG_ERROR(6701, "系统配置错误"),

    /**
     * 系统维护中
     */
    SYSTEM_MAINTENANCE(6702, "系统维护中"),

    /**
     * 功能暂未开放
     */
    FEATURE_NOT_AVAILABLE(6703, "功能暂未开放"),

    // ========== 第三方服务错误码 68xx ==========
    /**
     * 短信发送失败
     */
    SMS_SEND_FAILED(6801, "短信发送失败"),

    /**
     * 邮件发送失败
     */
    EMAIL_SEND_FAILED(6802, "邮件发送失败"),

    /**
     * 第三方服务异常
     */
    THIRD_PARTY_SERVICE_ERROR(6803, "第三方服务异常");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 消息
     */
    private final String message;

    /**
     * 构造器
     * 
     * @param code 状态码
     * @param message 消息
     */
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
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
     * 获取消息
     * 
     * @return 消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举，如果不存在则返回null
     */
    public static ResultCode getByCode(Integer code) {
        for (ResultCode resultCode : values()) {
            if (resultCode.getCode().equals(code)) {
                return resultCode;
            }
        }
        return null;
    }

    /**
     * 判断是否为成功状态码
     * 
     * @param code 状态码
     * @return 是否成功
     */
    public static boolean isSuccess(Integer code) {
        return SUCCESS.getCode().equals(code);
    }

    /**
     * 判断是否为客户端错误
     * 
     * @param code 状态码
     * @return 是否为客户端错误
     */
    public static boolean isClientError(Integer code) {
        return code != null && code >= 400 && code < 500;
    }

    /**
     * 判断是否为服务器错误
     * 
     * @param code 状态码
     * @return 是否为服务器错误
     */
    public static boolean isServerError(Integer code) {
        return code != null && code >= 500 && code < 600;
    }

    /**
     * 判断是否为业务错误
     * 
     * @param code 状态码
     * @return 是否为业务错误
     */
    public static boolean isBusinessError(Integer code) {
        return code != null && code >= 6000 && code < 7000;
    }
}