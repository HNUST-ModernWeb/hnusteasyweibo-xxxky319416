# 简易微博 - 数据库设计文档

## 1. 数据库概述

本项目使用 MySQL 数据库存储微博平台的所有数据。数据库名为 `easyweibo`，包含以下核心数据表：

| 表名 | 说明 |
| :--- | :--- |
| `users` | 用户信息表 |
| `weibos` | 微博内容表 |
| `comments` | 评论表 |
| `likes` | 点赞表 |

---

## 2. 数据表设计

### 2.1 users 表（用户信息表）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | INT | PRIMARY KEY, AUTO_INCREMENT | 用户唯一标识 |
| `username` | VARCHAR(50) | NOT NULL, UNIQUE | 用户名 |
| `email` | VARCHAR(100) | NOT NULL, UNIQUE | 邮箱地址 |
| `password` | VARCHAR(255) | NOT NULL | 加密后的密码 |
| `avatar` | VARCHAR(255) | NULL | 头像URL |
| `created_at` | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| `updated_at` | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引设计：**
- 主键索引：`id`
- 唯一索引：`username`, `email`

### 2.2 weibos 表（微博内容表）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | INT | PRIMARY KEY, AUTO_INCREMENT | 微博唯一标识 |
| `user_id` | INT | NOT NULL, FOREIGN KEY | 发布用户ID |
| `content` | TEXT | NOT NULL | 微博内容 |
| `images` | TEXT | NULL | 图片URL列表（JSON格式） |
| `likes_count` | INT | DEFAULT 0 | 点赞数 |
| `comments_count` | INT | DEFAULT 0 | 评论数 |
| `created_at` | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| `updated_at` | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引设计：**
- 主键索引：`id`
- 外键索引：`user_id` → `users(id)`
- 普通索引：`created_at`（用于时间排序）

### 2.3 comments 表（评论表）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | INT | PRIMARY KEY, AUTO_INCREMENT | 评论唯一标识 |
| `weibo_id` | INT | NOT NULL, FOREIGN KEY | 所属微博ID |
| `user_id` | INT | NOT NULL, FOREIGN KEY | 评论用户ID |
| `content` | TEXT | NOT NULL | 评论内容 |
| `created_at` | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引设计：**
- 主键索引：`id`
- 外键索引：`weibo_id` → `weibos(id)`
- 外键索引：`user_id` → `users(id)`
- 复合索引：`(weibo_id, created_at)`（用于按时间排序查询评论）

### 2.4 likes 表（点赞表）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| `id` | INT | PRIMARY KEY, AUTO_INCREMENT | 点赞唯一标识 |
| `weibo_id` | INT | NOT NULL, FOREIGN KEY | 被点赞微博ID |
| `user_id` | INT | NOT NULL, FOREIGN KEY | 点赞用户ID |
| `created_at` | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引设计：**
- 主键索引：`id`
- 外键索引：`weibo_id` → `weibos(id)`
- 外键索引：`user_id` → `users(id)`
- 唯一索引：`(weibo_id, user_id)`（确保同一用户对同一微博只能点赞一次）

---

## 3. ER 关系图

```mermaid
erDiagram
    USERS ||--o{ WEIBOS : "发布"
    USERS ||--o{ COMMENTS : "评论"
    USERS ||--o{ LIKES : "点赞"
    WEIBOS ||--o{ COMMENTS : "包含"
    WEIBOS ||--o{ LIKES : "被点赞"

    USERS {
        int id PK
        varchar username UK
        varchar email UK
        varchar password
        varchar avatar
        datetime created_at
        datetime updated_at
    }

    WEIBOS {
        int id PK
        int user_id FK
        text content
        text images
        int likes_count
        int comments_count
        datetime created_at
        datetime updated_at
    }

    COMMENTS {
        int id PK
        int weibo_id FK
        int user_id FK
        text content
        datetime created_at
    }

    LIKES {
        int id PK
        int weibo_id FK
        int user_id FK
        datetime created_at
    }
```

---

## 4. 数据库初始化脚本

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS easyweibo 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

USE easyweibo;

-- 创建 users 表
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    avatar VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建 weibos 表
CREATE TABLE IF NOT EXISTS weibos (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    content TEXT NOT NULL,
    images TEXT,
    likes_count INT DEFAULT 0,
    comments_count INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建 comments 表
CREATE TABLE IF NOT EXISTS comments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    weibo_id INT NOT NULL,
    user_id INT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_weibo_id (weibo_id),
    INDEX idx_user_id (user_id),
    INDEX idx_weibo_created (weibo_id, created_at),
    FOREIGN KEY (weibo_id) REFERENCES weibos(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建 likes 表
CREATE TABLE IF NOT EXISTS likes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    weibo_id INT NOT NULL,
    user_id INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_weibo_id (weibo_id),
    INDEX idx_user_id (user_id),
    UNIQUE INDEX uk_weibo_user (weibo_id, user_id),
    FOREIGN KEY (weibo_id) REFERENCES weibos(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入测试数据
INSERT INTO users (username, email, password, avatar) VALUES 
('admin', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'https://ui-avatars.com/api/?name=Admin&background=random'),
('testuser', 'test@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'https://ui-avatars.com/api/?name=Test+User&background=random');

INSERT INTO weibos (user_id, content, images, likes_count, comments_count) VALUES 
(1, '欢迎来到简易微博平台！这是我的第一条微博。', NULL, 5, 2),
(2, '今天天气真好，出来晒太阳啦！☀️', '["https://picsum.photos/400/300"]', 12, 5);

INSERT INTO comments (weibo_id, user_id, content) VALUES 
(1, 2, '欢迎欢迎！🎉'),
(1, 1, '谢谢支持！'),
(2, 1, '确实不错！');

INSERT INTO likes (weibo_id, user_id) VALUES 
(1, 2),
(2, 1),
(2, 2);
```

---

## 5. 数据字典

### 5.1 用户状态说明

| 状态 | 说明 |
| :--- | :--- |
| 正常 | 用户可正常使用所有功能 |

### 5.2 微博状态说明

| 状态 | 说明 |
| :--- | :--- |
| 正常 | 微博可见，可被点赞、评论 |

---

## 6. 数据库配置说明

后端服务使用以下数据库连接配置：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| 数据库名 | `easyweibo` | 数据库名称 |
| 用户名 | `root` | 数据库用户名 |
| 密码 | `password` | 数据库密码 |
| 主机 | `localhost` | 数据库主机地址 |
| 端口 | `3306` | MySQL 默认端口 |
| 字符集 | `utf8mb4` | 支持 emoji 表情 |

配置文件位置：`backend/src/main/resources/application.yml`