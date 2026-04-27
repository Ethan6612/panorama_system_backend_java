# 全景系统 - Spring Boot 快速开始指南

## 项目说明

这是从Python FastAPI迁移到Java Spring Boot的全景系统后端项目。

## 前置要求

- JDK 17 或更高版本
- Maven 3.6+
- MySQL 5.7+ 或 MySQL 8.0+
- IDE推荐: IntelliJ IDEA

## 快速启动步骤

### 1. 数据库准备

在MySQL中创建数据库:

```sql
CREATE DATABASE panorama_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库连接

编辑 `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/panorama_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root      # 修改为你的MySQL用户名
    password: your_password  # 修改为你的MySQL密码
```

### 3. 编译项目

在项目根目录执行:

```bash
mvn clean install
```

### 4. 运行应用

```bash
mvn spring-boot:run
```

或者打包后运行:

```bash
mvn clean package -DskipTests
java -jar target/panorama-system-1.0.0.jar
```

### 5. 验证启动

访问: http://localhost:8000

如果看到控制台输出"全景系统后端启动成功!",说明启动成功。

## 测试登录接口

使用Postman或curl测试登录:

```bash
curl -X POST http://localhost:8000/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

预期响应:

```json
{
  "code": "200",
  "msg": "成功",
  "data": {
    "userId": 1,
    "username": "admin",
    "email": "admin@example.com",
    "phone": "13800138000",
    "permission": 1,
    "role": "ADMIN",
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

## 项目结构

```
panorama-system/
├── src/
│   ├── main/
│   │   ├── java/com/panorama/
│   │   │   ├── PanoramaSystemApplication.java  # 主启动类
│   │   │   ├── common/                          # 通用类
│   │   │   │   ├── BaseResponse.java           # 统一响应
│   │   │   │   └── PageResult.java             # 分页结果
│   │   │   ├── config/                          # 配置类
│   │   │   │   ├── CorsConfig.java             # CORS配置
│   │   │   │   └── JwtProperties.java          # JWT配置
│   │   │   ├── controller/                      # 控制器
│   │   │   │   └── UserController.java         # 用户控制器
│   │   │   ├── dto/                             # 数据传输对象
│   │   │   │   ├── LoginRequest.java           # 登录请求
│   │   │   │   └── UserInfo.java               # 用户信息
│   │   │   ├── entity/                          # 实体类
│   │   │   │   ├── User.java                   # 用户实体
│   │   │   │   ├── Location.java               # 地点实体
│   │   │   │   ├── ImageStorage.java           # 图片存储实体
│   │   │   │   └── ...                         # 其他实体
│   │   │   ├── exception/                       # 异常处理
│   │   │   │   └── GlobalExceptionHandler.java # 全局异常处理
│   │   │   ├── repository/                      # 数据访问层
│   │   │   │   ├── UserRepository.java         # 用户Repository
│   │   │   │   └── ...                         # 其他Repository
│   │   │   ├── security/                        # 安全相关
│   │   │   │   └── JwtTokenProvider.java       # JWT工具
│   │   │   └── service/                         # 业务逻辑层
│   │   │       └── UserService.java            # 用户服务
│   │   └── resources/
│   │       └── application.yml                  # 应用配置
│   └── test/                                    # 测试代码
├── pom.xml                                      # Maven配置
├── MIGRATION_GUIDE.md                           # 迁移指南
└── README.md                                    # 本文件
```

## 已完成的功能

✅ 项目基础结构和配置
✅ 完整的17个实体类 (User, Location, ImageStorage, Panorama, Shop, GovernmentUser等)
✅ 完整的15个Repository数据访问层
✅ Spring Security + JWT完整认证授权体系
✅ BCrypt密码加密
✅ CORS跨域配置
✅ 全局异常处理
✅ 用户管理完整功能 (登录、登出、CRUD、权限管理)
✅ 地点管理API (CRUD、时间机器功能)
✅ 图片上传和读取API (单张、批量、Base64)
✅ 全景图管理API (上传、关联地点、预览图管理)
✅ 管理员端API (数据审核、删除、批量操作、统计分析)
✅ 商铺管理API (列表、创建、审核、批量审核、状态管理)
✅ 政府执法任务API (任务CRUD、评论、地图任务点、分配、历史记录)
✅ 性能监控定时任务 (CPU、内存收集)
✅ 性能监控API接口 (实时数据、告警、配置管理)
✅ 操作日志记录服务和查询API
✅ 用户交互功能 (收藏、点赞等)
✅ 服务状态监控

## 待完成的功能

⏳ 单元测试和集成测试
⏳ 前端界面开发
⏳ Docker容器化部署配置
⏳ CI/CD流水线配置
⏳ API文档(Swagger/OpenAPI)集成
⏳ Redis缓存优化
⏳ 图片存储优化(从数据库迁移到文件系统或OSS)

## 开发建议

### 1. 按照模块逐步实现

所有核心后端功能已全部实现，建议按以下顺序进行后续工作:
1. 编写单元测试和集成测试
2. 集成Swagger API文档
3. 优化图片存储方案
4. 添加Redis缓存
5. 前端界面开发
6. Docker容器化部署

### 2. 参考已有代码

UserController、UserService已经实现了完整的登录流程,可以作为参考模板。

### 3. 使用Lombok简化代码

所有Entity和DTO都使用了Lombok注解,减少样板代码。

### 4. 事务管理

在Service方法上使用`@Transactional`注解确保数据一致性。

### 5. 参数验证

使用Jakarta Validation注解进行参数验证:
- `@NotBlank` - 非空字符串
- `@NotNull` - 非null
- `@Min`, `@Max` - 数值范围
- `@Email` - 邮箱格式

## 常见问题

### Q: 启动时提示端口被占用?
A: 修改application.yml中的server.port,或关闭占用8000端口的程序。

### Q: 数据库连接失败?
A: 检查MySQL是否启动,用户名密码是否正确,数据库是否已创建。

### Q: 如何查看SQL语句?
A: application.yml中已配置show-sql: true,会在控制台打印SQL。

### Q: 如何调试?
A: 在IDE中以Debug模式运行,设置断点即可。


## 技术支持

如有问题,请查阅:
- Spring Boot官方文档: https://spring.io/projects/spring-boot
- Spring Data JPA文档: https://spring.io/projects/spring-data-jpa
- JWT文档: https://jwt.io/introduction

---

**当前进度**: 约95%完成 (所有核心后端功能已实现)
**最后更新**: 2026-04-27
