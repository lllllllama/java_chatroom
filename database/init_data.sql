-- Java多线程网络聊天室系统初始化数据脚本

USE java_chatroom;

-- 插入默认用户（密码都是 123456 的MD5值）
INSERT INTO users (username, password, nickname, email, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin@chatroom.com', 'online'),
('testuser1', 'e10adc3949ba59abbe56e057f20f883e', '测试用户1', 'test1@chatroom.com', 'offline'),
('testuser2', 'e10adc3949ba59abbe56e057f20f883e', '测试用户2', 'test2@chatroom.com', 'offline'),
('alice', 'e10adc3949ba59abbe56e057f20f883e', 'Alice', 'alice@chatroom.com', 'offline'),
('bob', 'e10adc3949ba59abbe56e057f20f883e', 'Bob', 'bob@chatroom.com', 'offline'),
('charlie', 'e10adc3949ba59abbe56e057f20f883e', 'Charlie', 'charlie@chatroom.com', 'offline');

-- 插入默认聊天室
INSERT INTO chat_rooms (id, name, description, creator_id, max_members, is_private) VALUES
('lobby', '大厅', '系统默认聊天大厅，所有用户都可以加入', 1, 1000, FALSE),
('tech', '技术交流', 'Java编程技术交流群', 1, 500, FALSE),
('random', '闲聊', '随便聊聊，各种话题都可以', 1, 200, FALSE),
('help', '帮助中心', '系统使用帮助和问题反馈', 1, 100, FALSE);

-- 将用户添加到默认聊天室
INSERT INTO user_rooms (user_id, room_id, role) VALUES
(1, 'lobby', 'admin'),
(2, 'lobby', 'member'),
(3, 'lobby', 'member'),
(4, 'lobby', 'member'),
(5, 'lobby', 'member'),
(6, 'lobby', 'member'),
(1, 'tech', 'admin'),
(2, 'tech', 'member'),
(4, 'tech', 'member'),
(5, 'tech', 'member'),
(1, 'random', 'admin'),
(3, 'random', 'member'),
(5, 'random', 'member'),
(6, 'random', 'member'),
(1, 'help', 'admin');

-- 插入一些测试消息
INSERT INTO chat_messages (sender_id, room_id, message_type, content) VALUES
(1, 'lobby', 'system', '欢迎来到Java聊天室系统！'),
(2, 'lobby', 'text', '大家好，我是testuser1'),
(3, 'lobby', 'text', '这个聊天室系统很不错'),
(4, 'tech', 'text', '有人知道Java 8的新特性吗？'),
(5, 'tech', 'text', 'Lambda表达式和Stream API是很重要的新特性'),
(6, 'random', 'text', '今天天气真好'),
(2, 'random', 'text', '是的，适合出去走走'),
(1, 'help', 'text', '如果遇到问题，请在这里提问');

-- 插入一些私聊消息
INSERT INTO chat_messages (sender_id, receiver_id, message_type, content) VALUES
(4, 5, 'text', 'Hi Alice'),
(5, 4, 'text', 'Hi Bob，很高兴认识你'),
(4, 5, 'text', '我们可以在技术交流群讨论更多技术话题'),
(5, 4, 'text', '好的，我会加入的');

-- 插入一些好友关系
INSERT INTO user_friends (user_id, friend_id, status, remark) VALUES
(4, 5, 'accepted', 'Alice'),
(5, 4, 'accepted', 'Bob'),
(2, 3, 'accepted', 'Test User 2'),
(3, 2, 'accepted', 'Test User 1'),
(1, 4, 'accepted', 'Alice'),
(4, 1, 'accepted', 'Admin');

-- 插入系统消息
INSERT INTO system_messages (title, content, message_type, target_type, is_active, creator_id) VALUES
('欢迎使用Java聊天室', '欢迎您使用Java多线程网络聊天室系统！本系统支持私聊、群聊、文件传输等功能。', 'announcement', 'all', TRUE, 1),
('系统维护通知', '系统将于每周日凌晨2:00-4:00进行例行维护，期间可能无法正常使用，请提前做好准备。', 'warning', 'all', TRUE, 1),
('新功能上线', '聊天室系统新增了文件传输功能，您可以在聊天中发送图片和文档文件。', 'announcement', 'all', TRUE, 1);

-- 创建触发器：用户状态变更时记录日志
DELIMITER //
CREATE TRIGGER user_status_change
AFTER UPDATE ON users
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO chat_messages (sender_id, room_id, message_type, content)
        VALUES (NEW.id, 'lobby', 'system',
                CONCAT('用户 ', NEW.username, ' 状态从 ', OLD.status, ' 变更为 ', NEW.status));
    END IF;
END//
DELIMITER ;

-- 创建存储过程：获取用户最近的聊天记录
DELIMITER //
CREATE PROCEDURE GetUserRecentMessages(IN userId INT, IN limitCount INT)
BEGIN
    SELECT
        m.id,
        m.sender_id,
        u.username as sender_name,
        m.receiver_id,
        ur.username as receiver_name,
        m.room_id,
        cr.name as room_name,
        m.message_type,
        m.content,
        m.send_time
    FROM chat_messages m
    LEFT JOIN users u ON m.sender_id = u.id
    LEFT JOIN users ur ON m.receiver_id = ur.id
    LEFT JOIN chat_rooms cr ON m.room_id = cr.id
    WHERE (m.sender_id = userId OR m.receiver_id = userId OR m.room_id IN (
        SELECT room_id FROM user_rooms WHERE user_id = userId
    ))
    AND m.is_deleted = FALSE
    ORDER BY m.send_time DESC
    LIMIT limitCount;
END//
DELIMITER ;

-- 创建存储过程：获取聊天室成员列表
DELIMITER //
CREATE PROCEDURE GetRoomMembers(IN roomId VARCHAR(50))
BEGIN
    SELECT
        u.id,
        u.username,
        u.nickname,
        u.status,
        ur.role,
        ur.join_time,
        ur.is_muted
    FROM user_rooms ur
    JOIN users u ON ur.user_id = u.id
    WHERE ur.room_id = roomId
    ORDER BY ur.role DESC, u.username ASC;
END//
DELIMITER ;