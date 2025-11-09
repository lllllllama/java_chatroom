package server;

import exception.AuthenticationException;
import exception.DatabaseException;
import model.ChatMessage;
import model.ChatRoom;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库管理器
 * 处理所有数据库操作，包括用户管理、消息存储、聊天室管理等
 */
public class DatabaseManager {

    // 用户相关操作

    /**
     * 用户注册
     */
    public boolean registerUser(String username, String password, String nickname, String email)
            throws DatabaseException, AuthenticationException {
        // 检查用户名是否已存在
        if (userExists(username)) {
            throw AuthenticationException.userAlreadyExists(username);
        }

        // 检查用户名格式
        if (!util.MessageUtil.isValidUsername(username)) {
            throw AuthenticationException.invalidUsername(username);
        }

        String sql = "INSERT INTO users (username, password, nickname, email) VALUES (?, ?, ?, ?)";
        try {
            int result = util.DatabaseUtil.executeUpdate(sql, username, password, nickname, email);
            return result > 0;
        } catch (DatabaseException e) {
            if (e.getErrorCode() == DatabaseException.DUPLICATE_KEY) {
                throw AuthenticationException.userAlreadyExists(username);
            }
            throw e;
        }
    }

    /**
     * 用户登录验证
     */
    public User authenticateUser(String username, String password)
            throws DatabaseException, AuthenticationException {
        String sql = "SELECT id, username, password, nickname, email, avatar, create_time, last_login, status " +
                    "FROM users WHERE username = ?";

        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String storedPassword = resultSet.getString("password");
                if (!password.equals(storedPassword)) {
                    throw AuthenticationException.invalidCredentials();
                }

                User user = createUserFromResultSet(resultSet);

                // 更新最后登录时间
                updateLastLogin(user.getId());

                return user;
            } else {
                throw AuthenticationException.userNotFound(username);
            }
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 检查用户是否存在
     */
    public boolean userExists(String username) throws DatabaseException {
        String sql = "SELECT COUNT(*) as count FROM users WHERE username = ?";

        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("count") > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 根据用户名获取用户信息
     */
    public User getUserByUsername(String username) throws DatabaseException {
        String sql = "SELECT id, username, password, nickname, email, avatar, create_time, last_login, status " +
                    "FROM users WHERE username = ?";

        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return createUserFromResultSet(resultSet);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 根据ID获取用户信息
     */
    public User getUserById(int userId) throws DatabaseException {
        String sql = "SELECT id, username, password, nickname, email, avatar, create_time, last_login, status " +
                    "FROM users WHERE id = ?";

        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return createUserFromResultSet(resultSet);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 更新用户状态
     */
    public boolean updateUserStatus(int userId, User.UserStatus status) throws DatabaseException {
        String sql = "UPDATE users SET status = ? WHERE id = ?";
        try {
            return util.DatabaseUtil.executeUpdate(sql, status.toString(), userId) > 0;
        } catch (DatabaseException e) {
            throw new DatabaseException(DatabaseException.UPDATE_ERROR, "users", userId, e);
        }
    }

    /**
     * 获取在线用户列表
     */
    public List<User> getOnlineUsers() throws DatabaseException {
        String sql = "SELECT id, username, password, nickname, email, avatar, create_time, last_login, status " +
                    "FROM users WHERE status = 'online' ORDER BY last_login DESC";

        List<User> users = new ArrayList<>();
        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(createUserFromResultSet(resultSet));
            }
            return users;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 更新最后登录时间
     */
    private void updateLastLogin(int userId) throws DatabaseException {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
        try {
            util.DatabaseUtil.executeUpdate(sql, userId);
        } catch (DatabaseException e) {
            System.err.println("更新最后登录时间失败: " + e.getMessage());
        }
    }

    // 聊天室相关操作

    /**
     * 创建聊天室
     */
    public boolean createChatRoom(ChatRoom chatRoom) throws DatabaseException {
        String sql = "INSERT INTO chat_rooms (id, name, description, creator_id, max_members, is_private) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            int result = util.DatabaseUtil.executeUpdate(sql,
                chatRoom.getId(),
                chatRoom.getName(),
                chatRoom.getDescription(),
                chatRoom.getCreatorId(),
                chatRoom.getMaxMembers(),
                chatRoom.isPrivate());

            if (result > 0) {
                // 将创建者加入聊天室并设为群主
                return addUserToRoom(chatRoom.getCreatorId(), chatRoom.getId(), ChatRoom.MemberRole.OWNER);
            }
            return false;
        } catch (DatabaseException e) {
            if (e.getErrorCode() == DatabaseException.DUPLICATE_KEY) {
                throw new DatabaseException(DatabaseException.DUPLICATE_KEY,
                    "聊天室ID已存在: " + chatRoom.getId());
            }
            throw e;
        }
    }

    /**
     * 获取聊天室列表
     */
    public List<ChatRoom> getChatRooms() throws DatabaseException {
        String sql = "SELECT id, name, description, creator_id, max_members, is_private, " +
                    "create_time, update_time FROM chat_rooms WHERE id NOT IN " +
                    "(SELECT room_id FROM user_rooms WHERE user_id = ?) ORDER BY create_time DESC";

        // 这里应该传入用户ID，暂时返回所有公开聊天室
        String publicRoomsSql = "SELECT id, name, description, creator_id, max_members, is_private, " +
                               "create_time, update_time FROM chat_rooms WHERE is_private = false " +
                               "ORDER BY create_time DESC";

        List<ChatRoom> rooms = new ArrayList<>();
        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(publicRoomsSql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                rooms.add(createChatRoomFromResultSet(resultSet));
            }
            return rooms;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, publicRoomsSql, e);
        }
    }

    /**
     * 获取用户已加入的聊天室列表
     */
    public List<ChatRoom> getUserRooms(int userId) throws DatabaseException {
        String sql = "SELECT r.id, r.name, r.description, r.creator_id, r.max_members, r.is_private, " +
                    "r.create_time, r.update_time FROM chat_rooms r " +
                    "JOIN user_rooms ur ON r.id = ur.room_id " +
                    "WHERE ur.user_id = ? ORDER BY ur.join_time DESC";

        List<ChatRoom> rooms = new ArrayList<>();
        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                rooms.add(createChatRoomFromResultSet(resultSet));
            }
            return rooms;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 加入聊天室
     */
    public boolean addUserToRoom(String username, String roomId, ChatRoom.MemberRole role) throws DatabaseException {
        // 先获取用户ID
        User user = getUserByUsername(username);
        if (user == null) {
            throw new DatabaseException(DatabaseException.DATA_NOT_FOUND, "users", "username=" + username);
        }

        return addUserToRoom(user.getId(), roomId, role);
    }

    /**
     * 加入聊天室（通过用户ID）
     */
    public boolean addUserToRoom(int userId, String roomId, ChatRoom.MemberRole role) throws DatabaseException {
        String sql = "INSERT INTO user_rooms (user_id, room_id, role) VALUES (?, ?, ?)";
        try {
            return util.DatabaseUtil.executeUpdate(sql, userId, roomId, role.toString()) > 0;
        } catch (DatabaseException e) {
            if (e.getErrorCode() == DatabaseException.DUPLICATE_KEY) {
                // 用户已经在聊天室中
                return true;
            }
            throw e;
        }
    }

    /**
     * 离开聊天室
     */
    public boolean removeUserFromRoom(int userId, String roomId) throws DatabaseException {
        String sql = "DELETE FROM user_rooms WHERE user_id = ? AND room_id = ?";
        try {
            return util.DatabaseUtil.executeUpdate(sql, userId, roomId) > 0;
        } catch (DatabaseException e) {
            throw new DatabaseException(DatabaseException.DELETE_ERROR, "user_rooms",
                "user_id=" + userId + ", room_id=" + roomId, e);
        }
    }

    // 消息相关操作

    /**
     * 保存聊天消息
     */
    public boolean saveMessage(ChatMessage message) throws DatabaseException {
        String sql = "INSERT INTO chat_messages (sender_id, receiver_id, room_id, message_type, content, " +
                    "send_time, reply_to_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            User sender = getUserByUsername(message.getSender());
            if (sender == null) {
                throw new DatabaseException(DatabaseException.DATA_NOT_FOUND, "users",
                    "username=" + message.getSender());
            }

            Integer receiverId = null;
            if (message.getReceiver() != null) {
                User receiver = getUserByUsername(message.getReceiver());
                if (receiver != null) {
                    receiverId = receiver.getId();
                }
            }

            return util.DatabaseUtil.executeUpdate(sql,
                sender.getId(),
                receiverId,
                message.getRoom(),
                message.getType().toString(),
                message.getContent(),
                new Timestamp(message.getSendTime().getTime()),
                message.getReplyToId() > 0 ? message.getReplyToId() : null
            ) > 0;
        } catch (DatabaseException e) {
            throw new DatabaseException(DatabaseException.INSERT_ERROR, "chat_messages", e);
        }
    }

    /**
     * 获取聊天记录
     */
    public List<ChatMessage> getChatHistory(String target, boolean isGroupChat, int limit) throws DatabaseException {
        String sql;
        if (isGroupChat) {
            sql = "SELECT m.id, u1.username as sender, u2.username as receiver, m.room_id, " +
                  "m.message_type, m.content, m.send_time, m.reply_to_id " +
                  "FROM chat_messages m " +
                  "LEFT JOIN users u1 ON m.sender_id = u1.id " +
                  "LEFT JOIN users u2 ON m.receiver_id = u2.id " +
                  "WHERE m.room_id = ? AND m.is_deleted = false " +
                  "ORDER BY m.send_time DESC LIMIT ?";
        } else {
            // 私聊消息
            sql = "SELECT m.id, u1.username as sender, u2.username as receiver, m.room_id, " +
                  "m.message_type, m.content, m.send_time, m.reply_to_id " +
                  "FROM chat_messages m " +
                  "LEFT JOIN users u1 ON m.sender_id = u1.id " +
                  "LEFT JOIN users u2 ON m.receiver_id = u2.id " +
                  "WHERE (m.sender_id = (SELECT id FROM users WHERE username = ?) OR " +
                  "m.receiver_id = (SELECT id FROM users WHERE username = ?)) " +
                  "AND m.room_id IS NULL AND m.is_deleted = false " +
                  "ORDER BY m.send_time DESC LIMIT ?";
        }

        List<ChatMessage> messages = new ArrayList<>();
        try (Connection connection = util.DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (isGroupChat) {
                statement.setString(1, target);
                statement.setInt(2, limit);
            } else {
                statement.setString(1, target);
                statement.setString(2, target);
                statement.setInt(3, limit);
            }

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                messages.add(createMessageFromResultSet(resultSet));
            }
            return messages;
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    // 辅助方法：从ResultSet创建User对象
    private User createUserFromResultSet(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getInt("id"));
        user.setUsername(resultSet.getString("username"));
        user.setPassword(resultSet.getString("password"));
        user.setNickname(resultSet.getString("nickname"));
        user.setEmail(resultSet.getString("email"));
        user.setAvatar(resultSet.getString("avatar"));
        user.setCreateTime(resultSet.getTimestamp("create_time"));
        user.setLastLogin(resultSet.getTimestamp("last_login"));
        user.setStatusFromString(resultSet.getString("status"));
        return user;
    }

    // 辅助方法：从ResultSet创建ChatRoom对象
    private ChatRoom createChatRoomFromResultSet(ResultSet resultSet) throws SQLException {
        ChatRoom room = new ChatRoom();
        room.setId(resultSet.getString("id"));
        room.setName(resultSet.getString("name"));
        room.setDescription(resultSet.getString("description"));
        room.setCreatorId(resultSet.getString("creator_id"));
        room.setMaxMembers(resultSet.getInt("max_members"));
        room.setPrivate(resultSet.getBoolean("is_private"));
        room.setCreateTime(resultSet.getTimestamp("create_time"));
        room.setUpdateTime(resultSet.getTimestamp("update_time"));
        return room;
    }

    // 辅助方法：从ResultSet创建ChatMessage对象
    private ChatMessage createMessageFromResultSet(ResultSet resultSet) throws SQLException {
        ChatMessage message = new ChatMessage();
        message.setId(resultSet.getLong("id"));
        message.setSender(resultSet.getString("sender"));
        message.setReceiver(resultSet.getString("receiver"));
        message.setRoom(resultSet.getString("room_id"));
        message.setContent(resultSet.getString("content"));
        message.setSendTime(resultSet.getTimestamp("send_time"));

        long replyToId = resultSet.getLong("reply_to_id");
        if (replyToId > 0) {
            message.setReplyToId(replyToId);
        }

        // 设置消息类型
        String messageType = resultSet.getString("message_type");
        if (messageType != null) {
            try {
                message.setType(model.MessageType.valueOf(messageType));
            } catch (IllegalArgumentException e) {
                message.setType(model.MessageType.PRIVATE_MESSAGE);
            }
        }

        return message;
    }
}