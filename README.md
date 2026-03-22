# RainforestEcommerce - 雨林电商平台

一个基于Spring Boot和Vue 3的现代化电商平台，集成了AI购物助手功能，为用户提供智能、便捷的购物体验。

## 项目特色

- **完整的电商功能**：商品管理、购物车、订单系统、用户管理、商家管理等
- **AI购物助手**：基于LangChain4j和通义千问大模型，提供智能购物建议和客服支持
- **现代化技术栈**：前后端分离架构，使用最新的技术框架
- **安全可靠**：JWT认证、Spring Security保护、BCrypt密码加密
- **高性能**：Redis缓存、MySQL数据库、MyBatis ORM框架

## 技术栈

### 后端技术
- **框架**：Spring Boot 3.2.2
- **ORM**：MyBatis 3.0.3
- **数据库**：MySQL 8.0+
- **缓存**：Redis
- **安全**：Spring Security、JWT
- **AI集成**：LangChain4j 1.1.0-beta7、通义千问大模型
- **构建工具**：Maven

### 前端技术
- **框架**：Vue 3.5.13
- **路由**：Vue Router 4.6.4
- **构建工具**：Vite 6.0.5

## 项目结构

```
RainforestEcommerce-master/
├── backend/                 # 后端项目
│   ├── src/main/java/com/yulin/ecommerce/ # 后端代码
│   │   ├── address/         # 地址管理模块
│   │   ├── aicodehelper/    # AI助手模块
│   │   ├── cart/            # 购物车模块
│   │   ├── comment/         # 评论模块
│   │   ├── config/          # 配置类
│   │   ├── order/           # 订单模块
│   │   ├── product/         # 商品模块
│   │   ├── user/            # 用户模块
│   │   └── YulinEcommerceApplication.java # 应用入口
│   ├── src/main/resources/  # 资源文件
│   │   ├── mapper/          # MyBatis映射文件
│   │   ├── application.yml  # 应用配置
│   │   └── system-prompt.txt # AI系统提示
│   └── pom.xml              # Maven配置
├── frontend/                # 前端项目
│   ├── src/                 # 前端代码
│   │   ├── components/      # Vue组件
│   │   │   ├── ai/          # AI助手组件
│   │   │   ├── cart/        # 购物车组件
│   │   │   ├── order/       # 订单组件
│   │   │   ├── product/     # 商品组件
│   │   │   ├── seller/      # 商家组件
│   │   │   └── user/        # 用户组件
│   │   ├── router/          # 路由配置
│   │   ├── utils/           # 工具类
│   │   ├── App.vue          # 应用根组件
│   │   └── main.js          # 应用入口
│   ├── package.json         # npm配置
│   └── vite.config.js       # Vite配置
└── README.md                # 项目说明
```

## 核心功能模块

### 1. 用户管理
- 用户注册和登录
- 个人信息管理
- 地址管理
- 收藏夹管理
- 浏览历史

### 2. 商品管理
- 商品列表和详情
- 商品分类
- 商品搜索
- 商品评价

### 3. 购物车
- 添加/删除商品
- 修改商品数量
- 购物车结算

### 4. 订单系统
- 创建订单
- 订单列表
- 订单详情
- 订单支付
- 订单状态管理

### 5. 商家管理
- 商家注册和登录
- 商品管理
- 订单管理
- 销售统计

### 6. AI购物助手
- 智能商品推荐
- 购物咨询
- 优惠信息查询
- 商品使用指南

## 环境要求

### 后端环境
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+

### 前端环境
- Node.js 16+
- npm 7+

## 快速开始

### 1. 环境准备

#### 数据库配置
1. 创建MySQL数据库：`yulin_ecommerce`
2. 执行数据库初始化脚本（如有）

#### 配置文件修改
1. 修改后端配置文件：`backend/src/main/resources/application.yml`
   - 数据库连接信息
   - Redis连接信息
   - AI模型API密钥

### 2. 启动后端服务

```bash
# 进入后端目录
cd backend

# 安装依赖
mvn clean install

# 启动服务
mvn spring-boot:run
```

后端服务将在 `http://localhost:8081` 运行。

### 3. 启动前端服务

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 运行。

## API文档

### 主要API接口

