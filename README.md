# OnMarket - 网络购物平台

基于 Spring Boot 和 Vue 3 构建的现代化网络购物平台。

## 项目简介

OnMarket 是一个功能完善的电商平台，采用前后端分离架构，提供用户注册登录、商品浏览、购物车管理、订单处理等核心功能。

## 技术栈

### 后端技术栈
- **框架**: Spring Boot 3.2.0
- **ORM**: Spring Data JPA
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.0
- **构建工具**: Maven
- **Java 版本**: JDK 17

### 前端技术栈
- **框架**: Vue 3.4.0
- **路由**: Vue Router 4.2.5
- **状态管理**: Pinia 2.1.7
- **HTTP客户端**: Axios 1.6.2
- **UI组件库**: Element Plus 2.4.4
- **构建工具**: Vite 5.0.8

## 项目结构

```
OnMarket/
├── pom.xml                                    # Maven 配置文件
├── src/
│   └── main/
│       ├── java/com/onmarket/
│       │   ├── OnMarketApplication.java      # 主启动类
│       │   ├── config/                        # 配置类
│       │   │   ├── JwtUtil.java             # JWT工具类
│       │   │   ├── SecurityConfig.java      # 安全配置
│       │   │   └── JwtAuthenticationFilter.java  # JWT过滤器
│       │   ├── controller/                    # 控制器层
│       │   │   ├── AuthController.java      # 认证控制器
│       │   │   ├── ProductController.java   # 商品控制器
│       │   │   ├── CategoryController.java  # 分类控制器
│       │   │   ├── CartController.java      # 购物车控制器
│       │   │   └── OrderController.java     # 订单控制器
│       │   ├── entity/                        # 实体类
│       │   │   ├── User.java                # 用户实体
│       │   │   ├── Product.java             # 商品实体
│       │   │   ├── Category.java            # 分类实体
│       │   │   ├── Order.java               # 订单实体
│       │   │   ├── OrderItem.java           # 订单项实体
│       │   │   └── CartItem.java            # 购物车项实体
│       │   ├── repository/                    # 数据访问层
│       │   │   ├── UserRepository.java
│       │   │   ├── ProductRepository.java
│       │   │   ├── CategoryRepository.java
│       │   │   ├── OrderRepository.java
│       │   │   └── CartItemRepository.java
│       │   └── dto/                           # 数据传输对象
│       │       ├── ApiResponse.java
│       │       ├── LoginRequest.java
│       │       ├── RegisterRequest.java
│       │       └── AuthResponse.java
│       └── resources/
│           └── application.yml                # 应用配置文件
└── frontend/                                  # 前端项目
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.js                           # 主入口文件
        ├── App.vue                           # 根组件
        ├── router/                           # 路由配置
        │   └── index.js
        ├── stores/                           # 状态管理
        │   └── user.js
        ├── api/                              # API接口
        │   └── index.js
        └── views/                            # 页面组件
            ├── Home.vue
            ├── Login.vue
            ├── Register.vue
            ├── Products.vue
            ├── ProductDetail.vue
            ├── Cart.vue
            └── Orders.vue
```

## 功能特性

### 用户功能
- 用户注册与登录
- JWT 身份认证
- 个人信息管理

### 商品功能
- 商品列表展示
- 商品分类浏览
- 商品搜索
- 商品详情查看

### 购物车功能
- 添加商品到购物车
- 购物车商品数量调整
- 购物车商品删除
- 购物车清空

### 订单功能
- 创建订单
- 订单列表查看
- 订单详情查看
- 订单取消

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.6+

### 后端启动

