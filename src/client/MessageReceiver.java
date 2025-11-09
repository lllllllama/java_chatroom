package client;

import exception.NetworkException;
import model.ChatMessage;
import model.MessageType;

import javax.swing.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.function.Consumer;

/**
 * 消息接收器
 * 负责从服务器接收消息并处理
 */
public class MessageReceiver implements Runnable {
    private final Socket socket;
    private final ObjectInputStream input;
    private final Consumer<ChatMessage> messageHandler;
    private final Runnable disconnectHandler;
    private volatile boolean running;

    // 心跳相关
    private long lastHeartbeatTime;
    private static final long HEARTBEAT_INTERVAL = 30000; // 30秒
    private static final long HEARTBEAT_TIMEOUT = 90000;   // 90秒

    public MessageReceiver(Socket socket, Consumer<ChatMessage> messageHandler, Runnable disconnectHandler) throws IOException {
        this.socket = socket;
        this.input = new ObjectInputStream(socket.getInputStream());
        this.messageHandler = messageHandler;
        this.disconnectHandler = disconnectHandler;
        this.running = false;
        this.lastHeartbeatTime = System.currentTimeMillis();

        // 设置socket超时
        socket.setSoTimeout(5000); // 5秒读取超时
    }

    @Override
    public void run() {
        running = true;
        System.out.println("消息接收器启动");

        while (running && !socket.isClosed()) {
            try {
                Object receivedObject = input.readObject();

                if (receivedObject instanceof ChatMessage) {
                    ChatMessage message = (ChatMessage) receivedObject;
                    handleMessage(message);

                    // 更新心跳时间
                    lastHeartbeatTime = System.currentTimeMillis();
                }

            } catch (SocketTimeoutException e) {
                // 检查心跳超时
                checkHeartbeatTimeout();
            } catch (IOException e) {
                if (running) {
                    System.err.println("接收消息时发生IO错误: " + e.getMessage());
                    handleDisconnect();
                }
                break;
            } catch (ClassNotFoundException e) {
                System.err.println("接收到无效的消息类型: " + e.getMessage());
            }
        }

        System.out.println("消息接收器停止");
    }

    /**
     * 处理接收到的消息
     */
    private void handleMessage(ChatMessage message) {
        try {
            MessageType type = message.getType();

            switch (type) {
                case LOGIN_RESPONSE:
                    handleLoginResponse(message);
                    break;

                case REGISTER_RESPONSE:
                    handleRegisterResponse(message);
                    break;

                case PRIVATE_MESSAGE:
                case GROUP_MESSAGE:
                case SYSTEM_MESSAGE:
                    handleChatMessage(message);
                    break;

                case MESSAGE_DELIVERED:
                    handleMessageDelivered(message);
                    break;

                case MESSAGE_READ:
                    handleMessageRead(message);
                    break;

                case USER_STATUS_CHANGE:
                    handleUserStatusChange(message);
                    break;

                case ONLINE_USERS:
                    handleOnlineUsers(message);
                    break;

                case ROOM_LIST_RESPONSE:
                    handleRoomListResponse(message);
                    break;

                case USER_LIST_RESPONSE:
                    handleUserListResponse(message);
                    break;

                case MESSAGE_HISTORY_RESPONSE:
                    handleMessageHistoryResponse(message);
                    break;

                case HEARTBEAT_RESPONSE:
                    handleHeartbeatResponse(message);
                    break;

                case ERROR_MESSAGE:
                    handleErrorMessage(message);
                    break;

                default:
                    System.out.println("未处理的消息类型: " + type);
            }
        } catch (Exception e) {
            System.err.println("处理消息时发生错误: " + e.getMessage());
        }
    }

