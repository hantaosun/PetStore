# JPetStore — 前后端分离宠物商城

> 中南大学软件学院《软件开发架构平台》课程实验二  
> Spring Boot 3 + Vue 3 + MyBatis Plus + JWT + MySQL

---

## 目录

- [项目概述](#项目概述)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [快速启动](#快速启动)
- [功能清单](#功能清单)
- [数据库设计](#数据库设计)
- [API 接口](#api-接口)
- [前端架构](#前端架构)
- [后端架构](#后端架构)
- [部署说明](#部署说明)

---

## 项目概述

基于前后端分离架构重构的 JPetStore 宠物商城用户端，支持商品浏览、搜索、购物车、下单结算、订单管理、评价系统、心愿单、优惠券、促销等完整电商功能。

### 核心特性

- **RESTful API** — 完整的 REST 风格接口，Knife4j 自动生成文档（`/doc.html`）
- **JWT 认证** — 无状态登录，Token 黑名单机制
- **数据库持久化** — 购物车、订单、评价等全量落库
- **事务保护** — 下单扣库存、取消恢复库存等关键操作均有事务
- **响应式布局** — 移动端 + 桌面端自适应
- **邮件通知** — 忘记密码和邮箱验证支持真实邮件发送

---

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.4 | 应用框架 |
| Spring MVC | 6.1.5 | REST 控制器 |
| MyBatis Plus | 3.5.6 | ORM / 数据库操作 |
| JJWT | 0.12.5 | JWT 令牌签发与校验 |
| Spring Security Crypto | 6.x | BCrypt 密码加密 |
| Knife4j | 4.5.0 | API 文档生成 |
| Spring Mail | 3.2.4 | 邮件发送 |
| MySQL | 8.0 | 关系数据库 |
| Maven | 3.x | 构建工具 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.x | UI 框架 |
| Vite | 5.4 | 构建工具 |
| Vue Router | 4.x | 路由管理 |
| Pinia | 2.x | 状态管理 |
| Axios | 1.x | HTTP 请求 |

---

## 项目结构

```
PetStore/
├── backend/                         # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/petstore/
│       │   ├── PetStoreApplication.java      # 启动入口
│       │   ├── common/
│       │   │   ├── Result.java               # 统一响应体 {code, message, data}
│       │   │   ├── PageResult.java           # 分页响应体
│       │   │   └── exception/
│       │   │       ├── BusinessException.java # 业务异常
│       │   │       └── GlobalExceptionHandler.java # 全局异常处理
│       │   ├── config/
│       │   │   ├── WebMvcConfig.java          # CORS + 拦截器 + 静态资源
│       │   │   ├── MybatisPlusConfig.java     # MyBatis Plus 配置
│       │   │   ├── MailConfig.java            # 邮件发送配置
│       │   │   └── DataInitializer.java       # 演示数据初始化
│       │   ├── controller/                    # 控制器层 (10个)
│       │   │   ├── AuthController.java        # 登录/注册/登出/忘记密码/邮箱验证
│       │   │   ├── AccountController.java     # 账户信息/偏好/密码/头像
│       │   │   ├── CategoryController.java    # 分类查询
│       │   │   ├── ProductController.java     # 商品列表/详情/搜索
│       │   │   ├── ItemController.java        # 规格详情/库存
│       │   │   ├── CartController.java        # 购物车 CRUD
│       │   │   ├── OrderController.java       # 下单/订单列表/详情/取消
│       │   │   ├── ReviewController.java      # 评价发表/列表
│       │   │   ├── WishlistController.java    # 心愿单
│       │   │   ├── AddressController.java     # 收货地址簿
│       │   │   ├── CouponController.java      # 优惠券验证
│       │   │   ├── StockNotificationController.java # 到货通知
│       │   │   ├── ReturnRequestController.java     # 退货申请
│       │   │   ├── ConfigController.java      # 公开配置
│       │   │   └── FileController.java        # 文件访问
│       │   ├── service/                       # 服务接口 (7个)
│       │   │   ├── AuthService.java
│       │   │   ├── AccountService.java
│       │   │   ├── CategoryService.java
│       │   │   ├── ProductService.java
│       │   │   ├── CartService.java
│       │   │   ├── OrderService.java
│       │   │   └── ReviewService.java
│       │   ├── service/impl/                  # 服务实现 (7个)
│       │   ├── entity/                        # 数据实体 (17个)
│       │   ├── mapper/                        # MyBatis Mapper (17个)
│       │   ├── dto/                           # 请求体 DTO (5个)
│       │   ├── vo/                            # 响应体 VO (10个)
│       │   └── security/
│       │       ├── JwtUtil.java               # JWT 工具类
│       │       ├── JwtAuthInterceptor.java    # JWT 拦截器
│       │       └── UserContext.java           # ThreadLocal 用户上下文
│       └── resources/
│           ├── application.yml                # 应用配置
│           └── schema.sql                     # 数据库建表 + 初始数据
│
├── frontend/                        # Vue 3 前端
│   ├── vite.config.js               # Vite 配置（含 /api 代理）
│   ├── index.html
│   └── src/
│       ├── main.js                  # 入口
│       ├── App.vue                  # 根组件
│       ├── router/index.js          # 路由定义 (16条路由)
│       ├── api/                     # API 请求模块 (8个)
│       │   ├── index.js             # Axios 实例 + 拦截器
│       │   ├── auth.js              # 认证接口
│       │   ├── account.js           # 账户接口
│       │   ├── category.js          # 分类接口
│       │   ├── product.js           # 商品接口
│       │   ├── cart.js              # 购物车接口
│       │   ├── order.js             # 订单接口
│       │   ├── review.js            # 评价接口
│       │   ├── wishlist.js          # 心愿单接口
│       │   └── address.js           # 地址簿接口
│       ├── stores/                  # Pinia 状态管理 (4个)
│       │   ├── auth.js              # 用户认证状态
│       │   ├── cart.js              # 购物车状态
│       │   ├── app.js               # 全局通知
│       │   └── history.js           # 浏览历史
│       ├── components/
│       │   ├── layout/
│       │   │   ├── AppHeader.vue    # 顶部导航栏
│       │   │   └── AppFooter.vue    # 底部信息栏
│       │   └── common/              # 通用组件 (8个)
│       │       ├── ProductCard.vue  # 商品卡片
│       │       ├── CategoryCard.vue # 分类卡片
│       │       ├── Breadcrumb.vue   # 面包屑
│       │       ├── LoadingSpinner.vue
│       │       ├── EmptyState.vue
│       │       └── Pagination.vue
│       ├── views/                   # 页面视图 (16个)
│       │   ├── HomeView.vue         # 首页
│       │   ├── CategoryView.vue     # 分类列表
│       │   ├── ProductDetailView.vue # 商品详情
│       │   ├── ItemDetailView.vue   # 规格详情
│       │   ├── SearchView.vue       # 搜索结果
│       │   ├── CartView.vue         # 购物车
│       │   ├── CheckoutView.vue     # 结算页
│       │   ├── OrderListView.vue    # 订单列表
│       │   ├── OrderDetailView.vue  # 订单详情
│       │   ├── OrderSuccessView.vue # 下单成功
│       │   ├── AccountView.vue      # 个人中心
│       │   ├── LoginView.vue        # 登录
│       │   ├── RegisterView.vue     # 注册
│       │   ├── WishlistView.vue     # 心愿单
│       │   ├── InfoPage.vue         # 信息页面
│       │   └── NotFoundView.vue     # 404
│       ├── utils/
│       │   └── helpers.js           # 工具函数（图片/日期/分类元数据）
│       └── assets/styles/
│           └── main.css             # 全局样式
│
├── doc/                            # 实验文档
│   └── 《软件开发架构平台》实验指导书2024级_实验二.doc
│
└── .claude/                        # 项目分析文档
    ├── experiment-modules.md       # 实验模块分析
    ├── missing-features.md         # 缺失功能清单（已全部完成）
    ├── completeness-assessment.md  # 完整度评估报告
    └── plan-*.md                   # 各功能实现规划
```

---

## 快速启动

### 前置环境

- JDK 17+
- Node.js 18+
- MySQL 8.0
- Maven 3.x

### 1. 数据库

创建数据库并导入初始数据：

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

或者让应用自动建表：`application.yml` 中 `spring.sql.init.mode: always`。

### 2. 后端

```bash
cd backend

# 修改 application.yml 中的数据库密码
# spring.datasource.password: 你的密码

mvn spring-boot:run
# 启动在 http://localhost:8080
# API 文档: http://localhost:8080/doc.html
```

### 3. 前端

```bash
cd frontend

npm install
npx vite
# 启动在 http://localhost:5173
# 自动代理 /api → localhost:8080
```

### 4. 演示账户

| 用户名 | 密码 | 说明 |
|--------|------|------|
| `j2ee` | `j2ee` | 演示用户 1 |
| `testuser` | `testuser` | 演示用户 2 |
| `ACID` | `ACID` | 演示用户 3 |

---

## 功能清单

### 商品模块
- [x] 首页（Hero 轮播、分类快捷导航、按类型推荐）
- [x] 分类浏览（网格/列表双视图、排序、分页）
- [x] 商品详情（多规格选择、库存展示、多图切换）
- [x] 关键词搜索
- [x] 促销价展示（原价划线）
- [x] 最近浏览记录

### 用户模块
- [x] 注册/登录/登出（JWT + BCrypt）
- [x] 忘记密码（邮件重置令牌）
- [x] 邮箱验证（邮件验证码）
- [x] 个人信息编辑
- [x] 偏好设置
- [x] 密码修改
- [x] 头像上传
- [x] 收货地址簿 CRUD

### 购物与订单
- [x] 购物车（增删改、全选、持久化）
- [x] 三步结算向导（收货 → 支付 → 确认）
- [x] 优惠券/促销码
- [x] 满 ¥99 包邮
- [x] 订单创建（事务性扣减库存）
- [x] 订单列表（状态筛选、分页）
- [x] 订单详情（商品、收货信息、状态历程）
- [x] 取消订单（恢复库存）
- [x] 再次购买
- [x] 退货申请

### 互动功能
- [x] 商品评价（1-5 星 + 文字、真实头像和用户名）
- [x] 商品收藏（心愿单）
- [x] 到货通知订阅（邮件通知）

### 信息页面
- [x] 配送说明
- [x] 退换货政策
- [x] 售后服务
- [x] 常见问题
- [x] 隐私政策 / 服务条款 / Cookie 设置

---

## 数据库设计

### 核心业务表（17 张）

```
account          — 用户账户
signon           — 登录凭证（BCrypt 密码）
profile          — 用户偏好设置
category         — 宠物分类
product          — 商品
item             — 商品规格（SKU）
inventory        — 库存
supplier         — 供应商
bannerdata       — 分类横幅
orders           — 订单
lineitem         — 订单明细
orderstatus      — 订单状态历史
cart_item        — 购物车（持久化）
token_blacklist  — JWT 黑名单
```

### 扩展功能表（9 张）

```
product_review      — 商品评价
wishlist            — 心愿单
address             — 收货地址簿
product_image       — 商品多图
stock_notification  — 到货通知订阅
coupon              — 优惠券
password_reset_token — 密码重置令牌
return_request      — 退货申请
sequence            — 序列号生成
```

### 实体关系图（核心）

```
account 1──1 signon
account 1──1 profile
account 1──N cart_item ──N item
account 1──N orders ──N lineitem ──1 item
account 1──N product_review ──1 product
account 1──N wishlist ──1 product

category 1──N product 1──N item 1──1 inventory
category 1──1 bannerdata
```

---

## API 接口

### 认证 `/api/auth`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/auth/login` | 登录 | 否 |
| POST | `/auth/register` | 注册 | 否 |
| POST | `/auth/logout` | 登出 | JWT |
| GET | `/auth/me` | 当前用户信息 | JWT |
| POST | `/auth/forgot-password` | 发送重置令牌 | 否 |
| POST | `/auth/reset-password` | 重置密码 | 否 |
| POST | `/auth/send-verify-email` | 发送验证码 | JWT |
| POST | `/auth/verify-email` | 验证邮箱 | JWT |

### 商品 `/api/products`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/products` | 商品列表（keyword/category/page/size） |
| GET | `/products/category/{catid}` | 按分类查询 |
| GET | `/products/search?keyword=` | 搜索 |
| GET | `/products/{productid}` | 商品详情（含规格和库存） |
| GET | `/products/{productid}/reviews` | 商品评价列表 |

### 规格 `/api/items`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/items/{itemid}` | 规格详情 + 库存 |
| GET | `/items/{itemid}/inventory` | 查询库存 |

### 购物车 `/api/cart`（需 JWT）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/cart` | 获取购物车 |
| POST | `/cart/add` | 添加商品 |
| PUT | `/cart/update` | 更新数量 |
| DELETE | `/cart/remove/{itemid}` | 删除商品 |
| DELETE | `/cart/clear` | 清空购物车 |

### 订单 `/api/orders`（需 JWT）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/orders` | 创建订单 |
| GET | `/orders` | 订单列表（分页） |
| GET | `/orders/{orderid}` | 订单详情 |
| PUT | `/orders/{orderid}/cancel` | 取消订单 |
| PUT | `/orders/{orderid}/status` | 更新状态（管理员） |

### 其他接口

| 领域 | 路径 | 主要方法 |
|------|------|---------|
| 账户 | `/api/account` | GET/PUT 信息, GET/PUT profile, PUT password, POST avatar |
| 分类 | `/api/categories` | GET 全部, GET/{id} |
| 评价 | `/api/reviews` | POST 发表, GET 商品评价, DELETE 删除 |
| 心愿单 | `/api/wishlist` | POST 添加, DELETE 取消, GET 列表, GET check |
| 地址 | `/api/addresses` | CRUD |
| 优惠券 | `/api/coupons` | POST validate |
| 通知 | `/api/notifications/stock` | POST 订阅, GET check |
| 退货 | `/api/returns` | POST 申请, GET 列表, GET check |
| 配置 | `/api/config/public` | GET 公开配置 |
| 文件 | `/api/avatar/{filename}` | GET 头像文件 |

完整 API 文档：启动后端后访问 `http://localhost:8080/doc.html`

---

## 前端架构

### 路由设计

```
/                           → HomeView（首页）
/category/:catid             → CategoryView（分类列表）
/product/:productid          → ProductDetailView（商品详情）
/item/:itemid                → ItemDetailView（规格详情）
/search                      → SearchView（搜索）
/cart                        → CartView（购物车）
/checkout                    → CheckoutView（结算，需登录）
/order/success/:orderid      → OrderSuccessView（下单成功，需登录）
/orders                       → OrderListView（订单列表，需登录）
/orders/:orderid             → OrderDetailView（订单详情，需登录）
/wishlist                     → WishlistView（心愿单，需登录）
/account                      → AccountView（个人中心，需登录）
/login                        → LoginView（登录，游客）
/register                     → RegisterView（注册，游客）
/info/:slug                   → InfoPage（信息页）
/*                            → NotFoundView（404）
```

### 状态管理

| Store | 持久化 | 职责 |
|-------|--------|------|
| `auth` | localStorage | 用户 token、个人信息 |
| `cart` | localStorage + 服务端 | 购物车数据、选中状态 |
| `app` | 内存 | Toast 通知 |
| `history` | localStorage | 浏览历史（最近 20 条） |

### 关键交互流程

```
1. 浏览商品 → 加购 → 购物车 → 结算 → 下单成功 → 订单详情
2. 注册 → 登录 → JWT 下发 → axios 拦截器自动携带 → 访问需认证接口
3. 登录态刷新：localStorage 恢复 → fetchCurrentUser() → 更新头像等最新信息
4. 购物车持久化：localStorage 先恢复 → syncWithServer() 合并 → 双写
5. 下单事务：生成订单 → 扣减库存 → 创建状态 "P" → 清空购物车（任一步失败则回滚）
```

---

## 后端架构

### 分层结构

```
Controller  → 接收请求、参数校验、调用 Service
    ↓
Service     → 业务逻辑、事务控制
    ↓
Mapper      → 数据库操作（MyBatis Plus BaseMapper + 自定义 SQL）
    ↓
Entity      → 数据表映射
```

### 安全机制

```
JwtAuthInterceptor → 拦截指定路径 → 提取 Token → 验证有效性 → 设置 UserContext
                                                                ↓
                                                     ThreadLocal 存储 accountId
                                                                ↓
                                              Controller 通过 UserContext.get() 获取
```

1. 登录成功 → 服务端签发 JWT（含 userId + username，24h 过期）
2. 后续请求 → Axios 拦截器自动附加 `Authorization: Bearer <token>`
3. 后端拦截 → 校验签名和有效期 → 写入 ThreadLocal
4. 登出 → Token 写入黑名单表，定时清理过期记录

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 / 业务异常 |
| 401 | 未登录 / Token 无效 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 部署说明

### 开发环境

```bash
# 后端
cd backend && mvn spring-boot:run

# 前端（另一个终端）
cd frontend && npx vite
```

### 生产环境

```bash
# 后端打包
cd backend && mvn package -DskipTests
java -jar target/petstore-backend-1.0.0.jar

# 前端打包
cd frontend && npm run build
# 将 dist/ 目录部署到 Nginx 或 Spring Boot static 目录
```

### 配置要点

- `application.yml` 中修改数据库连接信息
- 邮件功能需配置 `spring.mail.*`（QQ 邮箱需开启 SMTP 并使用授权码）
- 前端 `vite.config.js` 中修改 API 代理目标地址
- JWT secret 建议生产环境使用强随机密钥

---

## 相关文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 模块分析 | `.claude/experiment-modules.md` | 实验要求与模块对应 |
| 功能扩展 | `.claude/missing-features.md` | 18 项扩展功能清单 |
| 完整度评估 | `.claude/completeness-assessment.md` | 详细评估报告 |
| 实验指导书 | `doc/` | 课程实验说明 |