#### 用户相关
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/profile` - 获取用户信息

#### 商品相关
- `GET /api/product/list` - 获取商品列表
- `GET /api/product/{id}` - 获取商品详情
- `GET /api/category/list` - 获取分类列表

#### 购物车相关
- `GET /api/cart` - 获取购物车
- `POST /api/cart/add` - 添加商品到购物车
- `POST /api/cart/remove` - 从购物车移除商品

#### 订单相关
- `POST /api/order/create` - 创建订单
- `GET /api/order/list` - 获取订单列表
- `GET /api/order/{id}` - 获取订单详情
- `POST /api/order/{id}/pay` - 支付订单

#### AI助手相关
- `GET /api/ai/chat` - AI聊天接口
- `GET /api/ai/test` - AI服务测试接口

## AI助手功能

本项目集成了基于LangChain4j的AI购物助手，使用通义千问大模型提供智能服务。

### 功能特点
- 流式响应，提供实时聊天体验
- 基于上下文的对话管理
- 商品推荐和购物建议
- 优惠信息查询
- 商品使用指南

### 配置说明
AI助手的配置在 `application.yml` 文件中：

```yaml
langchain4j:
  community:
    dashscope:
      chat-model:
        model-name: qwen-max
        api-key: your-api-key
      streaming-chat-model:
        model-name: qwen-turbo
        api-key: your-api-key
      embedding-model:
        model-name: text-embedding-v4
        api-key: your-api-key
```

## 安全配置

### JWT认证
- 使用JWT进行无状态认证
- 令牌有效期可配置
- 包含用户信息和权限

### 权限控制
- 基于Spring Security的权限管理
- 用户只能访问自己的订单和信息
- 商家只能管理自己的商品和订单

## 部署说明

### 生产环境部署

#### 后端部署
1. 构建生产包：
   ```bash
   mvn clean package -DskipTests
   ```

2. 运行jar包：
   ```bash
   java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
   ```

#### 前端部署
1. 构建生产包：
   ```bash
   npm run build
   ```

2. 将 `dist` 目录部署到Web服务器（如Nginx、Apache）

## 数据库表结构与关系

### 主要数据表

#### 1. 用户表 (`user`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `username` | `VARCHAR(50)` | 用户名 |
| `password` | `VARCHAR(100)` | 密码（BCrypt加密） |
| `email` | `VARCHAR(100)` | 邮箱 |
| `phone` | `VARCHAR(20)` | 手机号 |
| `address` | `VARCHAR(255)` | 地址 |
| `avatar` | `VARCHAR(255)` | 头像路径 |
| `gender` | `INT` | 性别 |
| `birthday` | `DATETIME` | 生日 |
| `create_time` | `DATETIME` | 创建时间 |
| `update_time` | `DATETIME` | 更新时间 |
| `role` | `VARCHAR(20)` | 角色（user/seller） |

#### 2. 商品表 (`product`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `name` | `VARCHAR(100)` | 商品名称 |
| `description` | `TEXT` | 商品描述 |
| `image` | `VARCHAR(255)` | 商品图片路径 |
| `price` | `DECIMAL(10,2)` | 商品价格 |
| `stock` | `INT` | 库存数量 |
| `sales` | `INT` | 销售数量 |
| `enabled` | `BOOLEAN` | 是否启用 |
| `category_id` | `BIGINT` | 分类ID（外键） |
| `create_time` | `DATETIME` | 创建时间 |
| `update_time` | `DATETIME` | 更新时间 |

#### 3. 分类表 (`category`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `name` | `VARCHAR(50)` | 分类名称 |
| `parent_id` | `BIGINT` | 父分类ID |
| `level` | `INT` | 分类级别 |
| `sort` | `INT` | 排序 |

#### 4. 订单表 (`order`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `user_id` | `BIGINT` | 用户ID（外键） |
| `order_type` | `VARCHAR(20)` | 订单类型 |
| `create_time` | `DATETIME` | 创建时间 |
| `status` | `VARCHAR(20)` | 订单状态 |
| `total_price` | `DECIMAL(10,2)` | 总价格 |

#### 5. 订单项表 (`order_item`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `order_id` | `BIGINT` | 订单ID（外键） |
| `product_id` | `BIGINT` | 商品ID（外键） |
| `quantity` | `INT` | 商品数量 |
| `price` | `DECIMAL(10,2)` | 商品单价 |

#### 6. 地址表 (`address`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `user_id` | `BIGINT` | 用户ID（外键） |
| `receiver` | `VARCHAR(50)` | 收货人 |
| `phone` | `VARCHAR(20)` | 联系电话 |
| `province` | `VARCHAR(50)` | 省份 |
| `city` | `VARCHAR(50)` | 城市 |
| `district` | `VARCHAR(50)` | 区县 |
| `detail_address` | `VARCHAR(255)` | 详细地址 |
| `is_default` | `BOOLEAN` | 是否默认 |

#### 7. 评论表 (`comment`)
| 字段名 | 数据类型 | 描述 |
| :--- | :--- | :--- |
| `id` | `BIGINT` | 主键 |
| `user_id` | `BIGINT` | 用户ID（外键） |
| `product_id` | `BIGINT` | 商品ID（外键） |
| `content` | `TEXT` | 评论内容 |
| `rating` | `INT` | 评分 |
| `create_time` | `DATETIME` | 创建时间 |

### 表关系图

```
+----------------+     +----------------+     +----------------+
|     user       |     |     order      |     |  order_item    |
+----------------+     +----------------+     +----------------+
| id (PK)        |1  N | id (PK)        |1  N | id (PK)        |
| username       |-----| user_id (FK)   |-----| order_id (FK)  |
| password       |     | order_type     |     | product_id (FK)|
| email          |     | create_time    |     | quantity       |
| phone          |     | status         |     | price          |
| address        |     | total_price    |     +----------------+
| avatar         |     +----------------+             |
| gender         |                                   |
| birthday       |                                   |
| create_time    |     +----------------+             |
| update_time    |     |    product     |<------------+
| role           |     +----------------+     +----------------+
+----------------+     | id (PK)        |     |   category     |
                       | name           |     +----------------+
                       | description    |     | id (PK)        |
                       | image          |     | name           |
                       | price          |     | parent_id      |
                       | stock          |     | level          |
                       | sales          |     | sort           |
                       | enabled        |     +----------------+
                       | category_id (FK)|----| id (PK)        |
                       | create_time    |     +----------------+
                       | update_time    |
                       +----------------+
                               |
                               |
                       +----------------+
                       |    comment     |
                       +----------------+
                       | id (PK)        |
                       | user_id (FK)   |
                       | product_id (FK)|----|
                       | content        |
                       | rating         |
                       | create_time    |
                       +----------------+