    /**
     * 处理登录响应
     */
    private void handleLoginResponse(ChatMessage message) {
        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            System.out.println("登录成功: " + content.substring(8));
        } else {
            System.out.println("登录失败: " + content.substring(6));
        }
        messageHandler.accept(message);
    }

    /**
     * 处理注册响应
     */
    private void handleRegisterResponse(ChatMessage message) {
        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            System.out.println("注册成功: " + content.substring(8));
        } else {
            System.out.println("注册失败: " + content.substring(6));
        }
        messageHandler.accept(message);
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(ChatMessage message) {
        if (message.getType() == MessageType.PRIVATE_MESSAGE) {
            System.out.println("私聊消息 [" + message.getSender() + "]: " + message.getContent());
        } else if (message.getType() == MessageType.GROUP_MESSAGE) {
            System.out.println("群聊消息 [" + message.getRoom() + "] " + message.getSender() + ": " + message.getContent());
        } else if (message.getType() == MessageType.SYSTEM_MESSAGE) {
            System.out.println("系统消息: " + message.getContent());
        }
        messageHandler.accept(message);
    }

    /**
     * 处理消息送达确认
     */
    private void handleMessageDelivered(ChatMessage message) {
        System.out.println("消息状态: " + message.getContent());
        messageHandler.accept(message);
    }

    /**
     * 处理消息已读确认
     */
    private void handleMessageRead(ChatMessage message) {
        System.out.println("消息已读: " + message.getContent());
        messageHandler.accept(message);
    }

    /**
     * 处理用户状态变更
     */
    private void handleUserStatusChange(ChatMessage message) {
        String[] parts = message.getContent().split(":");
        if (parts.length == 2) {
            String username = parts[0];
            String status = parts[1];
            System.out.println("用户状态变更: " + username + " -> " + status);
        }
        messageHandler.accept(message);
    }

    /**
     * 处理在线用户列表
     */
    private void handleOnlineUsers(ChatMessage message) {
        String[] users = message.getContent().split(",");
        System.out.println("在线用户列表 (" + users.length + "人): " + String.join(", ", users));
        messageHandler.accept(message);
    }

    /**
     * 处理聊天室列表响应
     */
    private void handleRoomListResponse(ChatMessage message) {
        String[] rooms = message.getContent().split(";");
        System.out.println("聊天室列表 (" + rooms.length + "个):");
        for (String roomInfo : rooms) {
            if (!roomInfo.isEmpty()) {
                String[] parts = roomInfo.split(",");
                if (parts.length >= 2) {
                    System.out.println("  - " + parts[1] + " (" + parts[0] + ")");
                }
            }
        }
        messageHandler.accept(message);
    }

    /**
     * 处理用户列表响应
     */
    private void handleUserListResponse(ChatMessage message) {
        String[] users = message.getContent().split(",");
        System.out.println("用户列表 (" + users.length + "人): " + String.join(", ", users));
        messageHandler.accept(message);
    }

    /**
     * 处理历史消息响应
     */
    private void handleMessageHistoryResponse(ChatMessage message) {
        String[] messages = message.getContent().split("\\|");
        System.out.println("历史消息 (" + messages.length + "条):");
        for (String msgInfo : messages) {
            if (!msgInfo.isEmpty()) {
                String[] parts = msgInfo.split(":", 3);
                if (parts.length >= 3) {
                    long timestamp = Long.parseLong(parts[2]);
                    String timeStr = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date(timestamp));
                    System.out.println("  [" + timeStr + "] " + parts[0] + ": " + parts[1]);
                }
            }
        }
        messageHandler.accept(message);
    }

    /**
     * 处理心跳响应
     */
    private void handleHeartbeatResponse(ChatMessage message) {
        // 更新心跳时间
        lastHeartbeatTime = System.currentTimeMillis();
    }

    /**
     * 处理错误消息
     */
    private void handleErrorMessage(ChatMessage message) {
        System.err.println("服务器错误: " + message.getContent());
        // 在Swing中显示错误对话框
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null,
                "服务器错误: " + message.getContent(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
        });
        messageHandler.accept(message);
    }

    /**
     * 检查心跳超时
     */
    private void checkHeartbeatTimeout() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHeartbeatTime > HEARTBEAT_TIMEOUT) {
            System.err.println("心跳超时，连接可能已断开");
            handleDisconnect();
        }
    }

    /**
     * 处理连接断开
     */
    private void handleDisconnect() {
        if (running) {
            running = false;
            System.out.println("与服务器断开连接");
            if (disconnectHandler != null) {
                SwingUtilities.invokeLater(disconnectHandler);
            }
        }
    }

    /**
     * 停止接收器
     */
    public void stop() {
        running = false;
        try {
            if (input != null) {
                input.close();
            }
        } catch (IOException e) {
            System.err.println("关闭消息接收器失败: " + e.getMessage());
        }
    }

    /**
     * 检查是否正在运行
     */
    public boolean isRunning() {
        return running;
    }
}