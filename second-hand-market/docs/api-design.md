# 二手市场系统 RESTful API 接口设计

## 基础说明

- **Base URL**: `http://localhost:8080/api/v1`
- **认证方式**: JWT Token (Header: `Authorization: Bearer {token}`)
- **响应格式**: JSON

### 统一响应结构

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1234567890
}
```

---

## 1. 用户模块 (User Module)

### 1.1 用户认证

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| POST | `/auth/register` | 用户注册 | ❌ |
| POST | `/auth/login` | 用户登录 | ❌ |
| POST | `/auth/logout` | 用户登出 | ✅ |
| POST | `/auth/refresh-token` | 刷新Token | ✅ |
| GET | `/auth/captcha` | 获取验证码 | ❌ |

### 1.2 用户信息

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/users/profile` | 获取当前用户信息 | ✅ |
| PUT | `/users/profile` | 更新用户信息 | ✅ |
| PUT | `/users/password` | 修改密码 | ✅ |
| POST | `/users/avatar` | 上传头像 | ✅ |
| GET | `/users/{userId}` | 获取指定用户公开信息 | ❌ |
| GET | `/users/{userId}/products` | 获取用户发布的商品 | ❌ |

### 1.3 用户地址

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/users/addresses` | 获取地址列表 | ✅ |
| POST | `/users/addresses` | 添加地址 | ✅ |
| PUT | `/users/addresses/{id}` | 更新地址 | ✅ |
| DELETE | `/users/addresses/{id}` | 删除地址 | ✅ |
| PUT | `/users/addresses/{id}/default` | 设置默认地址 | ✅ |

---

## 2. 商品模块 (Product Module)

### 2.1 商品管理

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/products` | 获取商品列表(分页、筛选、排序) | ❌ |
| GET | `/products/{id}` | 获取商品详情 | ❌ |
| POST | `/products` | 发布商品 | ✅ |
| PUT | `/products/{id}` | 更新商品信息 | ✅ |
| DELETE | `/products/{id}` | 删除商品 | ✅ |
| PUT | `/products/{id}/status` | 上架/下架商品 | ✅ |
| POST | `/products/images` | 上传商品图片 | ✅ |
| GET | `/products/my` | 获取我发布的商品 | ✅ |

**商品列表查询参数示例**:
```
GET /products?page=1&size=20&categoryId=1&keyword=手机&minPrice=100&maxPrice=5000&sort=price_asc
```

排序选项:
- `time_desc`: 按时间降序(最新)
- `time_asc`: 按时间升序
- `price_desc`: 按价格降序
- `price_asc`: 按价格升序
- `hot_desc`: 按热度降序(浏览量)
- `like_desc`: 按点赞数降序

### 2.2 商品分类

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/categories` | 获取分类树 | ❌ |
| GET | `/categories/{id}` | 获取分类详情 | ❌ |
| GET | `/categories/{id}/children` | 获取子分类 | ❌ |

### 2.3 商品互动

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| POST | `/products/{id}/like` | 点赞商品 | ✅ |
| DELETE | `/products/{id}/like` | 取消点赞 | ✅ |
| POST | `/products/{id}/favorite` | 收藏商品 | ✅ |
| DELETE | `/products/{id}/favorite` | 取消收藏 | ✅ |
| GET | `/products/favorites` | 获取我的收藏 | ✅ |
| POST | `/products/{id}/view` | 增加浏览量 | ❌ |

### 2.4 商品评论

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/products/{id}/comments` | 获取商品评论列表 | ❌ |
| POST | `/products/{id}/comments` | 发表评论 | ✅ |
| DELETE | `/comments/{id}` | 删除评论 | ✅ |
| POST | `/comments/{id}/reply` | 回复评论 | ✅ |

---

## 3. 交易模块 (Order Module)

