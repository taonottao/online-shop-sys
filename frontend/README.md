# 前端项目基础结构说明

## 项目概述

本项目是一个现代化的电商前端应用，采用微服务架构设计，提供用户友好的购物体验。

## 技术栈选择

### 核心框架
- **Vue 3** - 渐进式JavaScript框架，提供响应式数据绑定和组件化开发
- **TypeScript** - 提供类型安全和更好的开发体验
- **Vite** - 快速的构建工具，提供热重载和优化的生产构建

### UI组件库
- **Element Plus** - 基于Vue 3的企业级UI组件库
- **Tailwind CSS** - 实用优先的CSS框架，提供快速样式开发

### 状态管理
- **Pinia** - Vue 3官方推荐的状态管理库
- **VueUse** - Vue组合式API工具集

### 路由管理
- **Vue Router 4** - Vue 3官方路由管理器

### HTTP客户端
- **Axios** - 基于Promise的HTTP客户端
- **@tanstack/vue-query** - 数据获取和缓存库

### 开发工具
- **ESLint** - 代码质量检查工具
- **Prettier** - 代码格式化工具
- **Husky** - Git钩子管理工具
- **lint-staged** - 暂存文件代码检查

## 目录结构

```
frontend/
├── public/                 # 静态资源目录
│   ├── favicon.ico        # 网站图标
│   └── index.html         # HTML模板
├── src/                   # 源代码目录
│   ├── api/              # API接口定义
│   │   ├── modules/      # 按模块划分的API
│   │   │   ├── user.ts   # 用户相关API
│   │   │   ├── product.ts # 商品相关API
│   │   │   ├── order.ts  # 订单相关API
│   │   │   ├── payment.ts # 支付相关API
│   │   │   └── review.ts # 评价相关API
│   │   ├── request.ts    # Axios配置和拦截器
│   │   └── types.ts      # API类型定义
│   ├── assets/           # 静态资源
│   │   ├── images/       # 图片资源
│   │   ├── icons/        # 图标资源
│   │   └── styles/       # 全局样式
│   │       ├── index.css # 主样式文件
│   │       ├── variables.css # CSS变量
│   │       └── components.css # 组件样式
│   ├── components/       # 公共组件
│   │   ├── common/       # 通用组件
│   │   │   ├── Header.vue # 页面头部
│   │   │   ├── Footer.vue # 页面底部
│   │   │   ├── Loading.vue # 加载组件
│   │   │   └── Pagination.vue # 分页组件
│   │   ├── business/     # 业务组件
│   │   │   ├── ProductCard.vue # 商品卡片
│   │   │   ├── ShoppingCart.vue # 购物车
│   │   │   ├── OrderItem.vue # 订单项
│   │   │   └── ReviewItem.vue # 评价项
│   │   └── form/         # 表单组件
│   │       ├── LoginForm.vue # 登录表单
│   │       ├── RegisterForm.vue # 注册表单
│   │       └── AddressForm.vue # 地址表单
│   ├── composables/      # 组合式函数
│   │   ├── useAuth.ts    # 认证相关
│   │   ├── useCart.ts    # 购物车相关
│   │   ├── useOrder.ts   # 订单相关
│   │   └── useProduct.ts # 商品相关
│   ├── layouts/          # 布局组件
│   │   ├── DefaultLayout.vue # 默认布局
│   │   ├── AuthLayout.vue # 认证布局
│   │   └── AdminLayout.vue # 管理后台布局
│   ├── pages/            # 页面组件
│   │   ├── home/         # 首页
│   │   │   └── index.vue
│   │   ├── auth/         # 认证页面
│   │   │   ├── login.vue
│   │   │   └── register.vue
│   │   ├── product/      # 商品页面
│   │   │   ├── list.vue  # 商品列表
│   │   │   └── detail.vue # 商品详情
│   │   ├── cart/         # 购物车页面
│   │   │   └── index.vue
│   │   ├── order/        # 订单页面
│   │   │   ├── list.vue  # 订单列表
│   │   │   ├── detail.vue # 订单详情
│   │   │   └── checkout.vue # 结算页面
│   │   ├── payment/      # 支付页面
│   │   │   ├── index.vue # 支付页面
│   │   │   └── result.vue # 支付结果
│   │   ├── user/         # 用户中心
│   │   │   ├── profile.vue # 个人信息
│   │   │   ├── address.vue # 地址管理
│   │   │   └── orders.vue # 我的订单
│   │   └── admin/        # 管理后台
│   │       ├── dashboard.vue # 仪表盘
│   │       ├── products.vue # 商品管理
│   │       ├── orders.vue # 订单管理
│   │       └── users.vue # 用户管理
│   ├── router/           # 路由配置
│   │   ├── index.ts      # 路由主文件
│   │   ├── guards.ts     # 路由守卫
│   │   └── routes.ts     # 路由定义
│   ├── stores/           # 状态管理
│   │   ├── modules/      # 按模块划分的store
│   │   │   ├── auth.ts   # 认证状态
│   │   │   ├── cart.ts   # 购物车状态
│   │   │   ├── product.ts # 商品状态
│   │   │   └── order.ts  # 订单状态
│   │   └── index.ts      # store主文件
│   ├── types/            # TypeScript类型定义
│   │   ├── api.ts        # API类型
│   │   ├── user.ts       # 用户类型
│   │   ├── product.ts    # 商品类型
│   │   ├── order.ts      # 订单类型
│   │   └── common.ts     # 通用类型
│   ├── utils/            # 工具函数
│   │   ├── auth.ts       # 认证工具
│   │   ├── format.ts     # 格式化工具
│   │   ├── validation.ts # 验证工具
│   │   ├── storage.ts    # 存储工具
│   │   └── constants.ts  # 常量定义
│   ├── App.vue           # 根组件
│   └── main.ts           # 应用入口
├── tests/                # 测试文件
│   ├── unit/             # 单元测试
│   ├── e2e/              # 端到端测试
│   └── setup.ts          # 测试配置
├── .env                  # 环境变量
├── .env.development      # 开发环境变量
├── .env.production       # 生产环境变量
├── .eslintrc.js          # ESLint配置
├── .prettierrc           # Prettier配置
├── .gitignore            # Git忽略文件
├── index.html            # HTML入口
├── package.json          # 项目依赖
├── tsconfig.json         # TypeScript配置
├── vite.config.ts        # Vite配置
└── README.md             # 项目说明
```

