# FlowDesk API 接口文档（后端实现标准 v1.0）

> 这是本项目**前后端对接契约**。Java 后端由学习者独立完成。前端不会假定有任何其他接口；不推荐随意修改字段名或响应包装。

## 1. 全局规范（必须先统一）

- HTTP 服务端口：`8080`。开发时 Vite 监听 `5173`，通过 `vite.config.js` 代理 `/api` 到 `localhost:8080`。
- 路由前缀：`/api/v1`。如 `GET http://localhost:8080/api/v1/tickets`。
- 请求/响应编码 UTF-8；普通请求 `Content-Type: application/json`；上传请求 `multipart/form-data`。
- 用户认证：`Authorization: Bearer <JWT>`。只有 `POST /auth/login` 免登录。
- 全部 JSON 响应按以下结构包装，**包括 POST / DELETE 的成功响应**：

```json
{"code":0,"message":"success","data":{}}
```

无返回值时：`{"code":0,"message":"success","data":null}`。`code=0` 表示成功。其他业务错误使用非 0 错误码并填写 `message`。

| HTTP 状态 | 业务 code | 含义 | 使用场景 |
|---|---:|---|---|
| 200/201 | 0 | 成功 | 所有成功操作；允许统一 200 |
| 400 | 40001 | 参数校验错误 | title、pageSize、枚举值等无效 |
| 401 | 40100 | 未认证 / Token 失效 | 未带 JWT、伪造 JWT、过期 |
| 403 | 40300 | 无权限 | 非管理员管理用户等 |
| 404 | 40400 | 资源不存在或不可访问 | id 不存在 / 无查看权限 |
| 409 | 40900 | 业务冲突 | 重复用户名、仍被引用的分类 |
| 500 | 50000 | 内部异常 | 系统错误；不向前端返回堆栈 |

后端应依据权限检查决定 403 或 404，但不可向无权用户泄露工单详细数据。HTTP 状态码不要固定为 200 来表示所有失败；前端会同时处理 HTTP 错误与 `code!=0` 的业务错误。

### 日期、分页、枚举

- 日期使用**不带时区的本地日期时间**字符串：`2026-11-24T15:30:00`。MySQL `DATETIME`，Java `LocalDateTime`；本项目统一以部署地本地时间处理，不包含时区换算。如跨时区部署需要将来改为 ISO 8601 带偏移格式。
- 列表分页查询 `page` 从 1 开始，`pageSize` 1–100，默认 1、10。
- 列表响应统一使用：

```json
{"code":0,"message":"success","data":{"records":[],"total":0,"page":1,"pageSize":10}}
```

- 状态 `OPEN`=待处理，`IN_PROGRESS`=处理中，`RESOLVED`=已解决，`CLOSED`=已关闭。
- 优先级 `LOW`=低，`MEDIUM`=中，`HIGH`=高，`URGENT`=紧急。
- 角色 `ADMIN`=管理员，`MEMBER`=普通成员。
- 用户 `enabled` 是布尔值 `true / false`，不要混用 `0/1` 与字符串。
- 所有 `id` 在本练习范围内使用可准确表示的正整数（Java `Long`、MySQL BIGINT，种子数据从 1 开始）。

### 可见范围与权限约定

| 功能 | ADMIN | MEMBER |
|---|---|---|
| 登录、读取自己的信息、分类列表、可分配用户选项 | ✓ | ✓ |
| 工单列表/详情/统计 | 全部工单 | 自己创建 **或** 指派给自己的工单 |
| 创建工单、添加评论 | ✓ | ✓（评论限可见工单） |
| 编辑工单基本信息 | ✓ | 仅自己创建的工单 |
| 修改工单状态 | ✓ | 创建人或被指派人 |
| 删除工单 | ✓ | × |
| 删除评论 | 任意评论 | 仅本人评论，且工单可见 |
| 用户增设、分页列表、状态修改 | ✓ | × |
| 分类增删改 | ✓ | × |
| 上传图片 | ✓ | ✓ |

**任何限制都必须由后端再次检查**。前端隐藏操作按钮仅改善体验，不能当作权限系统。

## 2. 核心数据模型

### UserVO（对外输出，绝不返回 password_hash）

```json
{"id":1,"username":"admin","realName":"系统管理员","role":"ADMIN","enabled":true,"createdAt":"2026-11-01T09:00:00"}
```

### CategoryVO

```json
{"id":1,"name":"账号与权限","description":"登录、权限与账号申请"}
```

### TicketVO（列表和详情统一）

```json
{
  "id":109,
  "title":"企业邮箱无法接收验证码",
  "description":"登录时无法收到验证邮件",
  "categoryId":1,
  "categoryName":"账号与权限",
  "creatorId":2,
  "creatorName":"林晓",
  "assigneeId":1,
  "assigneeName":"系统管理员",
  "priority":"URGENT",
  "status":"IN_PROGRESS",
  "dueAt":"2026-11-26T18:00:00",
  "imageUrl":"",
  "createdAt":"2026-11-23T10:30:00",
  "updatedAt":"2026-11-24T09:12:00"
}
```