### 3.1 订单管理

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| POST | `/orders` | 创建订单 | ✅ |
| GET | `/orders` | 获取订单列表 | ✅ |
| GET | `/orders/{orderNo}` | 获取订单详情 | ✅ |
| PUT | `/orders/{orderNo}/cancel` | 取消订单 | ✅ |
| PUT | `/orders/{orderNo}/pay` | 支付订单 | ✅ |
| PUT | `/orders/{orderNo}/deliver` | 发货(卖家) | ✅ |
| PUT | `/orders/{orderNo}/receive` | 确认收货(买家) | ✅ |
| GET | `/orders/buyer` | 获取买家订单列表 | ✅ |
| GET | `/orders/seller` | 获取卖家订单列表 | ✅ |

**订单状态查询参数**:
```
GET /orders?status=1&page=1&size=20
```

状态值:
- `1`: 待支付
- `2`: 待发货
- `3`: 待收货
- `4`: 已完成
- `5`: 已取消

---

## 4. 消息模块 (Message Module)

### 4.1 站内消息

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/messages` | 获取消息列表 | ✅ |
| GET | `/messages/{id}` | 获取消息详情 | ✅ |
| POST | `/messages` | 发送消息 | ✅ |
| PUT | `/messages/{id}/read` | 标记已读 | ✅ |
| PUT | `/messages/read-all` | 全部标记已读 | ✅ |
| DELETE | `/messages/{id}` | 删除消息 | ✅ |
| GET | `/messages/unread-count` | 获取未读消息数 | ✅ |
| GET | `/messages/conversations` | 获取会话列表 | ✅ |
| GET | `/messages/conversations/{userId}` | 获取与某用户的聊天记录 | ✅ |

---

## 5. 文件上传模块 (Upload Module)

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| POST | `/upload/image` | 上传单张图片 | ✅ |
| POST | `/upload/images` | 批量上传图片 | ✅ |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "url": "https://cdn.example.com/images/xxx.jpg",
    "filename": "xxx.jpg",
    "size": 102400
  }
}
```

---

## 6. 统计模块 (Statistics Module)

| 方法 | 路径 | 说明 | 是否需要认证 |
|------|------|------|-------------|
| GET | `/statistics/overview` | 获取首页统计数据 | ❌ |
| GET | `/statistics/user` | 获取用户统计数据 | ✅ |

---

## 接口详细示例

### 示例 1: 用户注册

**请求**:
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "zhangsan",
  "password": "123456",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "captcha": "1234"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "username": "zhangsan",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  },
  "timestamp": 1234567890
}
```

### 示例 2: 获取商品列表

**请求**:
```http
GET /api/v1/products?page=1&size=20&categoryId=1&sort=time_desc
```

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 100,
    "page": 1,
    "size": 20,
    "pages": 5,
    "list": [
      {
        "id": 1,
        "title": "iPhone 14 Pro 256G",
        "price": 6999.00,
        "originalPrice": 8999.00,
        "mainImage": "https://cdn.example.com/xxx.jpg",
        "condition": 2,
        "location": "北京市",
        "viewCount": 1234,
        "likeCount": 56,
        "favoriteCount": 23,
        "status": 1,
        "seller": {
          "id": 10,
          "nickname": "卖家昵称",
          "avatar": "https://cdn.example.com/avatar.jpg",
          "creditScore": 98
        },
        "createdAt": "2024-01-01 12:00:00"
      }
    ]
  },
  "timestamp": 1234567890
}
```

### 示例 3: 创建订单

**请求**:
```http
POST /api/v1/orders
Authorization: Bearer {token}
Content-Type: application/json

{
  "productId": 1,
  "quantity": 1,
  "addressId": 5,
  "remark": "尽快发货"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "orderNo": "202401010001",
    "productId": 1,
    "totalAmount": 6999.00,
    "status": 1,
    "createdAt": "2024-01-01 12:00:00"
  },
  "timestamp": 1234567890
}
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或Token过期 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 409 | 资源冲突(如用户名已存在) |
| 500 | 服务器内部错误 |
| 1001 | 用户名或密码错误 |
| 1002 | 验证码错误 |
| 2001 | 商品不存在 |
| 2002 | 商品已下架 |
| 2003 | 库存不足 |
| 3001 | 订单不存在 |
| 3002 | 订单状态不允许此操作 |
