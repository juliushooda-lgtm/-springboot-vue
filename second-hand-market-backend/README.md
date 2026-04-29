# 二手市场系统 - 后端核心模块

## 项目简介

基于 Spring Boot 3.x + MySQL 8.x + Redis 的二手市场系统后端核心模块，实现了高并发场景下的商品浏览和订单防超卖功能。

## 技术栈

- **JDK**: 21
- **Spring Boot**: 3.2.0
- **MySQL**: 8.x
- **Redis**: 用于缓存和分布式锁
- **MyBatis-Plus**: 3.5.5
- **Redisson**: 3.25.2 (分布式锁)
- **JWT**: 0.12.3 (用户认证)
- **Hutool**: 5.8.24 (工具类)

## 核心功能

### 1. 全局配置

✅ **统一响应结构** (`Result<T>`)
- 标准化的API响应格式
- 支持成功/失败响应
- 包含时间戳

✅ **全局异常处理** (`GlobalExceptionHandler`)
- 业务异常处理
- 参数校验异常处理
- 统一错误码管理

✅ **Redis配置**
- 基于Jackson的JSON序列化
- 支持Java 8时间类型
- String和Object两种模板

### 2. 商品模块（高并发优化）

#### 2.1 商品列表查询
- ✅ 支持分类、关键词、价格区间筛选
- ✅ 支持多种排序方式（时间、价格、热度、点赞）
- ✅ 分页查询

#### 2.2 热门商品列表（带缓存）
```java
// 缓存策略
- 缓存时间：5分钟
- 添加随机过期时间（0-60秒）防止缓存雪崩
- 按浏览量排序
```

#### 2.3 商品详情（防缓存击穿）
```java
// 防击穿方案
1. 优先查询Redis缓存
2. 使用Redisson分布式锁
3. 双重检查锁定（DCL）
4. 添加随机过期时间防止缓存雪崩
5. 缓存时间：30分钟 + 0-300秒随机值
```

**核心代码**：
```java
// 使用Redisson分布式锁
RLock lock = redissonClient.getLock(lockKey);
boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);

// 双重检查
cached = redisUtil.get(cacheKey);
if (cached != null) {
    return (ProductDetailVO) cached;
}

// 查询数据库并写入缓存
ProductDetailVO detail = productMapper.selectProductDetail(productId);
redisUtil.set(cacheKey, detail, expireTime, TimeUnit.SECONDS);
```

### 3. 订单模块（防超卖）

#### 3.1 核心防超卖方案

**三层防护**：

1️⃣ **Redis + Lua脚本**（第一道防线）
```lua
-- 原子性扣减库存
if redis.call('exists', KEYS[1]) == 0 then 
    return -1  -- 商品不存在
end 
local stock = tonumber(redis.call('get', KEYS[1])) 
if stock >= tonumber(ARGV[1]) then 
    redis.call('decrby', KEYS[1], ARGV[1]) 
    return 1  -- 扣减成功
else 
    return 0  -- 库存不足
end
```

2️⃣ **分布式锁**（防止重复下单）
```java
// 防止同一用户对同一商品重复下单
String lockKey = RedisKeyConstant.getOrderCreateLockKey(userId, productId);
RLock lock = redissonClient.getLock(lockKey);
lock.tryLock(3, 10, TimeUnit.SECONDS);
```

3️⃣ **数据库乐观锁**（最后一道防线）
```sql
UPDATE product 
SET stock = stock - #{quantity} 
WHERE id = #{productId} 
  AND stock >= #{quantity} 
  AND deleted = 0
```

#### 3.2 订单创建流程

```
1. 获取分布式锁（防止重复下单）
   ↓
2. 校验商品信息（状态、库存、权限）
   ↓
3. 初始化Redis库存（如果不存在）
   ↓
4. Lua脚本扣减Redis库存（原子操作）
   ↓
5. 扣减数据库库存（乐观锁）
   ↓
6. 创建订单记录
   ↓
7. 失败时回滚Redis库存
```

#### 3.3 异常处理