`assigneeId = null` 时 `assigneeName` 固定返回 `"未指派"`。`dueAt` 可为 `null`；`imageUrl` 无图时统一 `""`。`categoryName`、`creatorName`、`assigneeName` 需要 Mapper 层关联查询或 Service 组装，不能直接将未补全的实体类返回。

### CommentVO

```json
{"id":1,"ticketId":109,"userId":2,"userName":"林晓","content":"已经复现该问题","createdAt":"2026-11-23T11:00:00"}
```

## 3. 接口清单

前端的具体调用点：`src/api/index.js`。下面所有响应示例中的业务对象均放在 `data` 内，并使用第 1 节的统一包装。

### A. 登录与会话

**01 `POST /auth/login`** 无需认证。

请求：`{"username":"admin","password":"用户输入的密码"}`

成功 `data`：

```json
{"token":"eyJ...","user":{"id":1,"username":"admin","realName":"系统管理员","role":"ADMIN","enabled":true,"createdAt":"2026-11-01T09:00:00"}}
```

校验账号密码（BCrypt），禁止停用账号登录；真实模式使用真实 JWT，而不是 Mock 的 `mock-token-1`。

**02 `GET /auth/me`** 已登录。返回 `UserVO`。根据 JWT 中的用户 id 查询当前账号，确保已启用。

### B. 工作台

**03 `GET /dashboard/summary`** 已登录。统计权限范围内工单；`urgent` 只统计 `priority=URGENT AND status!=CLOSED`。

`data` 示例：

```json
{
  "total":9,"open":3,"inProgress":2,"resolved":2,"closed":2,"urgent":2,
  "byCategory":[{"name":"账号与权限","count":3},{"name":"设备与硬件","count":3}],
  "recentTickets":[]
}
```

`recentTickets` 最多 5 条，元素结构等同 `TicketVO`，按工单 id 倒序（本练习 id 与创建时间一致）。分类计数包括 0 条的分类。

### C. 工单

**04 `GET /tickets`** 已登录、按权限范围过滤。

| 查询参数 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| page | int | 否 | 默认 1 |
| pageSize | int | 否 | 默认 10，最大 100 |
| keyword | string | 否 | 匹配 `title` 或 `description`，模糊查询 |
| status | enum | 否 | OPEN / IN_PROGRESS / RESOLVED / CLOSED |
| priority | enum | 否 | LOW / MEDIUM / HIGH / URGENT |
| categoryId | long | 否 | 分类 id |
| assigneeId | long | 否 | 被指派用户 id |

示例：`GET /tickets?page=1&pageSize=10&keyword=邮件&status=OPEN`。
返回 `Page<TicketVO>`，`records` 数组；无结果为 `[]` 而非 `null`。排序 `id DESC`。要求 SQL 分页、动态条件查询，不能先查全表后在 Java 中切片。

**05 `GET /tickets/{id}`** 已登录且可见，返回 `TicketVO`。

**06 `POST /tickets`** 已登录，创建人必须来自 JWT 中的用户 id，不能接收前端伪造的 `creatorId`。初始状态固定 `OPEN`。

**07 `PUT /tickets/{id}`** ADMIN 或创建人，整体更新可编辑字段；原有 `creatorId`、`status`、`createdAt` 不允许被修改。请求体与创建相同。

06 / 07 的请求体：

```json
{
  "title":"会议室投影仪无法使用",
  "description":"会议开始后投影仪黑屏，已尝试更换 HDMI 线。",
  "categoryId":2,
  "assigneeId":1,
  "priority":"HIGH",
  "dueAt":"2026-11-26T18:00:00",
  "imageUrl":""
}
```

校验：`title` 1–100 字、`description` 1–2000 字、分类必须存在；指派人可为 null，否则必须存在且已启用；`priority` 必须是合法枚举；`imageUrl` 为文件上传返回的 URL 或空字符串；`dueAt` 可为 null。两者返回更新后的 `TicketVO`。

**08 `PATCH /tickets/{id}/status`** ADMIN、创建人或被指派人。请求：`{"status":"RESOLVED"}`；返回更新后的 `TicketVO`。本练习允许在 4 种状态间自由调整，后续扩展可以添加状态机流转规则。

**09 `DELETE /tickets/{id}`** ADMIN，成功 `data:null`。同时删除关联评论，由数据库外键级联保证完整性。

### D. 工单评论

**10 `GET /tickets/{id}/comments`** 对当前用户可见的工单，按 `id ASC` 返回 `CommentVO[]`。

**11 `POST /tickets/{id}/comments`** 请求 `{"content":"已经定位到问题，请重新尝试"}`，1–1000 字（去除前后空格后非空）。评论 `userId` 从 JWT 提取，不能相信前端传入；返回 `CommentVO`。同时更新工单的 `updatedAt`；建议在事务中执行。