## 开发规范

### 命名规范

#### 文件命名
- **组件文件**: 使用PascalCase，如 `ProductCard.vue`
- **页面文件**: 使用kebab-case，如 `product-list.vue`
- **工具文件**: 使用camelCase，如 `formatUtils.ts`
- **常量文件**: 使用UPPER_SNAKE_CASE，如 `API_CONSTANTS.ts`

#### 变量命名
- **变量和函数**: 使用camelCase，如 `userName`, `getUserInfo()`
- **常量**: 使用UPPER_SNAKE_CASE，如 `API_BASE_URL`
- **组件名**: 使用PascalCase，如 `ProductCard`
- **CSS类名**: 使用kebab-case，如 `product-card`

### 代码规范

#### Vue组件规范
```vue
<template>
  <!-- 模板内容 -->
</template>

<script setup lang="ts">
// 导入依赖
import { ref, computed, onMounted } from 'vue'
import type { Product } from '@/types/product'

// 定义props
interface Props {
  product: Product
  showActions?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showActions: true
})

// 定义emits
interface Emits {
  (e: 'add-to-cart', product: Product): void
  (e: 'view-detail', productId: string): void
}

const emit = defineEmits<Emits>()

// 响应式数据
const isLoading = ref(false)

// 计算属性
const formattedPrice = computed(() => {
  return `¥${props.product.price.toFixed(2)}`
})

// 方法
const handleAddToCart = () => {
  emit('add-to-cart', props.product)
}

// 生命周期
onMounted(() => {
  // 组件挂载后的逻辑
})
</script>

<style scoped>
/* 组件样式 */
</style>
```

