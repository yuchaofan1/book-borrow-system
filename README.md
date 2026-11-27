# 图书借阅管理系统

Spring Boot + Vue 3 前后端分离的图书借阅系统，覆盖用户注册登录、图书增删改查、借书还书与个人借阅记录查询。

后端按 controller / service / mapper 三层组织，借还书环节有库存校验与条件扣减、事务保证；前端基于 Vue 3 + Element Plus，包含登录、注册、图书列表三个页面。

## 技术栈

**后端**

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 11 | 运行环境 |
| Spring Boot | 2.7.15 | Web 框架 |
| MyBatis Spring Boot Starter | 2.3.0 | 数据访问 |
| MySQL | 5.0 | 数据库 |
| MySQL Connector/J | 5.1.49 | JDBC 驱动 |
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

- 用户注册（用户名唯一校验）、用户登录、按 id 查询、修改用户信息
- 图书新增、修改、删除、按 id 查询、查询全部
- 借书：校验图书是否存在、库存是否充足，条件更新扣减库存，写入借阅记录
- 还书：校验记录是否存在、是否已归还，更新归还时间并回补库存
- 借还书全流程加 `@Transactional`，写库失败抛异常触发回滚
- 查询某用户的借阅记录

尚未实现（见「后续计划」）：

- 同一用户对同一本书重复借阅的拦截
- 统一返回体与全局异常处理
- 密码加密存储、Token 鉴权、接口脱敏

## 目录结构

```
SpringBoot+Vue/
├── src/main/java/com/book/
│   ├── controller/          # REST 接口层
│   ├── service/             # 业务接口（impl 为实现）
│   ├── mapper/              # MyBatis Mapper 接口
│   ├── entity/              # 实体类
│   └── config/              # 跨域配置
├── src/main/resources/
│   ├── mapper/              # MyBatis XML
│   └── application.yml      # 数据源与 MyBatis 配置
├── sql/book_borrow.sql      # 建库建表脚本
├── book-borrow-front/       # Vue 3 前端
│   ├── src/views/           # Login / Register / BookList
│   ├── src/router/          # 路由表
│   └── src/utils/request.js # Axios 实例
└── pom.xml
```

## 接口说明

基础地址：`http://localhost:8080`

### 用户

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/user/register` | 注册，用户名重复返回「用户名已存在」 |
| POST | `/user/login` | 登录，成功返回用户对象，失败返回提示字符串 |
| GET | `/user/{id}` | 按 id 查询用户 |
| PUT | `/user` | 修改用户信息 |

### 图书

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/book/add` | 新增图书 |
| GET | `/book/list` | 查询全部图书 |
| GET | `/book/{id}` | 按 id 查询图书 |
| PUT | `/book/update` | 修改图书 |
| DELETE | `/book/{id}` | 删除图书，已被借阅过的书受外键约束会失败 |

### 借阅

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/borrow/add` | 借书，请求体传 `userId` 与 `bookId` |
| PUT | `/borrow/return/{id}` | 还书，`id` 为借阅记录 id，不是图书 id |
| GET | `/borrow/user/{userId}` | 查询该用户的借阅记录 |

借书请求示例：

```json
{
  "userId": 1,
  "bookId": 2
}
```

## 快速开始

**1. 准备数据库**

在 MySQL 中创建 `book_borrow` 库，执行 `sql/book_borrow.sql`。

**2. 启动后端**

修改 `src/main/resources/application.yml` 中的数据库账号密码，然后运行 `BookBorrowApplication`，默认端口 8080。

**3. 启动前端**

```bash
cd book-borrow-front
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`，后端已配置跨域放行该端口。

## 已知限制

- 接口返回格式不统一：成功返回中文字符串或实体对象，失败也是 HTTP 200
- 密码明文入库，登录接口返回完整用户对象，没有 Token 鉴权
- 图书列表没有分页与搜索
- 数据库为 MySQL 5.0，不支持生成列，无法用唯一索引做「未归还记录去重」
- 前端 `request.js` 中后端地址写死为 `localhost:8080`

## 后续计划

- 借书前在 service 层查询未归还记录，拦截重复借阅
- 引入统一返回体（code / message / data）与全局异常处理
- BCrypt 加密密码，登录返回脱敏，接入 JWT 鉴权
- 补借阅记录与还书操作页面
- 升级 MySQL 至 8.0，同步调整驱动与连接串
- 清理前端模板残留文件与后端冗余注释
