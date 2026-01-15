# Shop-Demo 电商平台项目

## 项目简介

这是一个基于Spring Boot的电商平台项目，采用Maven多模块架构，实现了用户管理、商品管理、订单管理等核心功能。

## 技术栈

- **后端框架**: Spring Boot 2.7.18
- **持久层**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.x
- **安全**: JWT
- **API文档**: Knife4j (Swagger)
- **工具类**: Hutool, Lombok

## 项目结构

```
shop-demo/
├── shop-common/              # 公共模块
│   └── common-core/          # 核心工具类
│       ├── result/           # 统一响应
│       ├── exception/        # 异常处理
│       ├── utils/            # 工具类
│       ├── config/           # 配置类
│       └── handler/          # 处理器
├── shop-model/               # 实体模型模块
│   ├── entity/               # 数据库实体
│   ├── dto/                  # 数据传输对象
│   └── vo/                   # 视图对象
├── shop-service/             # 业务服务模块
│   ├── service-user/         # 用户服务
│   ├── service-product/      # 商品服务
│   └── service-order/        # 订单服务
├── sql/                      # SQL脚本
│   └── init.sql              # 数据库初始化
├── plan.md                   # 项目需求和技术方案
└── CLAUDE.md                 # Java代码开发规范
```

## 快速开始

### 1. 环境要求

- JDK 11+
- Maven 3.8+
- MySQL 8.0+
- Redis 7.x+

### 2. 数据库初始化

```bash
# 执行SQL脚本
mysql -u root -p < sql/init.sql
```

### 3. 修改配置

修改 `shop-service/service-user/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shop_demo
    username: your_username
    password: your_password
  redis:
    host: localhost
    port: 6379
```

### 4. 编译项目

```bash
# 在项目根目录执行
mvn clean install
```

### 5. 启动服务

```bash
# 启动用户服务
cd shop-service/service-user
mvn spring-boot:run
```

### 6. 访问API文档

启动成功后访问: http://localhost:8081/doc.html

## 核心功能

### 用户模块
- ✅ 用户注册
- ✅ 用户登录（JWT认证）
- ✅ 获取用户信息
- ✅ Redis缓存

### 商品模块
- 商品列表查询
- 商品详情查询
- 商品搜索
- 商品分类管理

### 订单模块
- 订单创建
- 订单查询
- 订单状态管理
- 库存扣减

## API接口

### 用户接口

**注册**
```
POST /api/user/register
Content-Type: application/json

{
  "username": "zhangsan",
  "password": "123456",
  "phone": "13800138000",
  "email": "zhangsan@example.com"
}
```

**登录**
```
POST /api/user/login
Content-Type: application/json

{
  "phone": "13800138000",
  "password": "123456"
}
```

**获取用户信息**
```
GET /api/user/{id}
```

## 开发规范

所有代码必须严格遵守 `CLAUDE.md` 中定义的开发规范，包括：
- 命名规范
- 代码结构规范
- 注释规范
- 异常处理规范
- 日志规范

## 测试数据

数据库初始化后会自动插入测试数据：
- 商品分类：电子产品、服装等
- 测试商品：iPhone 15 Pro、MacBook Pro等
- 管理员账号：admin / admin123

## 项目文档

- [项目需求和技术方案](plan.md)
- [Java代码开发规范](CLAUDE.md)

## 注意事项

1. JWT密钥���生产环境需要修改
2. 数据库密码不要使用默认值
3. Redis需要设置密码
4. 敏感信息使用配置中心管理

## 后续计划

- [ ] 实现商品服务完整功能
- [ ] 实现订单服务完整功能
- [ ] 集成支付功能
- [ ] 添加单元测试
- [ ] Docker容器化部署
- [ ] 微服务改造

## 作者

Shop-Demo Team

## 许可证

MIT License