#### TypeScript规范
- 优先使用接口(interface)定义类型
- 为所有函数参数和返回值添加类型注解
- 使用泛型提高代码复用性
- 避免使用any类型

#### CSS规范
- 使用Tailwind CSS优先
- 自定义样式使用CSS Modules或scoped
- 遵循BEM命名规范
- 使用CSS变量管理主题色彩

### Git提交规范

使用Conventional Commits规范：

```
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

#### 提交类型
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建过程或辅助工具的变动

#### 示例
```
feat(auth): 添加用户登录功能

fix(cart): 修复购物车数量计算错误

docs: 更新API文档

style: 格式化代码

refactor(product): 重构商品列表组件

test: 添加用户认证单元测试

chore: 更新依赖包版本
```

## 环境配置

### 开发环境要求
- Node.js >= 16.0.0
- npm >= 8.0.0 或 yarn >= 1.22.0
- Git >= 2.0.0

### 环境变量配置

#### .env.development
```env
# API配置
VITE_API_BASE_URL=http://localhost:8080
VITE_API_TIMEOUT=10000

# 应用配置
VITE_APP_TITLE=电商平台
VITE_APP_VERSION=1.0.0

# 第三方服务
VITE_ALIPAY_APP_ID=your_alipay_app_id
VITE_WECHAT_APP_ID=your_wechat_app_id
```

#### .env.production
```env
# API配置
VITE_API_BASE_URL=https://api.yourdomain.com
VITE_API_TIMEOUT=10000

# 应用配置
VITE_APP_TITLE=电商平台
VITE_APP_VERSION=1.0.0

# 第三方服务
VITE_ALIPAY_APP_ID=your_production_alipay_app_id
VITE_WECHAT_APP_ID=your_production_wechat_app_id
```

## 构建和部署

### 开发环境启动
```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 代码检查
npm run lint

# 代码格式化
npm run format

# 类型检查
npm run type-check
```

### 生产环境构建
```bash
# 构建生产版本
npm run build

# 预览构建结果
npm run preview

# 运行测试
npm run test

# 运行端到端测试
npm run test:e2e
```

### 部署配置

#### Nginx配置示例
```nginx
server {
    listen 80;
    server_name yourdomain.com;
    root /var/www/frontend/dist;
    index index.html;

    # 处理Vue Router的history模式
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # API代理
    location /api/ {
        proxy_pass http://backend-server:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

## 性能优化

### 代码分割
- 使用动态导入进行路由级别的代码分割
- 组件懒加载
- 第三方库按需引入

### 资源优化
- 图片压缩和WebP格式支持
- CSS和JavaScript压缩
- 启用Gzip压缩
- CDN加速

### 缓存策略
- 浏览器缓存配置
- Service Worker缓存
- API响应缓存

## 测试策略

### 单元测试
- 使用Vitest进行单元测试
- 组件测试使用Vue Test Utils
- 工具函数测试

### 端到端测试
- 使用Playwright进行E2E测试
- 关键用户流程测试
- 跨浏览器兼容性测试

### 测试覆盖率
- 代码覆盖率目标：80%以上
- 关键业务逻辑100%覆盖

## 安全考虑

### 前端安全
- XSS防护
- CSRF防护
- 敏感信息加密
- 安全的HTTP头配置

### 数据验证
- 前端表单验证
- API响应数据验证
- 用户输入过滤

## 监控和日志

### 错误监控
- 集成Sentry进行错误追踪
- 用户行为分析
- 性能监控

### 日志记录
- 关键操作日志
- 错误日志
- 性能日志

## 团队协作

### 代码审查
- 所有代码必须经过Code Review
- 使用Pull Request工作流
- 自动化代码质量检查

### 文档维护
- API文档同步更新
- 组件文档编写
- 变更日志记录

---

本文档将随着项目发展持续更新，请团队成员及时关注变更。