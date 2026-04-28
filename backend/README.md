# JPetStore 后端

基于 **Spring Boot 3.2 + Spring MVC + MyBatis Plus** 构建的 RESTful API 后端，为 Vue 前端提供完整的数据支撑。

---

## 技术栈

| 组件 | 技术 | 说明 |
|------|------|------|
| 框架 | Spring Boot 3.2.4 | 应用骨架 |
| Web | Spring MVC | RESTful 控制器 |
| ORM | MyBatis Plus 3.5.6 | 数据访问层 |
| 数据库 | MySQL 8.0+ | 关系型数据库 |
| 认证 | JWT (jjwt 0.11.5) | 无状态令牌认证 |
| 构建 | Maven 3.8+ | 依赖管理 |
| Java | Java 17 | 运行时 |
| 其他 | Lombok, Validation | 代码简化 + 参数校验 |

---

## 项目结构

```
backend/
├── src/main/java/com/petstore/
│   ├── PetStoreApplication.java          # 启动类 (@MapperScan)
│   ├── common/
│   │   ├── Result.java                   # 统一响应格式
│   │   ├── PageResult.java               # 分页响应格式
│   │   └── exception/
│   │       ├── BusinessException.java    # 业务异常
│   │       └── GlobalExceptionHandler.java  # 全局异常处理
│   ├── config/
│   │   ├── WebMvcConfig.java             # CORS + JWT 拦截器注册
│   │   └── MybatisPlusConfig.java        # MyBatis Plus 分页插件
│   ├── security/
│   │   ├── JwtUtil.java                  # Token 生成/解析/校验
│   │   ├── JwtAuthInterceptor.java       # JWT 认证拦截器
│   │   └── UserContext.java              # ThreadLocal 用户上下文
│   ├── entity/                           # 数据库实体类 (13张表)
│   │   ├── Account.java                  # 账户信息
│   │   ├── Signon.java                   # 登录凭证
│   │   ├── Profile.java                  # 用户偏好
│   │   ├── Category.java                 # 宠物分类
│   │   ├── Bannerdata.java               # 分类横幅
│   │   ├── Product.java                  # 商品
│   │   ├── Item.java                     # 商品规格 (SKU)
│   │   ├── Inventory.java                # 库存
│   │   ├── Orders.java                   # 订单
│   │   ├── LineItem.java                 # 订单明细
│   │   ├── OrderStatus.java              # 订单状态
│   │   ├── Supplier.java                 # 供应商
│   │   └── Sequence.java                 # 序列号生成器
│   ├── mapper/                           # MyBatis Plus Mapper 接口
│   ├── dto/                              # 请求参数对象 (接收前端数据)
│   ├── vo/                               # 响应视图对象 (返回给前端)
│   ├── service/                          # 服务接口
│   │   └── impl/                         # 服务实现
│   └── controller/                       # REST 控制器 (7个)
├── src/main/resources/
│   └── application.yml                   # 配置文件
└── pom.xml                               # Maven 依赖
```

---

## API 接口一览

### 认证 `/api/auth`

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| POST | `/api/auth/login` | 用户登录，返回 JWT Token | 否 |
| POST | `/api/auth/register` | 用户注册并自动登录 | 否 |
| GET  | `/api/auth/me` | 获取当前登录用户信息 | 是 |
| POST | `/api/auth/logout` | 登出（客户端清除 Token）| 是 |

### 分类 `/api/categories`

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/categories` | 获取所有分类（含横幅）| 否 |
| GET | `/api/categories/{catid}` | 获取单个分类详情 | 否 |

### 商品 `/api/products`

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/products` | 分页列表（支持关键词+分类筛选）| 否 |
| GET | `/api/products/{productid}` | 商品详情（含规格+库存）| 否 |
| GET | `/api/products/category/{catid}` | 按分类分页查询 | 否 |
| GET | `/api/products/search?keyword=xxx` | 全文搜索 | 否 |

