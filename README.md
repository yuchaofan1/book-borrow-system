# 图书借阅管理系统

Spring Boot + Vue 3 前后端分离的图书借阅系统，覆盖注册登录、图书浏览与检索、借书还书、个人中心，以及管理员侧的图书、用户、借阅管理。

后端按 controller / service / mapper 三层组织，接口统一返回 `{code, message, data}`，异常由全局处理器兜底；登录签发 JWT，接口统一校验 token 与角色，管理接口只允许管理员访问；密码按当前教学版本明文存储、登录返回完整用户对象；注册与登录有必填与长度校验，注册角色固定为普通用户；借还书环节有库存校验与条件扣减、重复借阅拦截、30 天借期与事务保证。前端基于 Vue 3 + Element Plus，包含登录、注册、图书列表、图书详情、我的借阅、个人中心、用户管理、借阅管理 8 个页面，带路由登录守卫与管理员路由守卫。

## 技术栈

**后端**

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 11 | 运行环境 |
| Spring Boot | 2.7.15 | Web 框架 |
| MyBatis Spring Boot Starter | 2.3.0 | 数据访问 |
| MySQL | 8.2 | 数据库（本机实例监听 3307） |
| MySQL Connector/J | 8.0.33 | JDBC 驱动（`com.mysql:mysql-connector-j`） |
| JWT（HS256） | 自实现 | 登录令牌，无额外三方依赖 |
| Lombok | 继承父 POM | 简化实体类 |

**前端**

| 技术 | 版本 | 用途 |
|---|---|---|
| Vue | 3.5 | 组件框架 |
| Vue Router | 5.5 | 前端路由 |
| Element Plus | 2.14 | UI 组件库 |
| Axios | 1.21 | HTTP 请求 |
| Vite | 8.3 | 构建工具 |

## 功能清单

已完成：

- 用户注册（用户名唯一校验）、登录、按 id 查询、修改资料与密码
- JWT 登录态：登录返回 token，后续请求带 `Authorization: Bearer <token>`；普通接口未登录返回 401，管理接口非管理员返回 403
- 注册与登录校验（用户名 3–20 位、密码 6–20 位、姓名必填），注册角色固定为普通用户
- 管理员用户管理：分页列表、按用户名或姓名搜索、启用/禁用账号、重置密码、普通用户与管理员角色互转
- 图书管理：新增、修改、删除、按 id 查询、分类维护、上架/下架切换
- 图书浏览：分页列表、按书名或作者搜索、图书详情与库存展示（公开接口，无需登录）
- 借书：校验图书是否存在、是否上架、库存是否充足、是否已重复借阅，条件更新扣减库存，写入借阅记录，默认 30 天借期；借阅人取自 token，不能伪造 userId
- 还书：校验记录归属、是否存在、是否已归还，更新归还时间并回补库存
- 管理员借阅管理：全量借阅记录分页，按用户、图书、状态（在借/逾期/已还）筛选，代用户还书，逾期标识
- 借还书全流程加 `@Transactional`，写库失败抛异常触发回滚
- 所有接口统一返回 `{code, message, data}`，全局异常处理区分参数/业务/系统异常
- 前端登录守卫、管理员路由守卫、图书列表借书入口、「我的借阅」查看与归还

尚未实现：

- 密码加密（当前按教学版本使用明文，真实环境应改为 BCrypt）
- 刷新 token、退出登录黑名单（当前 token 到期或改密钥后失效）

## 目录结构

```
SpringBoot+Vue/
├── src/main/java/com/book/
│   ├── controller/          # REST 接口层
│   ├── service/             # 业务接口（impl 为实现）
│   ├── mapper/              # MyBatis Mapper 接口
│   ├── entity/              # 实体类
│   ├── common/              # 统一返回体、分页结果、全局异常、JWT 与登录拦截
│   └── config/              # 跨域与拦截器注册
├── src/main/resources/
│   ├── mapper/              # MyBatis XML
│   └── application.yml      # 数据源、JWT 与 MyBatis 配置
├── sql/book_borrow.sql      # 建库建表与演示数据
├── deploy/                  # 部署包（jar、前端 dist、Nginx、systemd）
├── book-borrow-front/       # Vue 3 前端
│   ├── src/views/           # Login / Register / BookList / BookDetail
│   │                        # BorrowList / Profile / UserAdmin / BorrowAdmin
│   ├── src/router/          # 路由表与守卫
│   └── src/utils/request.js # Axios 实例，统一 /api 与 token
└── pom.xml
```