+----------------+     +----------------+
|    address     |     |     user       |
+----------------+     +----------------+
| id (PK)        |     | id (PK)        |
| user_id (FK)   |-----| id (PK)        |
| receiver       |     +----------------+
| phone          |
| province       |
| city           |
| district       |
| detail_address |
| is_default     |
+----------------+
```

### 关系说明

1. **用户与订单**：一个用户可以创建多个订单（一对多关系）
2. **订单与订单项**：一个订单包含多个订单项（一对多关系）
3. **订单项与商品**：一个订单项对应一个商品（一对一关系）
4. **商品与分类**：一个商品属于一个分类，一个分类可以包含多个商品（多对一关系）
5. **用户与地址**：一个用户可以有多个地址（一对多关系）
6. **用户与评论**：一个用户可以发表多个评论（一对多关系）
7. **商品与评论**：一个商品可以有多个评论（一对多关系）

## 开发指南

### 代码规范
- 后端：遵循Java编码规范，使用Lombok简化代码
- 前端：遵循Vue 3编码规范，使用Composition API

### 开发流程
1. 克隆项目：`git clone <repository-url>`
2. 创建分支：`git checkout -b feature/your-feature`
3. 开发功能
4. 提交代码：`git commit -m "Feature: your feature description"`
5. 推送到远程：`git push origin feature/your-feature`
6. 创建Pull Request

## 常见问题

### 1. 后端启动失败
- 检查数据库连接是否正确
- 检查Redis服务是否运行
- 检查端口是否被占用

### 2. 前端请求404
- 检查API地址是否正确
- 检查后端服务是否运行
- 检查CORS配置是否正确

### 3. AI助手无响应
- 检查API密钥是否正确
- 检查网络连接是否正常
- 检查模型配置是否正确

## 许可证

本项目采用MIT许可证。

## 联系方式

- 项目维护者：Yulin
- 邮箱：1037111283@qq.com
- 项目地址：https://github.com/Matt20041208/AI-.git

---

**AI雨林电商平台** - 智能购物，品质生活！