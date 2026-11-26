\# 图书借阅管理系统（后端）

基于 SpringBoot + MyBatis + MySQL 开发的图书借阅系统后端接口。



\## 技术栈

\- Java 11

\- Spring Boot 2.7.15

\- MyBatis

\- MySQL 5.0

\- Lombok



\## 功能模块

\### 用户模块

\- 用户注册（用户名唯一校验）

\- 用户登录校验



\### 图书模块

\- 新增图书

\- 修改图书信息

\- 删除图书

\- 根据id查询图书

\- 查询全部图书列表



\### 借阅模块

\- 借书：校验库存、校验是否重复借阅，扣减库存，新增借阅记录

\- 还书：更新归还时间，归还图书库存+1

\- 查询个人借阅记录



\## 数据库表

\- `user` 用户表

\- `book` 图书表

\- `borrow` 借阅记录表



\## 接口说明

基础地址：`http://localhost:8080`



\### 用户接口

\- `POST /user/register` 用户注册

\- `POST /user/login` 用户登录



\### 图书接口

\- `POST /book/add` 新增图书

\- `GET /book` 查询全部图书

\- `GET /book/{id}` 根据id查询图书

\- `PUT /book/update` 修改图书

\- `DELETE /book/{id}` 删除图书



\### 借阅接口

\- `POST /borrow` 借书

\- `PUT /borrow/{borrowId}` 还书

\- `GET /borrow/user/{userId}` 查询用户借阅记录



\## 运行方式

1\. 在 MySQL 中创建数据库 `book\_borrow`，执行建表语句

2\. 修改 `application.yml` 中的数据库账号、密码

3\. 启动 `BookBorrowApplication`

4\. 使用 Postman / ApiPost 测试接口



\## 后续计划

\- 统一返回结果封装

\- JWT 登录鉴权

\- Vue 前端页面开发



