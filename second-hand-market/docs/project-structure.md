# 二手市场系统项目结构

## 后端项目结构 (Spring Boot)

```
second-hand-market-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── market/
│   │   │           ├── SecondHandMarketApplication.java
│   │   │           ├── common/                    # 公共模块
│   │   │           │   ├── constant/              # 常量定义
│   │   │           │   │   ├── RedisKeyConstant.java
│   │   │           │   │   ├── OrderStatusEnum.java
│   │   │           │   │   └── ProductStatusEnum.java
│   │   │           │   ├── exception/             # 异常处理
│   │   │           │   │   ├── GlobalExceptionHandler.java
│   │   │           │   │   ├── BusinessException.java
│   │   │           │   │   └── ErrorCode.java
│   │   │           │   ├── result/                # 统一响应
│   │   │           │   │   ├── Result.java
│   │   │           │   │   └── PageResult.java
│   │   │           │   └── utils/                 # 工具类
│   │   │           │       ├── JwtUtil.java
│   │   │           │       ├── RedisUtil.java
│   │   │           │       ├── PasswordUtil.java
│   │   │           │       └── FileUtil.java
│   │   │           │
│   │   │           ├── config/                    # 配置类
│   │   │           │   ├── RedisConfig.java
│   │   │           │   ├── MyBatisPlusConfig.java
│   │   │           │   ├── WebMvcConfig.java
│   │   │           │   ├── SecurityConfig.java
│   │   │           │   ├── SwaggerConfig.java
│   │   │           │   └── CorsConfig.java
│   │   │           │
│   │   │           ├── interceptor/               # 拦截器
│   │   │           │   ├── JwtInterceptor.java
│   │   │           │   └── RateLimitInterceptor.java
│   │   │           │
│   │   │           ├── module/                    # 业务模块
│   │   │           │   │
│   │   │           │   ├── user/                  # 用户模块
│   │   │           │   │   ├── controller/
│   │   │           │   │   │   ├── AuthController.java
│   │   │           │   │   │   ├── UserController.java
│   │   │           │   │   │   └── AddressController.java
│   │   │           │   │   ├── service/
│   │   │           │   │   │   ├── UserService.java
│   │   │           │   │   │   ├── impl/
│   │   │           │   │   │   │   └── UserServiceImpl.java
│   │   │           │   │   │   ├── AuthService.java
│   │   │           │   │   │   └── AddressService.java
│   │   │           │   │   ├── mapper/
│   │   │           │   │   │   ├── UserMapper.java
│   │   │           │   │   │   └── AddressMapper.java
│   │   │           │   │   ├── entity/
│   │   │           │   │   │   ├── User.java
│   │   │           │   │   │   └── UserAddress.java
│   │   │           │   │   └── dto/
│   │   │           │   │       ├── LoginDTO.java
│   │   │           │   │       ├── RegisterDTO.java
│   │   │           │   │       ├── UserProfileDTO.java
│   │   │           │   │       └── AddressDTO.java
│   │   │           │   │
│   │   │           │   ├── product/               # 商品模块
│   │   │           │   │   ├── controller/
│   │   │           │   │   │   ├── ProductController.java
│   │   │           │   │   │   ├── CategoryController.java
│   │   │           │   │   │   └── CommentController.java
│   │   │           │   │   ├── service/
│   │   │           │   │   │   ├── ProductService.java
│   │   │           │   │   │   ├── impl/
│   │   │           │   │   │   │   └── ProductServiceImpl.java
│   │   │           │   │   │   ├── CategoryService.java
│   │   │           │   │   │   ├── CommentService.java
│   │   │           │   │   │   ├── LikeService.java
│   │   │           │   │   │   └── FavoriteService.java
│   │   │           │   │   ├── mapper/
│   │   │           │   │   │   ├── ProductMapper.java
│   │   │           │   │   │   ├── CategoryMapper.java
│   │   │           │   │   │   ├── ProductImageMapper.java
│   │   │           │   │   │   ├── ProductLikeMapper.java
│   │   │           │   │   │   ├── ProductFavoriteMapper.java
│   │   │           │   │   │   └── ProductCommentMapper.java
│   │   │           │   │   ├── entity/
│   │   │           │   │   │   ├── Product.java
│   │   │           │   │   │   ├── Category.java
│   │   │           │   │   │   ├── ProductImage.java
│   │   │           │   │   │   ├── ProductLike.java
│   │   │           │   │   │   ├── ProductFavorite.java
│   │   │           │   │   │   └── ProductComment.java
│   │   │           │   │   └── dto/
│   │   │           │   │       ├── ProductDTO.java
│   │   │           │   │       ├── ProductQueryDTO.java
│   │   │           │   │       ├── ProductDetailVO.java
│   │   │           │   │       └── CommentDTO.java
│   │   │           │   │
│   │   │           │   ├── order/                 # 订单模块
│   │   │           │   │   ├── controller/
│   │   │           │   │   │   └── OrderController.java
│   │   │           │   │   ├── service/
│   │   │           │   │   │   ├── OrderService.java
│   │   │           │   │   │   └── impl/
│   │   │           │   │   │       └── OrderServiceImpl.java
│   │   │           │   │   ├── mapper/
│   │   │           │   │   │   └── OrderMapper.java
│   │   │           │   │   ├── entity/
│   │   │           │   │   │   └── Order.java
│   │   │           │   │   └── dto/
│   │   │           │   │       ├── CreateOrderDTO.java
│   │   │           │   │       ├── OrderDetailVO.java
│   │   │           │   │       └── OrderQueryDTO.java
│   │   │           │   │
│   │   │           │   ├── message/               # 消息模块
│   │   │           │   │   ├── controller/
│   │   │           │   │   │   └── MessageController.java
│   │   │           │   │   ├── service/
│   │   │           │   │   │   ├── MessageService.java
│   │   │           │   │   │   └── impl/
│   │   │           │   │   │       └── MessageServiceImpl.java
│   │   │           │   │   ├── mapper/
│   │   │           │   │   │   └── MessageMapper.java
│   │   │           │   │   ├── entity/
│   │   │           │   │   │   └── Message.java
│   │   │           │   │   └── dto/
│   │   │           │   │       ├── MessageDTO.java
│   │   │           │   │       └── ConversationVO.java
│   │   │           │   │
│   │   │           │   └── upload/                # 文件上传模块
│   │   │           │       ├── controller/
│   │   │           │       │   └── UploadController.java
│   │   │           │       └── service/
│   │   │           │           ├── UploadService.java
│   │   │           │           └── impl/
│   │   │           │               └── UploadServiceImpl.java
│   │   │           │
│   │   │           └── aspect/                    # AOP切面
│   │   │               ├── LogAspect.java
│   │   │               └── DistributedLockAspect.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml                    # 主配置文件
│   │       ├── application-dev.yml                # 开发环境配置
│   │       ├── application-prod.yml               # 生产环境配置
│   │       ├── mapper/                            # MyBatis XML
│   │       │   ├── UserMapper.xml
│   │       │   ├── ProductMapper.xml
│   │       │   └── OrderMapper.xml
│   │       └── db/
│   │           └── migration/                     # 数据库迁移脚本
│   │               └── V1__init.sql
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── market/
│                   ├── user/
│                   │   └── UserServiceTest.java
│                   ├── product/
│                   │   └── ProductServiceTest.java
│                   └── order/
│                       └── OrderServiceTest.java
│
├── pom.xml                                        # Maven配置
├── .gitignore
└── README.md
```

