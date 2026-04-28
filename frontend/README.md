# JPetStore Frontend

基于 Vue 3 + Vite 构建的宠物商店前端项目。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue 3 | 3.4+ | Composition API |
| Vue Router | 4.3+ | SPA 路由 |
| Pinia | 2.1+ | 状态管理 |
| Axios | 1.6+ | HTTP 请求 |
| Vite | 5.x | 构建工具 |

## 项目结构

```
frontend/
├── public/
│   └── favicon.svg
├── src/
│   ├── api/                    # API 服务层
│   │   ├── index.js            # Axios 实例（含拦截器）
│   │   ├── auth.js             # 认证 API
│   │   ├── category.js         # 分类 API
│   │   ├── product.js          # 商品/规格 API
│   │   ├── cart.js             # 购物车 API
│   │   ├── order.js            # 订单 API
│   │   └── account.js          # 账户 API
│   ├── assets/
│   │   └── styles/
│   │       └── main.css        # 全局样式 + CSS 变量
│   ├── components/
│   │   ├── layout/
│   │   │   ├── AppHeader.vue   # 顶部导航（含搜索、购物车、用户菜单）
│   │   │   └── AppFooter.vue   # 底部页脚
│   │   └── common/
│   │       ├── ProductCard.vue     # 商品卡片
│   │       ├── CategoryCard.vue    # 分类卡片
│   │       ├── Breadcrumb.vue      # 面包屑导航
│   │       ├── EmptyState.vue      # 空状态展示
│   │       └── LoadingSpinner.vue  # 加载动画
│   ├── router/
│   │   └── index.js            # 路由配置 + 路由守卫
│   ├── stores/
│   │   ├── auth.js             # 用户认证状态
│   │   ├── cart.js             # 购物车状态（本地持久化）
│   │   └── app.js              # 全局应用状态（Toast 通知）
│   ├── utils/
│   │   ├── helpers.js          # 工具函数（图片URL、格式化等）
│   │   └── mockData.js         # 开发用模拟数据
│   ├── views/
│   │   ├── HomeView.vue            # 首页（Hero轮播+分类+商品）
│   │   ├── CategoryView.vue        # 分类商品列表（网格/列表视图）
│   │   ├── ProductDetailView.vue   # 商品详情（规格选择）
│   │   ├── ItemDetailView.vue      # 规格详情页
│   │   ├── SearchView.vue          # 搜索结果页
│   │   ├── CartView.vue            # 购物车
│   │   ├── CheckoutView.vue        # 多步骤结算（收货→支付→确认）
│   │   ├── OrderSuccessView.vue    # 下单成功页
│   │   ├── OrderListView.vue       # 订单列表
│   │   ├── OrderDetailView.vue     # 订单详情
│   │   ├── LoginView.vue           # 登录页
│   │   ├── RegisterView.vue        # 多步骤注册页
│   │   ├── AccountView.vue         # 账户设置（信息/偏好/安全）
│   │   └── NotFoundView.vue        # 404 页面
│   ├── App.vue                 # 根组件
│   └── main.js                 # 入口文件
├── index.html
├── vite.config.js              # Vite 配置（含后端代理）
└── package.json
```

## 页面路由

| 路径 | 页面 | 说明 |
|------|------|------|
| `/` | 首页 | Hero 轮播、分类导航、商品展示 |
| `/category/:catid` | 分类页 | 商品列表，支持排序/切换视图 |
| `/product/:productid` | 商品详情 | 规格选择、加入购物车 |
| `/item/:itemid` | 规格详情 | 单个商品规格详情 |
| `/search?keyword=` | 搜索结果 | 支持分类过滤和排序 |
| `/cart` | 购物车 | 商品管理、数量调整 |
| `/checkout` | 结算 | 三步结算流程 |
| `/order/success/:id` | 下单成功 | 订单确认页 |
| `/orders` | 订单列表 | 历史订单 |
| `/orders/:id` | 订单详情 | 订单状态和明细 |
| `/login` | 登录 | 用户认证 |
| `/register` | 注册 | 三步注册流程 |
| `/account` | 账户设置 | 个人信息/偏好/安全 |

## 与后端对接的 API 接口

后端接口默认地址：`http://localhost:8080`，Vite 开发服务器自动代理 `/api` 路径。

```
POST /api/auth/login          - 登录
POST /api/auth/register       - 注册
POST /api/auth/logout         - 退出
GET  /api/auth/me             - 获取当前用户信息

GET  /api/categories          - 获取所有分类
GET  /api/categories/:catid   - 获取单个分类

GET  /api/products            - 商品列表（支持分页、关键词筛选）
GET  /api/products/:productid - 商品详情（含 items 列表）
GET  /api/products/category/:catid - 按分类获取商品
GET  /api/products/search     - 关键词搜索

GET  /api/items/:itemid       - 规格详情
GET  /api/items/:itemid/inventory - 库存查询

GET  /api/cart                - 获取购物车
POST /api/cart/add            - 添加商品
PUT  /api/cart/update         - 更新数量
DELETE /api/cart/remove/:id   - 删除商品

POST /api/orders              - 创建订单
GET  /api/orders              - 获取订单列表
GET  /api/orders/:orderid     - 获取订单详情

GET  /api/account             - 获取账户信息
PUT  /api/account             - 更新账户信息
GET  /api/account/profile     - 获取偏好设置
PUT  /api/account/profile     - 更新偏好设置
PUT  /api/account/password    - 修改密码
```

## 快速开始

```bash
# 安装依赖
npm install

# 启动开发服务器（自动代理到后端 localhost:8080）
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

## 开发说明

- 项目已内置 **mock 数据**，无需后端即可查看所有前端页面效果
- 购物车数据通过 `localStorage` 持久化，刷新不丢失
- 用户 Token 存储在 `localStorage`（`petstore_token`）
- 演示账户：`ACID/ACID` 或 `j2ee/j2ee`（对接后端后可用）
- 图片使用 Unsplash 占位图，对接后端后替换为 `/images/` 路径