```java
try {
    // 扣减数据库库存
    int updateCount = productMapper.deductStock(productId, quantity);
    if (updateCount == 0) {
        // 回滚Redis库存
        redisUtil.rollbackStock(stockKey, quantity);
        throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH);
    }
    // 创建订单
    orderMapper.insert(order);
} catch (Exception e) {
    // 发生异常，回滚Redis库存
    redisUtil.rollbackStock(stockKey, quantity);
    throw e;
}
```

## 项目结构

```
src/main/java/com/market/
├── common/                          # 公共模块
│   ├── constant/                    # 常量
│   │   └── RedisKeyConstant.java   # Redis Key常量
│   ├── exception/                   # 异常处理
│   │   ├── BusinessException.java
│   │   ├── ErrorCode.java
│   │   └── GlobalExceptionHandler.java
│   ├── result/                      # 响应结果
│   │   ├── Result.java
│   │   └── PageResult.java
│   └── utils/                       # 工具类
│       ├── JwtUtil.java
│       └── RedisUtil.java
├── config/                          # 配置类
│   ├── RedisConfig.java
│   └── MyBatisPlusConfig.java
├── module/                          # 业务模块
│   ├── product/                     # 商品模块
│   │   ├── controller/
│   │   ├── service/
│   │   ├── mapper/
│   │   ├── entity/
│   │   └── dto/
│   └── order/                       # 订单模块
│       ├── controller/
│       ├── service/
│       ├── mapper/
│       ├── entity/
│       └── dto/
└── SecondHandMarketApplication.java # 启动类
```

## 快速开始

### 1. 环境要求

- JDK 21+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.8+

### 2. 数据库初始化

```bash
# 执行数据库脚本
mysql -u root -p < docs/database-design.sql
```

### 3. 修改配置

编辑 `application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/second_hand_market
    username: root
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

### 4. 启动项目

```bash
mvn clean install
mvn spring-boot:run
```

访问：http://localhost:8080/api/v1

## API接口

### 商品接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/products` | GET | 获取商品列表 |
| `/products/hot` | GET | 获取热门商品（带缓存） |
| `/products/{id}` | GET | 获取商品详情（防击穿） |

### 订单接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/orders` | POST | 创建订单（防超卖） |

## 性能优化

### 缓存策略

1. **热门商品列表**
   - 缓存时间：5分钟
   - 随机过期：+0-60秒
   - 防止缓存雪崩

2. **商品详情**
   - 缓存时间：30分钟
   - 随机过期：+0-300秒
   - 分布式锁防止缓存击穿

### 防超卖方案

1. **Redis + Lua脚本**
   - 原子性操作
   - 高性能

2. **分布式锁**
   - 防止重复下单
   - Redisson实现

3. **数据库乐观锁**
   - 最后一道防线
   - 确保数据一致性

## 压力测试建议

### 商品详情接口

```bash
# 使用JMeter或ab工具测试
ab -n 10000 -c 100 http://localhost:8080/api/v1/products/1
```

**预期结果**：
- QPS: 5000+
- 缓存命中率: 95%+
- 无缓存击穿

### 订单创建接口

```bash
# 模拟高并发下单
ab -n 1000 -c 100 -p order.json -T application/json \
   http://localhost:8080/api/v1/orders
```

**预期结果**：
- 无超卖现象
- 库存准确
- 订单数 = 实际扣减库存数

## 注意事项

1. **Redis库存同步**
   - 项目启动时需要将数据库库存同步到Redis
   - 可以使用定时任务或启动时初始化

2. **分布式锁超时**
   - 合理设置锁的等待时间和自动释放时间
   - 避免死锁

3. **事务回滚**
   - 确保Redis库存回滚逻辑正确
   - 使用`@Transactional`注解

4. **JWT配置**
   - 生产环境务必修改JWT密钥
   - 设置合理的过期时间

## 后续优化

- [ ] 实现用户认证拦截器
- [ ] 添加接口限流
- [ ] 实现消息队列异步处理订单
- [ ] 添加订单支付功能
- [ ] 实现库存预警机制
- [ ] 添加监控和日志
- [ ] 实现缓存预热

## 作者

资深Java全栈架构师

## 许可证

MIT License
