-- 图书借阅管理系统建库脚本（MySQL 8.x）
CREATE DATABASE IF NOT EXISTS book_borrow DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE book_borrow;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `name` VARCHAR(50),
  `role` VARCHAR(20) NOT NULL DEFAULT 'user',
  `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '1 启用，0 禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 图书表
CREATE TABLE IF NOT EXISTS `book` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `book_name` VARCHAR(100) NOT NULL,
  `author` VARCHAR(50),
  `publisher` VARCHAR(100),
  `category` VARCHAR(50) NOT NULL DEFAULT '未分类',
  `stock` INT NOT NULL DEFAULT 0,
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 上架，0 下架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 借阅记录表
CREATE TABLE IF NOT EXISTS `borrow` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `book_id` INT NOT NULL,
  `borrow_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `due_time` DATETIME NULL COMMENT '应还时间，默认借出后 30 天',
  `return_time` DATETIME NULL COMMENT 'NULL 代表未归还',
  KEY `idx_borrow_user` (`user_id`),
  KEY `idx_borrow_book` (`book_id`),
  CONSTRAINT `fk_borrow_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_borrow_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 演示账号（密码为明文，仅用于教学演示）
INSERT INTO `user` (`username`, `password`, `name`, `role`, `enabled`) VALUES
  ('admin', 'admin', 'Admin', 'admin', 1),
  ('zhangsan', '123456', '张三', 'user', 1),
  ('lisi', '123456', '李四', 'user', 1);

-- 演示图书
INSERT INTO `book` (`book_name`, `author`, `publisher`, `category`, `stock`, `status`) VALUES
  ('Java编程思想', 'Bruce Eckel', '机械工业出版社', '计算机', 2, 1),
  ('深入理解计算机系统', 'Randal Bryant', '机械工业出版社', '计算机', 1, 1),
  ('活着', '余华', '作家出版社', '文学', 3, 1),
  ('人类简史', '尤瓦尔·赫拉利', '中信出版社', '历史', 2, 1);
