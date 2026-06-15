# 商品评价功能 — 实现规划

## 1. 数据库

新增表 `product_review`：
```sql
CREATE TABLE IF NOT EXISTS product_review (
    id INT AUTO_INCREMENT PRIMARY KEY,
    productid VARCHAR(30) NOT NULL COMMENT '商品ID',
    account_id INT NOT NULL COMMENT '用户ID',
    order_id INT NOT NULL COMMENT '订单ID（只有购买过才能评价）',
    rating TINYINT NOT NULL COMMENT '评分 1-5',
    content TEXT COMMENT '评价内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (productid) REFERENCES product(productid),
    FOREIGN KEY (account_id) REFERENCES account(id),
    FOREIGN KEY (order_id) REFERENCES orders(orderid),
    UNIQUE KEY uk_order_product (order_id, productid, account_id)
);
```

## 2. 后端新增文件

| 文件 | 说明 |
|------|------|
| `entity/ProductReview.java` | 实体类 |
| `mapper/ProductReviewMapper.java` | MyBatis-Plus Mapper |
| `dto/CreateReviewDTO.java` | 创建评价请求 |
| `vo/ReviewVO.java` | 评价展示 |
| `service/ReviewService.java` | 接口 |
| `service/impl/ReviewServiceImpl.java` | 实现 |
| `controller/ReviewController.java` | REST API |

## 3. API 设计

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/reviews` | 创建评价（需JWT） |
| GET | `/api/products/{productid}/reviews` | 获取商品评价列表（分页） |
| GET | `/api/reviews/check/{productid}` | 检查当前用户是否已购买该商品（可评价） |
| DELETE | `/api/reviews/{id}` | 删除自己的评价 |

## 4. 前端修改

| 文件 | 说明 |
|------|------|
| `api/review.js` | 新增 API 模块 |
| `views/ProductDetailView.vue` | 底部新增评价区域（评价列表 + 评分表单） |

## 5. 前端UI设计

- 评价列表：星标 + 用户名 + 时间 + 内容
- 评分表单：5星点击评分 + 文字输入框 + 提交按钮
- 只有购买过该商品的用户才能看到评价表单
- 整体评价统计：平均分 + 评价数量
