# 实验二：重构前后端分离的 MyPetStore 用户端 — 模块分析

> 来源：《软件开发架构平台》实验指导书2024级_实验二

## 实验目标

基于前后端分离架构，使用 Spring Boot + Spring MVC + MyBatis Plus（后端）和 Vue + Vite（前端）重构 JPetStore 前台用户端。

---

## 一、后端模块（Spring Boot + MyBatis Plus）

### 1. 基础架构
- [x] Spring Boot 项目骨架（`PetStoreApplication`）
- [x] MyBatis Plus 配置（`MybatisPlusConfig`，驼峰映射、ID 手动输入、SQL 日志）
- [x] 全局异常处理（`GlobalExceptionHandler`，BusinessException 统一拦截）
- [x] 统一响应封装（`Result<T>` 含 code/message/data，`PageResult<T>` 含分页信息）
- [x] CORS / 静态资源配置 + 拦截器注册（`WebMvcConfig`）
- [x] JWT 鉴权（`JwtUtil` 生成/验证/解析，`JwtAuthInterceptor` 拦截返回 401，`UserContext` ThreadLocal）
- [x] Token 黑名单（`TokenBlacklistMapper` + `TokenBlacklistCleanupTask` 定时清理过期 token）
- [x] 数据初始化（`DataInitializer` 启动时创建 j2ee / testuser / ACID 三个演示用户 + bcrypt 密码）

### 2. 商品模块
- [x] Category 分类 — `CategoryController` 含 getAllCategories（带横幅数据）、getCategoryById
- [x] Product 产品 — `ProductController` 含列表（关键词+分类+分页）、搜索、详情（含规格列表+库存）
- [x] Item 商品明细 — `ItemController` 含详情+库存查询
- [x] `ProductServiceImpl` 使用 JOIN 查询避免 N+1，buildProductVO 区分列表/详情加载策略
- [x] Inventory 库存扣减 — `InventoryMapper.decreaseInventory` 在 `OrderServiceImpl` 下单时事务性扣减

### 3. 用户模块
- [x] 注册 — `AuthController.register` → `AuthServiceImpl.register`（用户名去重、bcrypt 加密、自动创建 Profile、注册即登录返回 Token）
- [x] 登录 — `AuthController.login` → bcrypt 密码验证 → JWT Token 签发
- [x] 登出 — `AuthController.logout` → Token 加入黑名单
- [x] 获取当前用户 — `AuthController.getCurrentUser` → ThreadLocal 读取 accountId
- [x] 账户信息查看与编辑 — `AccountController` GET/PUT `/api/account`（支持部分字段更新）
- [x] 偏好设置 — `AccountController` GET/PUT `/api/account/profile`（不存在则自动创建）
- [x] 密码修改 — `AccountController` PUT `/api/account/password`（旧密码验证 + bcrypt 新密码）

### 4. 订单模块
- [x] Cart 购物车 — `CartController` 含查看/添加/更新数量/删除单项/清空，全部 JWT 保护，持久化到数据库
- [x] Cart VO 构建 — `CartServiceImpl.toVOList` 补充商品名称、单价、图片（从 HTML descn 中提取）
- [x] 下单 — `OrderController.createOrder` → `OrderServiceImpl` 流程：校验购物车非空 → 生成唯一 orderId（sequence 表 + synchronized）→ 插入订单 → 插入 LineItem + 扣减库存（事务回滚保护）→ 插入初始状态 "P" → 清空购物车
- [x] 订单列表 — 分页查询 + 最新状态
- [x] 订单详情 — 含权限校验（只能看自己的）+ LineItem + 状态历史
- [x] 订单状态更新 — PUT `/api/orders/{orderid}/status`（管理员功能，追加状态记录）

### 5. 其他
- [x] 商品搜索 — `ProductController` 支持 keyword 参数全文模糊搜索
- [x] Bannerdata — `CategoryServiceImpl` 查询分类时关联横幅图
- [x] Supplier / Sequence / Inventory — Mapper 均已存在且在业务流程中正确调用

---

## 二、前端模块（Vue 3 + Vite）

### 1. 脚手架
- [x] Vite + Vue 3 项目骨架
- [x] Vue Router（14 条路由，懒加载，`requiresAuth` / `guestOnly` 导航守卫，scrollBehavior）
- [x] Pinia 状态管理（`auth.js` 用户状态 + `cart.js` 购物车状态 + `app.js` 全局通知）
- [x] Axios 封装（`api/index.js`：baseURL `/api`、token 拦截器自动附加 Authorization、401 自动跳转登录）
- [x] Vite 代理配置（`/api` → `localhost:8080`，`/images` → `localhost:8080`）

