-- Java多线程网络聊天室系统数据库建表脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS java_chatroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE java_chatroom;

-- 用户表
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名，唯一',
    password VARCHAR(255) NOT NULL COMMENT '密码，加密存储',
    nickname VARCHAR(100) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    last_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后登录时间',
    status ENUM('online', 'offline', 'busy', 'invisible') DEFAULT 'offline' COMMENT '用户状态',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 聊天室表
CREATE TABLE chat_rooms (
    id VARCHAR(50) PRIMARY KEY COMMENT '聊天室ID',
    name VARCHAR(100) NOT NULL COMMENT '聊天室名称',
    description TEXT DEFAULT NULL COMMENT '聊天室描述',
    creator_id INT NOT NULL COMMENT '创建者ID',
    max_members INT DEFAULT 100 COMMENT '最大成员数',
    is_private BOOLEAN DEFAULT FALSE COMMENT '是否为私有聊天室',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_creator (creator_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天室表';

-- 用户房间关系表
CREATE TABLE user_rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    room_id VARCHAR(50) NOT NULL COMMENT '聊天室ID',
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    role ENUM('owner', 'admin', 'member') DEFAULT 'member' COMMENT '在房间中的角色',
    is_muted BOOLEAN DEFAULT FALSE COMMENT '是否被禁言',
    last_read_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '最后阅读时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES chat_rooms(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_room (user_id, room_id),
    INDEX idx_user (user_id),
    INDEX idx_room (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户房间关系表';

-- 聊天消息表
CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id INT NOT NULL COMMENT '发送者ID',
    receiver_id INT DEFAULT NULL COMMENT '接收者ID（私聊时使用，群聊时为NULL）',
    room_id VARCHAR(50) DEFAULT NULL COMMENT '聊天室ID（群聊时使用，私聊时为NULL）',
    message_type ENUM('text', 'image', 'file', 'system') DEFAULT 'text' COMMENT '消息类型',
    content TEXT NOT NULL COMMENT '消息内容',
    file_url VARCHAR(500) DEFAULT NULL COMMENT '文件URL（文件消息时使用）',
    reply_to_id BIGINT DEFAULT NULL COMMENT '回复的消息ID',
    is_deleted BOOLEAN DEFAULT FALSE COMMENT '是否已删除',
    send_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    read_time TIMESTAMP NULL DEFAULT NULL COMMENT '阅读时间',
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES chat_rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (reply_to_id) REFERENCES chat_messages(id) ON DELETE SET NULL,
    INDEX idx_sender (sender_id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_room (room_id),
    INDEX idx_send_time (send_time),
    INDEX idx_type (message_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- 系统消息表
CREATE TABLE system_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT NOT NULL COMMENT '消息内容',
    message_type ENUM('announcement', 'warning', 'maintenance') DEFAULT 'announcement' COMMENT '系统消息类型',
    target_type ENUM('all', 'users', 'rooms') DEFAULT 'all' COMMENT '目标类型',
    target_ids TEXT DEFAULT NULL COMMENT '目标ID列表（JSON格式）',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否激活',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    expire_time TIMESTAMP NULL DEFAULT NULL COMMENT '过期时间',
    creator_id INT DEFAULT NULL COMMENT '创建者ID',
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_type (message_type),
    INDEX idx_active (is_active),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息表';

-- 用户好友关系表
CREATE TABLE user_friends (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL COMMENT '用户ID',
    friend_id INT NOT NULL COMMENT '好友ID',
    add_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    status ENUM('pending', 'accepted', 'blocked') DEFAULT 'pending' COMMENT '好友状态',
    remark VARCHAR(100) DEFAULT NULL COMMENT '好友备注',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (friend_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_friendship (user_id, friend_id),
    INDEX idx_user (user_id),
    INDEX idx_friend (friend_id),
    CHECK (user_id != friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户好友关系表';

-- 创建视图：用户在线统计
CREATE VIEW user_online_stats AS
SELECT
    status,
    COUNT(*) as user_count,
    MAX(last_login) as latest_login
FROM users
GROUP BY status;

-- 创建视图：聊天室统计
CREATE VIEW room_stats AS
SELECT
    r.id,
    r.name,
    r.creator_id,
    COUNT(ur.user_id) as member_count,
    COUNT(m.id) as message_count,
    MAX(m.send_time) as last_message_time
FROM chat_rooms r
LEFT JOIN user_rooms ur ON r.id = ur.room_id
LEFT JOIN chat_messages m ON r.id = m.room_id
GROUP BY r.id, r.name, r.creator_id;