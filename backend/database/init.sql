-- 电商系统数据库初始化脚本
-- 数据库：PostgreSQL 14+
-- 字符集：UTF-8
-- 创建时间：2024年

-- ============================================
-- 1. 用户模块表结构
-- ============================================

-- 用户表
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    nickname VARCHAR(50),
    avatar_url VARCHAR(500),
    gender SMALLINT DEFAULT 0, -- 0-未知，1-男，2-女
    birthday DATE,
    status SMALLINT DEFAULT 1, -- 0-禁用，1-正常，2-锁定
    last_login_time TIMESTAMP,
    last_login_ip INET,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE
);

-- 用户表索引
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_created_time ON users(created_time);

-- 用户地址表
CREATE TABLE user_addresses (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(50) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    province VARCHAR(50) NOT NULL,
    city VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    detail_address VARCHAR(200) NOT NULL,
    postal_code VARCHAR(10),
    is_default BOOLEAN DEFAULT FALSE,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 用户地址表索引
CREATE INDEX idx_user_addresses_user_id ON user_addresses(user_id);
CREATE INDEX idx_user_addresses_default ON user_addresses(user_id, is_default);

-- ============================================
-- 2. 商品模块表结构
-- ============================================

-- 品牌表
CREATE TABLE brands (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    english_name VARCHAR(100),
    logo_url VARCHAR(500),
    description TEXT,
    website_url VARCHAR(500),
    sort_order INTEGER DEFAULT 0,
    status SMALLINT DEFAULT 1, -- 0-禁用，1-启用
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE
);

-- 品牌表索引
CREATE INDEX idx_brands_name ON brands(name);
CREATE INDEX idx_brands_status ON brands(status);

-- 商品分类表
CREATE TABLE product_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id BIGINT DEFAULT 0, -- 0表示顶级分类
    level SMALLINT NOT NULL,
    sort_order INTEGER DEFAULT 0,
    icon_url VARCHAR(500),
    description TEXT,
    status SMALLINT DEFAULT 1, -- 0-禁用，1-启用
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE
);

-- 商品分类表索引
CREATE INDEX idx_categories_parent_id ON product_categories(parent_id);
CREATE INDEX idx_categories_level ON product_categories(level);
CREATE INDEX idx_categories_sort ON product_categories(sort_order);

-- 商品表
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    spu_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    subtitle VARCHAR(500),
    category_id BIGINT NOT NULL,
    brand_id BIGINT,
    main_image_url VARCHAR(500),
    image_urls TEXT, -- JSON格式存储图片URLs
    description TEXT,
    detail_html TEXT,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    cost_price DECIMAL(10,2),
    stock_quantity INTEGER DEFAULT 0,
    sales_count INTEGER DEFAULT 0,
    view_count INTEGER DEFAULT 0,
    weight DECIMAL(8,2), -- 重量（kg）
    volume DECIMAL(8,2), -- 体积（立方米）
    status SMALLINT DEFAULT 1, -- 0-下架，1-上架，2-预售
    is_hot BOOLEAN DEFAULT FALSE,
    is_new BOOLEAN DEFAULT FALSE,
    is_recommend BOOLEAN DEFAULT FALSE,
    sort_order INTEGER DEFAULT 0,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (category_id) REFERENCES product_categories(id),
    FOREIGN KEY (brand_id) REFERENCES brands(id)
);

-- 商品表索引
CREATE INDEX idx_products_category_id ON products(category_id);
CREATE INDEX idx_products_brand_id ON products(brand_id);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_price ON products(price);
CREATE INDEX idx_products_sales ON products(sales_count DESC);
CREATE INDEX idx_products_created ON products(created_time DESC);