**12 `DELETE /tickets/{id}/comments/{commentId}`** 管理员或评论作者，且工单可见；成功 `data:null`。必须验证 comment 确实属于该 ticket。

### E. 用户管理

**13 `GET /users`** ADMIN，参数 `page`、`pageSize`、可选 `keyword`（姓名/用户名）、可选 `role`（ADMIN/MEMBER），返回 `Page<UserVO>`，按 `id DESC` 排序。

**14 `GET /users/options`** 已登录，返回**所有启用用户**简化数组，用于选择处理人：

```json
[{"id":1,"realName":"系统管理员"},{"id":2,"realName":"林晓"}]
```

**15 `POST /users`** ADMIN。请求：

```json
{"username":"new_user","password":"StrongPass@123","realName":"新同事","role":"MEMBER"}
```

用户名 3–30 位 `[a-zA-Z0-9_]` 且不重复；密码 6–72 字节/字符（统一校验）；姓名 1–50 字；角色 ADMIN 或 MEMBER。持久化时使用 BCrypt 哈希。默认 `enabled=true`；返回 `UserVO`。

**16 `PATCH /users/{id}/status`** ADMIN。请求：`{"enabled":false}`，成功 `data:null`。不能停用**当前正在操作的管理员自己**；已禁用账号的已有 JWT 也需在后端拦截失效。

### F. 分类管理

**17 `GET /categories`** 已登录。返回 `CategoryVO[]`，按 id 升序。

**18 `POST /categories`** ADMIN。请求 `{"name":"账号与权限","description":"登录/权限问题"}`；返回 `CategoryVO`。

**19 `PUT /categories/{id}`** ADMIN。与新增请求体相同；返回 `CategoryVO`。

**20 `DELETE /categories/{id}`** ADMIN。成功 `data:null`。如果已有工单引用此分类，返回 `40900`，不允许级联删除现有工单。

分类约束：`name` 1–40 字、全局唯一；`description` 0–200 字。

### G. 上传图片

**21 `POST /files/upload`** 已登录，`multipart/form-data` 的表单字段名必须为 `file`。接受 MIME `image/jpeg`、`image/png`、`image/webp`，最大 2MB，检查文件类型和大小；文件名应随机生成，不可信任原始路径，防止路径穿越。存储在非执行目录或对象存储，限制访问权限。

成功 `data`：

```json
{"url":"http://localhost:8080/uploads/0db7f2aa.webp","originalName":"screen.webp"}
```

`url` 必须是浏览器可访问的完整 URL（或使用反向代理可访问的 `/uploads/...` 路径）；`GET` 静态资源应该能正确展示。切勿返回本地磁盘路径。上传后前端将 `url` 放入工单 `imageUrl` 字段。

## 4. 优先实现顺序

1. 建表、初始化分类和管理员；`GET /categories`、`POST /auth/login`。
2. JWT 认证与统一异常；`GET /auth/me`、`GET /users/options`。
3. `GET /tickets`（动态 SQL + 分页 + 权限过滤）、`GET /tickets/{id}`。
4. 工单创建、编辑、状态变更、删除，连接前端工单中心。
5. 分类/用户后台管理。
6. 评论 + 事务、上传图片。
7. 工作台统计 + 接口文档 + 完整测试。

## 5. 自测用例与验收

| 编号 | 请求/操作 | 应有结果 |
|---|---|---|
| A01 | 错误密码登录 | HTTP 401 或 400，非 0 code |
| A02 | 不带 JWT 访问 `/tickets` | HTTP 401 |
| A03 | 普通成员访问 `/users` | HTTP 403 |
| A04 | 成员尝试编辑别人的工单 | HTTP 403/404 |
| A05 | 管理员创建新工单 | 201/200，状态自动 OPEN |
| A06 | 同时按 keyword + status 分页查询 | 数量和过滤正确，无越权数据 |
| A07 | page 超过最大页 | `records:[]`、total 正确 |
| A08 | 创建工单传入伪造 creatorId | 后端忽略，使用 JWT 用户 id |
| A09 | 禁用成员后用其原 JWT 调接口 | HTTP 401 |
| A10 | 分类已被工单引用时删除 | HTTP 409 / code=40900 |
| A11 | 上传非图片、超过 2MB 的文件 | HTTP 400，拒绝存储 |
| A12 | 删除工单后查看评论 | 工单/评论均不可查，数据库无孤儿数据 |
| A13 | 评论其他工单时伪造 commentId | 后端拦截，不误删 |
| A14 | 使用普通成员登录界面 | 仅可看到本人可见工单，无用户/分类管理入口 |
| A15 | 修改状态、刷新页面 | 状态持久化到数据库 |

**注意：** `VITE_USE_MOCK=true` 仅为前端演示，不提供真实 JWT、真实数据库或真正安全的权限校验。必须切换到 `false`，才能完成后端验收。
