# 后端由你独立实现

这里**故意不提供 Java/Spring Boot 业务实现**。建议在本文件夹中使用 IntelliJ IDEA 新建 `Spring Boot` Maven 项目。

项目建议名称：`flowdesk-backend`；根包：`com.example.flowdesk`；JDK 17（也可以 21）。

建议初期引入：Spring Web、Validation、MyBatis、MySQL Connector/J、Lombok、Spring Boot Test；后续按需要选择 PageHelper（或 MyBatis-Plus，但应先练一遍原生 MyBatis 映射）、JWT 库、Spring Security Crypto（仅 BCrypt 密码哈希，可以不引入整个 Spring Security）。

**特别注意**：不能照搬旧教程里过期的 JWT 或 Swagger 配置。实际依赖的版本应与选择的 Spring Boot 主版本兼容。

建议分包结构（仅是文件夹，不提供答案）：

```
com.example.flowdesk
├── controller/             # 登录、工单、用户、分类、文件、统计、评论控制器
├── service/                # Service 接口
│   └── impl/               # Service 实现
├── mapper/                 # MyBatis Mapper 接口
├── dto/                    # 请求参数 DTO
├── vo/                     # 返回 VO
├── entity/                 # 数据表实体
├── common/                 # Result、PageResult、错误码等
├── config/                 # MVC 配置、JWT 拦截器注册等
├── interceptor/            # 认证/鉴权（或 Spring Security）
├── exception/              # 自定义异常与统一异常处理
└── util/                   # JWT 工具、用户上下文等
```

建议依次创建 `Result<T>`、统一异常处理、参数校验、AuthController、JwtInterceptor、CategoryController、TicketController、UserController、CommentController、FileController、DashboardController。

接口标准唯一来源：`../docs/API接口文档.md`。请将前端 `VITE_USE_MOCK` 改为 `false` 后联调。