## 前端项目结构 (Vue 3)

```
second-hand-market-frontend/
├── public/
│   ├── favicon.ico
│   └── index.html
│
├── src/
│   ├── main.js                                    # 入口文件
│   ├── App.vue                                    # 根组件
│   │
│   ├── api/                                       # API接口
│   │   ├── request.js                             # Axios封装
│   │   ├── auth.js                                # 认证接口
│   │   ├── user.js                                # 用户接口
│   │   ├── product.js                             # 商品接口
│   │   ├── order.js                               # 订单接口
│   │   ├── message.js                             # 消息接口
│   │   └── upload.js                              # 上传接口
│   │
│   ├── assets/                                    # 静态资源
│   │   ├── images/
│   │   ├── styles/
│   │   │   ├── index.scss                         # 全局样式
│   │   │   ├── variables.scss                     # 样式变量
│   │   │   └── reset.scss                         # 样式重置
│   │   └── icons/
│   │
│   ├── components/                                # 公共组件
│   │   ├── common/
│   │   │   ├── Header.vue                         # 头部导航
│   │   │   ├── Footer.vue                         # 底部
│   │   │   ├── Sidebar.vue                        # 侧边栏
│   │   │   └── Loading.vue                        # 加载组件
│   │   ├── product/
│   │   │   ├── ProductCard.vue                    # 商品卡片
│   │   │   ├── ProductList.vue                    # 商品列表
│   │   │   └── ProductFilter.vue                  # 商品筛选
│   │   └── upload/
│   │       └── ImageUpload.vue                    # 图片上传
│   │
│   ├── views/                                     # 页面组件
│   │   ├── Home.vue                               # 首页
│   │   ├── auth/
│   │   │   ├── Login.vue                          # 登录
│   │   │   └── Register.vue                       # 注册
│   │   ├── user/
│   │   │   ├── Profile.vue                        # 个人中心
│   │   │   ├── MyProducts.vue                     # 我的发布
│   │   │   ├── MyOrders.vue                       # 我的订单
│   │   │   ├── MyFavorites.vue                    # 我的收藏
│   │   │   └── Settings.vue                       # 设置
│   │   ├── product/
│   │   │   ├── ProductList.vue                    # 商品列表页
│   │   │   ├── ProductDetail.vue                  # 商品详情页
│   │   │   ├── ProductPublish.vue                 # 发布商品
│   │   │   └── ProductEdit.vue                    # 编辑商品
│   │   ├── order/
│   │   │   ├── OrderConfirm.vue                   # 确认订单
│   │   │   ├── OrderDetail.vue                    # 订单详情
│   │   │   └── OrderList.vue                      # 订单列表
│   │   └── message/
│   │       ├── MessageList.vue                    # 消息列表
│   │       └── Chat.vue                           # 聊天页面
│   │
│   ├── router/                                    # 路由配置
│   │   └── index.js
│   │
│   ├── store/                                     # Pinia状态管理
│   │   ├── index.js
│   │   ├── modules/
│   │   │   ├── user.js                            # 用户状态
│   │   │   ├── product.js                         # 商品状态
│   │   │   ├── cart.js                            # 购物车状态
│   │   │   └── message.js                         # 消息状态
│   │
│   ├── utils/                                     # 工具函数
│   │   ├── auth.js                                # 认证工具
│   │   ├── storage.js                             # 本地存储
│   │   ├── validate.js                            # 表单验证
│   │   ├── format.js                              # 格式化工具
│   │   └── constants.js                           # 常量定义
│   │
│   └── composables/                               # 组合式函数
│       ├── useAuth.js                             # 认证逻辑
│       ├── useProduct.js                          # 商品逻辑
│       └── usePagination.js                       # 分页逻辑
│
├── .env.development                               # 开发环境变量
├── .env.production                                # 生产环境变量
├── vite.config.js                                 # Vite配置
├── package.json
├── .gitignore
└── README.md
```

## 核心技术要点

### 后端关键实现

1. **防超卖机制**
   - Redis分布式锁 + 数据库乐观锁
   - 库存扣减使用 `UPDATE ... WHERE stock > 0`

2. **JWT认证**
   - Access Token (短期) + Refresh Token (长期)
   - Token存储在Redis，支持主动失效

3. **缓存策略**
   - 热门商品缓存
   - 用户信息缓存
   - 分类树缓存

4. **性能优化**
   - 数据库索引优化
   - 分页查询
   - 异步处理（消息通知）

### 前端关键实现

1. **路由守卫**
   - 登录状态检查
   - 权限验证

2. **状态管理**
   - Pinia模块化管理
   - 持久化存储

3. **性能优化**
   - 组件懒加载
   - 图片懒加载
   - 防抖节流

4. **用户体验**
   - Loading状态
   - 错误提示
   - 表单验证