## 接口说明

所有接口返回统一结构，`data` 为业务数据，`code` 非 200 时 `message` 为失败原因：

```json
{ "code": 200, "message": "success", "data": { } }
```

除登录、注册和图书浏览外，接口都需要请求头：

```
Authorization: Bearer <登录返回的 token>
```

### 用户

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/user/register` | 注册，用户名重复返回「用户名已存在」，角色固定为 user |
| POST | `/user/login` | 登录，成功返回 `{ token, user }`，禁用账号返回 400 |
| GET | `/user/{id}` | 按 id 查询用户，仅本人或管理员 |
| PUT | `/user` | 修改本人资料与密码，用户名与角色沿用库中值 |
| GET | `/user/admin/list` | 管理员：用户分页列表，`keyword` 匹配用户名或姓名 |
| PUT | `/user/admin/{id}/enabled` | 管理员：启用/禁用，`enabled=1/0` |
| PUT | `/user/admin/{id}/password` | 管理员：重置密码，不传 `password` 默认 123456 |
| PUT | `/user/admin/{id}/role` | 管理员：调整角色，`role=user/admin` |

### 图书

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/book/add` | 管理员：新增图书，含分类与上架状态 |
| GET | `/book/list` | 公开：查询全部图书 |
| GET | `/book/page` | 公开：分页查询，`keyword` 匹配书名或作者 |
| GET | `/book/{id}` | 公开：按 id 查询图书详情 |
| PUT | `/book/update` | 管理员：修改图书 |
| PUT | `/book/{id}/status` | 管理员：上架/下架，`status=1/0` |
| DELETE | `/book/{id}` | 管理员：删除图书，已被借阅过的书受外键约束会失败 |

### 借阅

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/borrow/add` | 借书，请求体传 `bookId` 即可，`userId` 由 token 决定，借期 30 天 |
| PUT | `/borrow/return/{id}` | 还书，仅本人或管理员，`id` 为借阅记录 id |
| GET | `/borrow/user/{userId}` | 查询本人借阅记录，管理员可查任意用户 |
| GET | `/borrow/admin/list` | 管理员：全量记录分页，支持 `userId/bookId/status` 筛选 |

借书请求示例：

```json
{
  "bookId": 2
}
```

## 快速开始

**1. 准备数据库**

使用 MySQL 8.x，执行 `sql/book_borrow.sql` 建库建表并写入演示数据。本机示例用的是 3307 端口的实例（`root/123456`），如用默认 3306 需改 `application.yml` 或设置环境变量 `DB_PORT=3306`。

**2. 启动后端**

确认 `src/main/resources/application.yml` 中的端口、账号密码与本地实例一致，然后运行 `BookBorrowApplication`，默认端口 8080。数据库、JWT 密钥等均可用环境变量覆盖：

```
DB_HOST / DB_PORT / DB_NAME / DB_USER / DB_PASSWORD
JWT_SECRET / JWT_EXPIRE_HOURS / SERVER_PORT
```

**3. 启动前端**

```bash
cd book-borrow-front
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。前端统一请求 `/api`，Vite 已配置代理到 `localhost:8080`；如果后端在别的端口，用 `VITE_PROXY_TARGET` 指定。修改 `vite.config.js` 后需要重启 `npm run dev`。

## 部署

`deploy/book-borrow-deploy.zip` 是可直接上传服务器的整包，包含后端 jar、前端 dist、建库脚本、Nginx 与 systemd 配置；具体步骤见 `deploy/README.md`。

## 已知限制

- 密码为明文存储，登录接口返回完整 User 对象（含 password），仅适合教学演示，不要用于真实环境
- token 存在 localStorage，存在 XSS 风险；生产环境建议改用 HttpOnly Cookie 或配合 CSP
- 「未归还记录去重」在 service 层校验而非数据库唯一索引，高并发下仍有极小的穿透窗口
- 管理页面当前完成接口实测与前端构建验证，尚未在浏览器逐页点击回归

## 后续计划

- 密码改为 BCrypt 存储，登录返回不再带 password
- 增加 refresh token 与退出登录失效机制
- 用数据库唯一索引或锁表替代 service 层去重
- 清理前端模板残留文件与后端冗余注释