### 规格 `/api/items`

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/items/{itemid}` | 规格详情（含库存）| 否 |
| GET | `/api/items/{itemid}/inventory` | 查询库存数量 | 否 |

### 购物车 `/api/cart`（需登录）

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET    | `/api/cart` | 获取当前用户购物车 | 是 |
| POST   | `/api/cart/add` | 添加商品（自动合并数量）| 是 |
| PUT    | `/api/cart/update` | 更新商品数量（0则删除）| 是 |
| DELETE | `/api/cart/remove/{itemid}` | 删除指定商品 | 是 |
| DELETE | `/api/cart/clear` | 清空购物车 | 是 |

### 订单 `/api/orders`（需登录）

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| POST | `/api/orders` | 创建订单（从购物车结算）| 是 |
| GET  | `/api/orders` | 分页查询我的订单 | 是 |
| GET  | `/api/orders/{orderid}` | 订单详情（含明细+状态历史）| 是 |

### 账户 `/api/account`（需登录）

| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | `/api/account` | 获取账户信息 | 是 |
| PUT | `/api/account` | 更新账户信息 | 是 |
| GET | `/api/account/profile` | 获取偏好设置 | 是 |
| PUT | `/api/account/profile` | 更新偏好设置 | 是 |
| PUT | `/api/account/password` | 修改密码 | 是 |

---

## 快速启动

### 1. 准备数据库

```sql
-- 创建数据库
CREATE DATABASE jpetstore CHARACTER SET utf8mb4;
-- 导入 SQL 文件
source /path/to/jpetstore.sql;
```

### 2. 修改配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/jpetstore?...
    username: root
    password: 你的密码   # ← 修改这里
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
# 服务启动在 http://localhost:8080
```

### 4. 测试接口

```bash
# 登录获取 Token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"j2ee","password":"j2ee"}'

# 获取所有分类（公开接口）
curl http://localhost:8080/api/categories

# 获取商品列表
curl http://localhost:8080/api/products?page=0&size=10

# 携带 Token 请求购物车（替换 <token>）
curl http://localhost:8080/api/cart \
  -H "Authorization: Bearer <token>"
```

---

## 统一响应格式

所有接口均返回以下格式：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

| code | 说明 |
|------|------|
| 200  | 请求成功 |
| 400  | 请求参数错误（含字段校验失败）|
| 401  | 未登录或 Token 无效 |
| 403  | 无权限（如访问他人订单）|
| 404  | 资源不存在 |
| 500  | 服务器内部错误 |

---

## 认证机制

本系统使用 **JWT（JSON Web Token）** 无状态认证：

1. 登录成功后返回 `token` 字段
2. 后续需认证的请求，在请求头中添加：
   ```
   Authorization: Bearer <token>
   ```
3. Token 默认有效期 **24小时**（可在 `application.yml` 中配置）
4. 购物车和订单接口需要认证，商品浏览接口公开访问

---

## 购物车说明

购物车数据存储在**服务器内存**（`ConcurrentHashMap`）中，以用户ID为键。

- 优点：实现简单，无需额外依赖
- 限制：服务重启后购物车数据丢失
- 生产环境建议：迁移至 Redis 进行持久化存储

---

## 数据库设计要点

| 表 | 说明 |
|----|------|
| `signon` | 登录凭证（username + password）|
| `account` | 账户详细信息（userid 与 signon.username 一致）|
| `profile` | 用户偏好（语言、最爱分类、个性化开关）|
| `category` | 5个宠物分类（FISH/DOGS/CATS/BIRDS/REPTILES）|
| `product` | 商品（包含描述中的图片路径）|
| `item` | 商品规格/SKU（attr1~5 描述具体规格）|
| `inventory` | 库存数量 |
| `orders` | 订单主表 |
| `lineitem` | 订单明细（复合主键：orderid + linenum）|
| `orderstatus` | 订单状态历史 |
| `sequence` | 订单ID序列号生成器 |
