package server;

import exception.NetworkException;
import model.ChatMessage;
import model.MessageType;
import model.User;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息路由器
 * 负责消息的转发、路由和用户管理
 */
public class MessageRouter {
    // 在线用户映射：用户名 -> ClientHandler
    private final Map<String, ClientHandler> onlineUsers = new ConcurrentHashMap<>();

    // 用户会话映射：用户名 -> 用户信息
    private final Map<String, User> userSessions = new ConcurrentHashMap<>();

    // 聊天室成员映射：房间ID -> 用户名列表
    private final Map<String, Set<String>> roomMembers = new ConcurrentHashMap<>();

    // 私聊历史记录映射：用户名对 -> 消息列表
    private final Map<String, Queue<ChatMessage>> privateMessageHistory = new ConcurrentHashMap<>();

    // 群聊历史记录映射：房间ID -> 消息列表
    private final Map<String, Queue<ChatMessage>> groupMessageHistory = new ConcurrentHashMap<>();

    private final DatabaseManager databaseManager;
    private static final int MAX_HISTORY_SIZE = 100; // 最大历史记录数量

    public MessageRouter(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * 用户上线
     */
    public synchronized void userOnline(String username, User user, ClientHandler clientHandler) {
        onlineUsers.put(username, clientHandler);
        userSessions.put(username, user);

        // 更新数据库中的用户状态
        try {
            databaseManager.updateUserStatus(user.getId(), User.UserStatus.ONLINE);
        } catch (Exception e) {
            System.err.println("更新用户在线状态失败: " + e.getMessage());
        }

        System.out.println("用户上线: " + username + " (当前在线人数: " + onlineUsers.size() + ")");

        // 广播用户上线消息
        broadcastUserStatusChange(username, "online");
    }

    /**
     * 用户下线
     */
    public synchronized void userOffline(String username) {
        onlineUsers.remove(username);
        User user = userSessions.get(username);

        if (user != null) {
            // 更新数据库中的用户状态
            try {
                databaseManager.updateUserStatus(user.getId(), User.UserStatus.OFFLINE);
            } catch (Exception e) {
                System.err.println("更新用户离线状态失败: " + e.getMessage());
            }
        }

        // 从所有聊天室中移除用户
        for (Set<String> members : roomMembers.values()) {
            members.remove(username);
        }

        userSessions.remove(username);

        System.out.println("用户下线: " + username + " (当前在线人数: " + onlineUsers.size() + ")");

        // 广播用户下线消息
        broadcastUserStatusChange(username, "offline");
    }

    /**
     * 用户加入聊天室
     */
    public synchronized void joinRoom(String username, String roomId) {
        roomMembers.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(username);
        System.out.println("用户 " + username + " 加入聊天室: " + roomId);
    }

    /**
     * 用户离开聊天室
     */
    public synchronized void leaveRoom(String username, String roomId) {
        Set<String> members = roomMembers.get(roomId);
        if (members != null) {
            members.remove(username);
            // 如果聊天室没有成员了，删除空房间
            if (members.isEmpty()) {
                roomMembers.remove(roomId);
            }
        }
        System.out.println("用户 " + username + " 离开聊天室: " + roomId);
    }

    /**
     * 路由私聊消息
     */
    public void routePrivateMessage(ChatMessage message) {
        String receiver = message.getReceiver();
        String sender = message.getSender();

        // 保存消息到数据库
        try {
            databaseManager.saveMessage(message);
        } catch (Exception e) {
            System.err.println("保存私聊消息失败: " + e.getMessage());
        }

        // 保存到历史记录
        String historyKey = getPrivateHistoryKey(sender, receiver);
        privateMessageHistory.computeIfAbsent(historyKey, k -> new LinkedList<>()).add(message);
        trimHistory(privateMessageHistory.get(historyKey));

        // 转发给接收者
        ClientHandler receiverHandler = onlineUsers.get(receiver);
        if (receiverHandler != null) {
            try {
                receiverHandler.sendMessage(message);
                System.out.println("私聊消息已发送: " + sender + " -> " + receiver);
            } catch (Exception e) {
                System.err.println("发送私聊消息失败: " + e.getMessage());
            }
        } else {
            System.out.println("接收者不在线: " + receiver);
        }
    }

    /**
     * 路由群聊消息
     */
    public void routeGroupMessage(ChatMessage message) {
        String roomId = message.getRoom();
        String sender = message.getSender();

        // 保存消息到数据库
        try {
            databaseManager.saveMessage(message);
        } catch (Exception e) {
            System.err.println("保存群聊消息失败: " + e.getMessage());
        }

        // 保存到历史记录
        groupMessageHistory.computeIfAbsent(roomId, k -> new LinkedList<>()).add(message);
        trimHistory(groupMessageHistory.get(roomId));

        // 获取聊天室成员
        Set<String> members = roomMembers.get(roomId);
        if (members != null) {
            // 发送给聊天室中的所有成员（除了发送者）
            for (String member : members) {
                if (!member.equals(sender)) {
                    ClientHandler memberHandler = onlineUsers.get(member);
                    if (memberHandler != null) {
                        try {
                            memberHandler.sendMessage(message);
                        } catch (Exception e) {
                            System.err.println("发送群聊消息失败: " + e.getMessage());
                        }
                    }
                }
            }
            System.out.println("群聊消息已发送到房间 " + roomId + " (成员数: " + (members.size() - 1) + ")");
        } else {
            System.out.println("聊天室不存在或没有成员: " + roomId);
        }
    }

    /**
     * 广播系统消息
     */
    public void broadcastSystemMessage(String message) {
        ChatMessage systemMessage = new ChatMessage(message);
        systemMessage.setType(MessageType.SYSTEM_MESSAGE);

        broadcastToAllUsers(systemMessage);
        System.out.println("系统消息已广播: " + message);
    }

    /**
     * 广播用户状态变更
     */
    private void broadcastUserStatusChange(String username, String status) {
        ChatMessage statusMessage = new ChatMessage();
        statusMessage.setType(MessageType.USER_STATUS_CHANGE);
        statusMessage.setSender("system");
        statusMessage.setContent(username + ":" + status);

        broadcastToAllUsers(statusMessage);
    }

    /**
     * 向所有在线用户广播消息
     */
    private void broadcastToAllUsers(ChatMessage message) {
        List<String> disconnectedUsers = new ArrayList<>();

        for (Map.Entry<String, ClientHandler> entry : onlineUsers.entrySet()) {
            String username = entry.getKey();
            ClientHandler handler = entry.getValue();

            try {
                handler.sendMessage(message);
            } catch (Exception e) {
                System.err.println("向用户 " + username + " 广播消息失败: " + e.getMessage());
                disconnectedUsers.add(username);
            }
        }

        // 清理断开的连接
        for (String username : disconnectedUsers) {
            userOffline(username);
        }
    }

    /**
     * 获取在线用户列表
     */
    public List<String> getOnlineUsers() {
        return new ArrayList<>(onlineUsers.keySet());
    }

    /**
     * 获取聊天室成员列表
     */
    public List<String> getRoomMembers(String roomId) {
        Set<String> members = roomMembers.get(roomId);
        return members != null ? new ArrayList<>(members) : new ArrayList<>();
    }

    /**
     * 获取用户信息
     */
    public User getUserInfo(String username) {
        return userSessions.get(username);
    }

    /**
     * 检查用户是否在线
     */
    public boolean isUserOnline(String username) {
        return onlineUsers.containsKey(username);
    }

    /**
     * 获取私聊历史记录
     */
    public List<ChatMessage> getPrivateHistory(String user1, String user2, int limit) {
        String historyKey = getPrivateHistoryKey(user1, user2);
        Queue<ChatMessage> history = privateMessageHistory.get(historyKey);

        if (history == null) {
            // 如果内存中没有，从数据库加载
            try {
                // 这里简化处理，实际应该从数据库加载
                return new ArrayList<>();
            } catch (Exception e) {
                System.err.println("加载私聊历史记录失败: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        List<ChatMessage> result = new ArrayList<>(history);
        Collections.reverse(result); // 最新的消息在前

        return result.size() > limit ? result.subList(0, limit) : result;
    }

    /**
     * 获取群聊历史记录
     */
    public List<ChatMessage> getGroupHistory(String roomId, int limit) {
        Queue<ChatMessage> history = groupMessageHistory.get(roomId);

        if (history == null) {
            // 如果内存中没有，从数据库加载
            try {
                return databaseManager.getChatHistory(roomId, true, limit);
            } catch (Exception e) {
                System.err.println("加载群聊历史记录失败: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        List<ChatMessage> result = new ArrayList<>(history);
        Collections.reverse(result); // 最新的消息在前

        return result.size() > limit ? result.subList(0, limit) : result;
    }

    /**
     * 获取私聊历史记录的键
     */
    private String getPrivateHistoryKey(String user1, String user2) {
        // 确保键的一致性（按字母顺序排列）
        return user1.compareTo(user2) < 0 ? user1 + ":" + user2 : user2 + ":" + user1;
    }

    /**
     * 限制历史记录大小
     */
    private void trimHistory(Queue<ChatMessage> history) {
        while (history.size() > MAX_HISTORY_SIZE) {
            history.poll();
        }
    }

    /**
     * 获取服务器统计信息
     */
    public Map<String, Object> getServerStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("onlineUserCount", onlineUsers.size());
        stats.put("activeRoomCount", roomMembers.size());
        stats.put("totalPrivateHistory", privateMessageHistory.size());
        stats.put("totalGroupHistory", groupMessageHistory.size());

        // 计算每个房间的成员数
        Map<String, Integer> roomMemberCounts = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : roomMembers.entrySet()) {
            roomMemberCounts.put(entry.getKey(), entry.getValue().size());
        }
        stats.put("roomMemberCounts", roomMemberCounts);

        return stats;
    }

    /**
     * 清理资源
     */
    public void shutdown() {
        System.out.println("消息路由器正在关闭...");

        // 通知所有用户服务器即将关闭
        broadcastSystemMessage("服务器即将关闭，请保存您的聊天记录。");

        // 等待一段时间让消息发送完成
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 清理资源
        onlineUsers.clear();
        userSessions.clear();
        roomMembers.clear();
        privateMessageHistory.clear();
        groupMessageHistory.clear();

        System.out.println("消息路由器已关闭");
    }
}