1. **创建数据库**
```sql
CREATE DATABASE onmarket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **修改数据库配置**
编辑 `src/main/resources/application.yml`，修改数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/onmarket?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

3. **启动后端服务**
```bash
mvn spring-boot:run
```
后端服务将在 http://localhost:8080 启动

### 前端启动

1. **进入前端目录**
```bash
cd frontend
```

2. **安装依赖**
```bash
npm install
```

3. **启动开发服务器**
```bash
npm run dev
```
前端服务将在 http://localhost:3000 启动

## API 接口文档

### 认证接口

#### 用户注册
- **URL**: `POST /api/auth/register`
- **请求体**:
```json
{
  "username": "string",
  "password": "string",
  "email": "string",
  "phone": "string",
  "nickname": "string"
}
```

#### 用户登录
- **URL**: `POST /api/auth/login`
- **请求体**:
```json
{
  "username": "string",
  "password": "string"
}
```

### 商品接口

#### 获取商品列表
- **URL**: `GET /api/products`
- **参数**: page, size, sortBy, sortDir

#### 获取商品详情
- **URL**: `GET /api/products/{id}`

#### 搜索商品
- **URL**: `GET /api/products/search?keyword=xxx`

#### 按分类获取商品
- **URL**: `GET /api/products/category/{categoryId}`

### 分类接口

#### 获取所有分类
- **URL**: `GET /api/categories`

### 购物车接口

#### 获取购物车
- **URL**: `GET /api/cart`
- **认证**: 需要

#### 添加商品到购物车
- **URL**: `POST /api/cart?productId={id}&quantity={num}`
- **认证**: 需要

#### 更新购物车项
- **URL**: `PUT /api/cart/{id}?quantity={num}`
- **认证**: 需要

#### 删除购物车项
- **URL**: `DELETE /api/cart/{id}`
- **认证**: 需要

#### 清空购物车
- **URL**: `DELETE /api/cart`
- **认证**: 需要

### 订单接口

#### 创建订单
- **URL**: `POST /api/orders?shippingAddress=xxx&phone=xxx`
- **认证**: 需要

#### 获取我的订单
- **URL**: `GET /api/orders`
- **认证**: 需要

#### 获取订单详情
- **URL**: `GET /api/orders/{id}`
- **认证**: 需要

#### 取消订单
- **URL**: `PUT /api/orders/{id}/cancel`
- **认证**: 需要

## 数据库设计

### 用户表 (users)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名（唯一） |
| password | VARCHAR(255) | 密码（加密） |
| email | VARCHAR(100) | 邮箱（唯一） |
| phone | VARCHAR(20) | 手机号 |
| nickname | VARCHAR(100) | 昵称 |
| avatar | VARCHAR(255) | 头像URL |
| role | ENUM | 角色（USER/ADMIN） |
| enabled | BOOLEAN | 是否启用 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 商品表 (products)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(200) | 商品名称 |
| description | TEXT | 商品描述 |
| price | DECIMAL(10,2) | 价格 |
| stock | INT | 库存 |
| image_url | VARCHAR(500) | 图片URL |
| category_id | BIGINT | 分类ID |
| active | BOOLEAN | 是否上架 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 分类表 (categories)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 分类名称（唯一） |
| description | TEXT | 分类描述 |
| image_url | VARCHAR(500) | 图片URL |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 订单表 (orders)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_number | VARCHAR(50) | 订单号（唯一） |
| user_id | BIGINT | 用户ID |
| total_amount | DECIMAL(12,2) | 总金额 |
| shipping_address | VARCHAR(100) | 收货地址 |
| phone | VARCHAR(20) | 联系电话 |
| status | ENUM | 订单状态 |
| created_at | DATETIME | 创建时间 |

### 订单项表 (order_items)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| order_id | BIGINT | 订单ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |
| price | DECIMAL(10,2) | 单价 |
| product_name | VARCHAR(200) | 商品名称快照 |

### 购物车表 (cart_items)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| product_id | BIGINT | 商品ID |
| quantity | INT | 数量 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## 开发说明

### 后端开发
- 使用 Spring Data JPA 进行数据访问
- JWT 用于无状态身份验证
- BCrypt 用于密码加密
- RESTful API 设计风格

### 前端开发
- Vue 3 Composition API
- Pinia 进行状态管理
- Element Plus 提供 UI 组件
- Axios 进行 HTTP 请求
- 响应式设计

## 部署说明

### 后端部署
```bash
# 打包项目
mvn clean package

# 运行 JAR 文件
java -jar target/onmarket-backend-1.0.0.jar
```

### 前端部署
```bash
# 构建生产版本
npm run build

# 将 dist 目录部署到 Web 服务器
```

## 后续优化建议

- 添加商品图片上传功能
- 实现支付接口集成
- 添加订单物流跟踪
- 实现商品评价系统
- 添加管理员后台
- 优化数据库查询性能
- 添加缓存机制（Redis）
- 实现消息通知功能
- 添加用户收藏功能
- 实现优惠券和促销活动

## 许可证

MIT License
