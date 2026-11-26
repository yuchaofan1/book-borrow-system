-- 创建数据库
CREATE DATABASE IF NOT EXISTS book_borrow DEFAULT CHARACTER SET utf8;
USE book_borrow;

-- 用户表
CREATE TABLE `user` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `name` VARCHAR(50),
  `role` VARCHAR(20),
  `create_time` DATETIME
);

-- 图书表
CREATE TABLE `book` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `book_name` VARCHAR(100) NOT NULL,
  `author` VARCHAR(50),
  `publisher` VARCHAR(100),
  `stock` INT DEFAULT 0,
  `create_time` DATETIME
);

-- 借阅记录表
CREATE TABLE `borrow` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `book_id` INT NOT NULL,
  `borrow_time` DATETIME DEFAULT NOW(),
  `return_time` DATETIME NULL COMMENT 'NULL 代表未归还'
);
