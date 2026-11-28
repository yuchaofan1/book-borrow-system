# 图书借阅管理系统部署包

适用：Ubuntu 22.04 / Debian 11 云服务器，Nginx + Spring Boot jar + MySQL 8。

## 1. 服务器准备

```bash
sudo apt update
sudo apt install -y openjdk-11-jre nginx mysql-server
```

MySQL 8 安装后执行安全初始化，按提示设置 root 密码。

## 2. 建库与导入数据

```bash
sudo mysql -uroot -p
```

```sql
CREATE DATABASE IF NOT EXISTS book_borrow DEFAULT CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'book_borrow'@'localhost' IDENTIFIED BY '换成自己的密码';
GRANT ALL PRIVILEGES ON book_borrow.* TO 'book_borrow'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

```bash
sudo mysql -uroot -p book_borrow < sql/book_borrow.sql
```

脚本会建表并写入演示账号：

- 管理员：`admin / admin`
- 普通用户：`zhangsan / 123456`、`lisi / 123456`

## 3. 上传后端

```bash
sudo useradd -r -s /usr/sbin/nologin bookborrow
sudo mkdir -p /opt/book-borrow
sudo cp book-borrow.jar /opt/book-borrow/
sudo chown -R bookborrow:bookborrow /opt/book-borrow
```

复制 `book-borrow.service` 到 `/etc/systemd/system/`，先把 `DB_PASSWORD` 和 `JWT_SECRET` 改成自己的值：

```bash
sudo cp book-borrow.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now book-borrow
sudo systemctl status book-borrow
```

`JWT_SECRET` 至少 32 个字符，可用 `openssl rand -hex 32` 生成。

## 4. 上传前端

```bash
sudo mkdir -p /var/www/book-borrow
sudo cp -r front-dist/* /var/www/book-borrow/
sudo chown -R www-data:www-data /var/www/book-borrow
```

复制 `nginx.conf` 到 `/etc/nginx/sites-available/book-borrow`，软链到 `sites-enabled`，然后：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 5. 访问

浏览器打开 `http://服务器公网IP/`，用 `admin / admin` 登录。

云服务器安全组需放行 80 端口；后端 8080 只监听本机，由 Nginx 转发，不需要对公网开放。

## 6. 本地重新打包

```bash
# 前端
cd book-borrow-front
npm ci
npm run build

# 后端
cd ..
mvn clean package -DskipTests
```

产物：`target/book-borrow-system-0.0.1-SNAPSHOT.jar` 与 `book-borrow-front/dist/`。

## 7. 注意事项

- `application.yml` 的数据库、端口、JWT 密钥都支持环境变量覆盖，生产环境不要用默认密码。
- 修改 `JWT_SECRET` 后所有旧 token 会立即失效，需要重新登录。
- 当前密码仍为明文存储，仅适合教学演示；生产环境应改为 BCrypt。
