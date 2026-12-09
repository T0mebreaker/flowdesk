# FlowDesk · JavaWeb 阶段独立后端实战

这是一个**可以直接运行的 Vue 3 前端**。你的任务是独立实现 Spring Boot + MyBatis + MySQL 后端，严格符合 `docs/API接口文档.md`。已包含完整本地演示 Mock，但 **没有任何后端 Java 实现**。

## 项目包含

- `src/` —— Vue 3 + Vite + Element Plus + Axios 前端源码：登录、工作台、工单增删改查、评论、分类管理、用户管理、图片上传。
- `src/api/index.js` —— 唯一的前端 API 调用层；切换 Mock / 真实后端**无需改业务页面**。
- `src/api/mock.js` —— 用 `localStorage` 保存本地演示数据；会模拟登录、角色视图、筛选、分页和增删改查。这不是 Java 后端答案。
- `docs/API接口文档.md` —— 全部 21 条 API，字段、响应、权限、错误码、例子、测试用例。
- `docs/openapi.yaml` —— OpenAPI 3.0.3，适用于 Apifox 导入。
- `docs/schema.sql` —— MySQL 8 建表与分类种子数据；不包含明文密码。
- `docs/边学边做任务清单.md` —— 七关学习与验收路线。
- `backend/README.md` —— 空后端目录与推荐工程分层；代码需要由你完成。

## 环境要求

Node.js 20.19+ 或 22+（Vite 6 在 Node 18+ 也可以，建议使用维护中的 Node 20/22）；JDK 17/21；MySQL 8.x；IDEA；Apifox。

## 1. 立即运行前端（无需后端）

```bash
cd flowdesk-javaweb
npm install
npm run dev
```

打开：`http://localhost:5173`

项目自带 `.env`：`VITE_USE_MOCK=true`，默认采用 Mock 演示。

| 角色 | 用户名 | 密码 | 可见功能 |
|---|---|---|---|
| 管理员 | `admin` | `123456` | 全部页面、用户/分类管理 |
| 普通成员 | `member` | `123456` | 工作台、本人创建/被指派工单 |

**以上账号和密码仅存在浏览器本地演示数据中，不是生产或真实后端账号！**

Mock 数据保存在浏览器的 `localStorage`。要复原初始演示数据，浏览器开发者工具的 Application → Local Storage 中删除 `flowdesk_mock_db_v1`，刷新页面即可。Mock 图片使用 data URL 存入 localStorage，不适合大规模/多次上传。

## 2. 将前端连接你自己写的 Spring Boot

1. 创建 Java 后端，启动 Spring Boot `http://localhost:8080`；访问 `/api/v1/...`。
2. 按 `docs/schema.sql` 在 MySQL 8 中建表，完成自己的管理员账号初始化（使用 BCrypt 哈希）。
3. **先确保真实登录、分类列表、工单列表都已实现。**
4. 关闭前端开发服务器，将 `.env` 更改为：

```dotenv
VITE_USE_MOCK=false
VITE_API_BASE_URL=/api/v1
```

5. 重新执行 `npm run dev`，使用你创建的真实管理员账号登录。
6. Vite 已代理 `/api` 到 `http://localhost:8080`，开发阶段无需另写 CORS 配置。

> 注意：`npm run build` 后的静态部署不包含 Vite 开发代理。生产部署时需要配置 Nginx 将 `/api` 反向代理到 Spring Boot，且上传图片 URL 在浏览器中可访问。部署配置不在本练习的交付范围内。

## 推荐实现顺序

| 阶段 | 重点技术 | 关键交付 |
|---|---|---|
| 1 | Spring Boot、三层架构、MyBatis | 分类接口、统一响应 |
| 2 | BCrypt、JWT、Interceptor、异常处理 | 真实登录 |
| 3 | 动态 SQL、JOIN、分页、权限筛选 | 工单列表和详情 |
| 4 | CRUD、DTO/VO、Validation | 工单完整闭环 |
| 5 | 角色/业务权限、SQL 约束 | 用户与分类管理 |
| 6 | @Transactional、Multipart、GROUP BY | 评论、上传、统计 |
| 7 | Apifox、JUnit、日志 | 端到端验收 |

## 重要工程边界

- 前端权限导航只是交互；**实际权限永远由后端校验**。
- 后端不得把数据库密码哈希返回给前端。
- JWT 密钥不得写进 Git，口令用 BCrypt，上传限制格式与大小。
- 后端查询必须实现服务端分页；不要假装分页、一次查所有工单。
- 你可以先在 Mock 下熟悉交互，再逐个替换真实 API。Mock 演示通过不代表后端正确。
- 要把项目作为个人作品展示时，应准确说明哪些部分由你独立编写：本项目的前端由助手提供，后端由你自己完成。