### 2. 通用组件（8 个，全部实现完整）
- [x] `AppHeader.vue` — 顶部导航栏（Logo / 搜索 / 购物车角标 / 用户菜单）
- [x] `AppFooter.vue` — 页脚
- [x] `Breadcrumb.vue` — 面包屑导航
- [x] `LoadingSpinner.vue` — 加载中动画
- [x] `EmptyState.vue` — 空数据占位（含图标/文字/跳转按钮）
- [x] `Pagination.vue` — 分页组件
- [x] `ProductCard.vue` — 商品卡片（图片/名称/价格/分类标签）
- [x] `CategoryCard.vue` — 分类卡片（横幅图/分类名/跳转）

### 3. 页面视图（14 个，逐文件验证）

| 页面 | 文件 | 行数 | 状态 | 验证要点 |
|------|------|------|------|----------|
| 首页 | `HomeView.vue` | ~708 | [x] 已完成 | Hero 轮播、快捷分类导航、分类卡片、按类型展示商品、促销横幅、信任徽章 |
| 分类浏览 | `CategoryView.vue` | — | [x] 已完成 | 分类筛选 + 分页 |
| 商品详情 | `ProductDetailView.vue` | ~534 | [x] 已完成 | 图片展示、规格选择器、数量控制、加入购物车/立即购买、相关商品推荐 |
| 规格详情 | `ItemDetailView.vue` | — | [x] 已完成 | 单一规格详情 + 库存显示 |
| 搜索 | `SearchView.vue` | — | [x] 已完成 | 关键词搜索 + 结果分页 |
| 购物车 | `CartView.vue` | ~479 | [x] 已完成 | 全选/单选、数量增减、删除、订单摘要、空状态、TransitionGroup 动画 |
| 结算 | `CheckoutView.vue` | ~728 | [x] 已完成 | 三步向导（收货→支付→确认）、地址表单验证、配送方式选择、支付方式、卡号格式化、提交订单 |
| 下单成功 | `OrderSuccessView.vue` | — | [x] 已完成 | 订单确认页面 |
| 订单列表 | `OrderListView.vue` | ~262 | [x] 已完成 | 状态筛选标签（全部/待处理/已发货/已完成）、订单卡片、商品预览图 |
| 订单详情 | `OrderDetailView.vue` | — | [x] 已完成 | 订单信息 + 状态历程 |
| 登录 | `LoginView.vue` | ~362 | [x] 已完成 | 双栏布局、演示账户快捷填充、表单验证、错误提示、重定向支持 |
| 注册 | `RegisterView.vue` | — | [x] 已完成 | 注册表单 + 验证 |
| 个人中心 | `AccountView.vue` | — | [x] 已完成 | 账户信息编辑 + 偏好设置 + 密码修改 |
| 404 | `NotFoundView.vue` | — | [x] 已完成 | 404 占位页面 |

### 4. 前端数据层
- [x] `stores/auth.js` — 登录/注册/登出/获取用户，localStorage 持久化，登录后自动同步购物车
- [x] `stores/cart.js` — 增删改查 + 服务端同步 + localStorage 保存选中状态 + 批量操作
- [x] `stores/app.js` — 全局消息通知（success/error）
- [x] `api/auth.js` — login / register / logout / getCurrentUser
- [x] `api/category.js` — getAll / getById
- [x] `api/product.js` — getList / getByCategory / search / getById / getItemById
- [x] `api/cart.js` — getCart / addItem / updateItem / removeItem / clearCart
- [x] `api/order.js` — createOrder / getOrders / getOrderById
- [x] `api/account.js` — getAccount / updateAccount / getProfile / updateProfile / changePassword
- [x] `utils/helpers.js` — CATEGORY_META、formatDate、getOrderStatusLabel、parseProductDesc

---

## 三、待完成 / 待验证项

1. **[ ] 数据库商品数据** — `DataInitializer` 只初始化了 3 个演示用户，MySQL `petstore` 数据库的 category / product / item / inventory / bannerdata 表需要有初始数据才能正常展示。需要准备 SQL 初始化脚本或让 `DataInitializer` 也填充商品数据。

2. **[ ] 后端启动验证** — 当前前端 `/api/categories` 报 `ECONNREFUSED`，需启动后端 `mvn spring-boot:run` 并确保 MySQL 已运行、`petstore` 库已建好。

3. **[ ] 端到端流程测试** — 启动前后端后，完整走通以下链路：
   - 首页浏览 → 分类筛选 → 商品详情 → 选择规格 → 加入购物车
   - 购物车 → 选中商品 → 结算（三步向导）→ 提交订单 → 订单详情查看
   - 注册 → 登录 → 个人中心编辑 → 登出 → 重新登录

4. **[ ] 实验报告撰写** — 参照模板编写，含问题记录与解决方案，不少于 500 字心得，末尾附小组成员分工。