-- 商品SKU表
CREATE TABLE product_skus (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    sku_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    attributes JSON, -- SKU属性，如颜色、尺寸等
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    cost_price DECIMAL(10,2),
    stock_quantity INTEGER DEFAULT 0,
    sales_count INTEGER DEFAULT 0,
    image_url VARCHAR(500),
    weight DECIMAL(8,2),
    volume DECIMAL(8,2),
    status SMALLINT DEFAULT 1, -- 0-禁用，1-启用
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 商品SKU表索引
CREATE INDEX idx_product_skus_product_id ON product_skus(product_id);
CREATE INDEX idx_product_skus_status ON product_skus(status);
CREATE INDEX idx_product_skus_price ON product_skus(price);

-- ============================================
-- 3. 购物车模块表结构
-- ============================================

-- 购物车表
CREATE TABLE shopping_cart (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    selected BOOLEAN DEFAULT TRUE,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (sku_id) REFERENCES product_skus(id),
    UNIQUE(user_id, sku_id)
);

-- 购物车表索引
CREATE INDEX idx_shopping_cart_user_id ON shopping_cart(user_id);
CREATE INDEX idx_shopping_cart_updated_time ON shopping_cart(updated_time);

-- ============================================
-- 4. 订单模块表结构
-- ============================================

-- 订单表
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_no VARCHAR(32) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    status SMALLINT NOT NULL, -- 1-待付款，2-待发货，3-待收货，4-待评价，5-已完成，6-已取消，7-退款中，8-已退款
    total_amount DECIMAL(10,2) NOT NULL,
    product_amount DECIMAL(10,2) NOT NULL,
    freight_amount DECIMAL(10,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    coupon_amount DECIMAL(10,2) DEFAULT 0,
    actual_amount DECIMAL(10,2) NOT NULL,
    payment_method SMALLINT, -- 1-支付宝，2-微信，3-银行卡
    payment_time TIMESTAMP,
    delivery_time TIMESTAMP,
    receive_time TIMESTAMP,
    finish_time TIMESTAMP,
    cancel_time TIMESTAMP,
    cancel_reason VARCHAR(500),
    receiver_name VARCHAR(50) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    receiver_address VARCHAR(500) NOT NULL,
    remark VARCHAR(500),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 订单表索引
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_time ON orders(created_time DESC);
CREATE INDEX idx_orders_payment_time ON orders(payment_time);

-- 订单商品表
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    sku_name VARCHAR(200) NOT NULL,
    sku_attributes JSON, -- SKU属性快照
    image_url VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    quantity INTEGER NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (sku_id) REFERENCES product_skus(id)
);

-- 订单商品表索引
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_id ON order_items(product_id);
CREATE INDEX idx_order_items_sku_id ON order_items(sku_id);

-- ============================================
-- 5. 支付模块表结构
-- ============================================

-- 支付记录表
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    payment_no VARCHAR(32) UNIQUE NOT NULL,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    payment_method SMALLINT NOT NULL, -- 1-支付宝，2-微信，3-银行卡
    payment_channel VARCHAR(50),
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'CNY',
    status SMALLINT NOT NULL, -- 1-待支付，2-支付中，3-支付成功，4-支付失败，5-已退款
    third_party_trade_no VARCHAR(100),
    third_party_response TEXT,
    success_time TIMESTAMP,
    failure_reason VARCHAR(500),
    refund_amount DECIMAL(10,2) DEFAULT 0,
    refund_time TIMESTAMP,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 支付记录表索引
CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_payments_user_id ON payments(user_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_created_time ON payments(created_time DESC);
CREATE INDEX idx_payments_third_party_trade_no ON payments(third_party_trade_no);

-- ============================================
-- 6. 评价模块表结构
-- ============================================

-- 商品评价表
CREATE TABLE product_reviews (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    order_item_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating SMALLINT NOT NULL, -- 1-5星
    content TEXT,
    image_urls TEXT, -- JSON格式存储评价图片URLs
    is_anonymous BOOLEAN DEFAULT FALSE,
    reply_content TEXT,
    reply_time TIMESTAMP,
    status SMALLINT DEFAULT 1, -- 0-隐藏，1-显示，2-待审核
    like_count INTEGER DEFAULT 0,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (order_item_id) REFERENCES order_items(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (sku_id) REFERENCES product_skus(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 商品评价表索引
CREATE INDEX idx_product_reviews_product_id ON product_reviews(product_id);
CREATE INDEX idx_product_reviews_user_id ON product_reviews(user_id);
CREATE INDEX idx_product_reviews_rating ON product_reviews(rating);
CREATE INDEX idx_product_reviews_created_time ON product_reviews(created_time DESC);

-- ============================================
-- 7. 优惠券模块表结构
-- ============================================

-- 优惠券表
CREATE TABLE coupons (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE,
    type SMALLINT NOT NULL, -- 1-满减券，2-折扣券，3-免邮券
    discount_amount DECIMAL(10,2),
    discount_rate DECIMAL(5,4), -- 折扣率（0-1）
    min_amount DECIMAL(10,2) DEFAULT 0,
    max_discount_amount DECIMAL(10,2),
    total_quantity INTEGER NOT NULL,
    used_quantity INTEGER DEFAULT 0,
    per_user_limit INTEGER DEFAULT 1,
    valid_start_time TIMESTAMP NOT NULL,
    valid_end_time TIMESTAMP NOT NULL,
    status SMALLINT DEFAULT 1, -- 0-禁用，1-启用
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE
);

-- 优惠券表索引
CREATE INDEX idx_coupons_code ON coupons(code);
CREATE INDEX idx_coupons_valid_time ON coupons(valid_start_time, valid_end_time);

-- 用户优惠券表
CREATE TABLE user_coupons (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    order_id BIGINT,
    status SMALLINT DEFAULT 1, -- 1-未使用，2-已使用，3-已过期
    receive_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    use_time TIMESTAMP,
    expire_time TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (coupon_id) REFERENCES coupons(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- 用户优惠券表索引
CREATE INDEX idx_user_coupons_user_id ON user_coupons(user_id);
CREATE INDEX idx_user_coupons_status ON user_coupons(status);
CREATE INDEX idx_user_coupons_expire_time ON user_coupons(expire_time);

-- ============================================
-- 8. 系统管理表结构
-- ============================================

-- 系统配置表
CREATE TABLE system_configs (
    id BIGSERIAL PRIMARY KEY,
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value TEXT,
    config_type VARCHAR(50) DEFAULT 'STRING', -- STRING、NUMBER、BOOLEAN、JSON
    description VARCHAR(500),
    is_system BOOLEAN DEFAULT FALSE,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 系统配置表索引
CREATE INDEX idx_system_configs_key ON system_configs(config_key);

-- 操作日志表
CREATE TABLE operation_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    module VARCHAR(50) NOT NULL,
    operation VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    request_url VARCHAR(500),
    request_method VARCHAR(10),
    request_params TEXT,
    response_data TEXT,
    ip_address INET,
    user_agent VARCHAR(500),
    execution_time INTEGER, -- 执行时间（毫秒）
    status SMALLINT DEFAULT 1, -- 0-失败，1-成功
    error_message TEXT,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 操作日志表索引
CREATE INDEX idx_operation_logs_user_id ON operation_logs(user_id);
CREATE INDEX idx_operation_logs_module ON operation_logs(module);
CREATE INDEX idx_operation_logs_created_time ON operation_logs(created_time DESC);

-- ============================================
-- 9. 初始化基础数据
-- ============================================

-- 插入系统配置数据
INSERT INTO system_configs (config_key, config_value, config_type, description, is_system) VALUES
('site.name', '电商平台', 'STRING', '网站名称', true),
('site.logo', '', 'STRING', '网站Logo', true),
('site.description', '专业的电商购物平台', 'STRING', '网站描述', true),
('order.auto_cancel_minutes', '30', 'NUMBER', '订单自动取消时间（分钟）', true),
('order.auto_receive_days', '7', 'NUMBER', '订单自动确认收货天数', true),
('coupon.max_per_user', '10', 'NUMBER', '用户最大优惠券持有数量', true),
('upload.max_file_size', '10485760', 'NUMBER', '文件上传最大大小（字节）', true),
('upload.allowed_types', '["jpg","jpeg","png","gif"]', 'JSON', '允许上传的文件类型', true);

-- 插入商品分类数据
INSERT INTO product_categories (name, parent_id, level, sort_order, description) VALUES
('数码电器', 0, 1, 1, '数码电器类商品'),
('服装鞋帽', 0, 1, 2, '服装鞋帽类商品'),
('家居生活', 0, 1, 3, '家居生活类商品'),
('美妆护肤', 0, 1, 4, '美妆护肤类商品'),
('运动户外', 0, 1, 5, '运动户外类商品'),
('手机通讯', 1, 2, 1, '手机及通讯设备'),
('电脑办公', 1, 2, 2, '电脑及办公设备'),
('家用电器', 1, 2, 3, '家用电器设备'),
('男装', 2, 2, 1, '男士服装'),
('女装', 2, 2, 2, '女士服装'),
('童装', 2, 2, 3, '儿童服装'),
('鞋靴', 2, 2, 4, '各类鞋靴');

-- 插入品牌数据
INSERT INTO brands (name, english_name, description, sort_order) VALUES
('苹果', 'Apple', '美国知名科技品牌', 1),
('华为', 'HUAWEI', '中国知名通讯设备品牌', 2),
('小米', 'Xiaomi', '中国知名智能硬件品牌', 3),
('三星', 'Samsung', '韩国知名电子产品品牌', 4),
('耐克', 'Nike', '美国知名运动品牌', 5),
('阿迪达斯', 'Adidas', '德国知名运动品牌', 6),
('优衣库', 'UNIQLO', '日本知名服装品牌', 7),
('ZARA', 'ZARA', '西班牙知名时装品牌', 8);

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_time_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 为所有表创建更新时间触发器
CREATE TRIGGER update_users_updated_time BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_user_addresses_updated_time BEFORE UPDATE ON user_addresses FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_brands_updated_time BEFORE UPDATE ON brands FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_product_categories_updated_time BEFORE UPDATE ON product_categories FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_products_updated_time BEFORE UPDATE ON products FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_product_skus_updated_time BEFORE UPDATE ON product_skus FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_shopping_cart_updated_time BEFORE UPDATE ON shopping_cart FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_orders_updated_time BEFORE UPDATE ON orders FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_order_items_updated_time BEFORE UPDATE ON order_items FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_payments_updated_time BEFORE UPDATE ON payments FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_product_reviews_updated_time BEFORE UPDATE ON product_reviews FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_coupons_updated_time BEFORE UPDATE ON coupons FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();
CREATE TRIGGER update_system_configs_updated_time BEFORE UPDATE ON system_configs FOR EACH ROW EXECUTE FUNCTION update_updated_time_column();

-- 数据库初始化完成
SELECT 'Database initialization completed successfully!' as result;