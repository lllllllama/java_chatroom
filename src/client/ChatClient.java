package client;

import exception.NetworkException;
import model.ChatMessage;
import model.MessageType;

import javax.swing.*;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 聊天客户端主类
 * 负责管理客户端的连接、消息收发和状态管理
 */
public class ChatClient {
    private final String serverHost;
    private final int serverPort;

    private Socket socket;
    private MessageSender messageSender;
    private MessageReceiver messageReceiver;
    private Thread receiverThread;

    private volatile boolean connected;
    private volatile boolean loggedIn;
    private String currentUsername;

    // 心跳相关
    private ScheduledExecutorService heartbeatExecutor;
    private static final long HEARTBEAT_INTERVAL = 30; // 30秒

    // 事件监听器
    private ConnectionListener connectionListener;
    private MessageListener messageListener;

    public ChatClient(String serverHost, int serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
        this.connected = false;
        this.loggedIn = false;
        this.heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
    }

    /**
     * 连接到服务器
     */
    public boolean connect() {
        if (connected) {
            System.out.println("已经连接到服务器");
            return true;
        }

        try {
            System.out.println("正在连接服务器 " + serverHost + ":" + serverPort + "...");
            socket = new Socket(serverHost, serverPort);
            socket.setSoTimeout(10000); // 10秒连接超时

            // 创建消息发送器和接收器
            messageSender = new MessageSender(socket);
            messageReceiver = new MessageReceiver(socket, this::handleMessage, this::handleDisconnect);

            // 启动消息接收线程
            receiverThread = new Thread(messageReceiver, "MessageReceiver");
            receiverThread.start();

            connected = true;
            System.out.println("连接服务器成功");

            // 启动心跳
            startHeartbeat();

            // 通知连接监听器
            if (connectionListener != null) {
                connectionListener.onConnected();
            }

            return true;

        } catch (IOException e) {
            System.err.println("连接服务器失败: " + e.getMessage());
            cleanup();
            return false;
        }
    }

    /**
     * 断开连接
     */
    public void disconnect() {
        if (!connected) {
            return;
        }

        System.out.println("正在断开连接...");

        // 发送登出消息
        if (loggedIn && messageSender != null) {
            try {
                messageSender.sendLogout();
            } catch (NetworkException e) {
                System.err.println("发送登出消息失败: " + e.getMessage());
            }
        }

        // 停止心跳
        stopHeartbeat();

        // 清理资源
        cleanup();

        connected = false;
        loggedIn = false;
        currentUsername = null;

        System.out.println("已断开连接");

        // 通知连接监听器
        if (connectionListener != null) {
            connectionListener.onDisconnected();
        }
    }

    /**
     * 用户登录
     */
    public boolean login(String username, String password) {
        if (!connected) {
            System.err.println("未连接到服务器");
            return false;
        }

        if (loggedIn) {
            System.err.println("已经登录");
            return false;
        }

        try {
            System.out.println("正在登录...");
            messageSender.sendLogin(username, password);
            return true;
        } catch (NetworkException e) {
            System.err.println("发送登录请求失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 用户注册
     */
    public boolean register(String username, String password, String nickname, String email) {
        if (!connected) {
            System.err.println("未连接到服务器");
            return false;
        }

        try {
            System.out.println("正在注册...");
            messageSender.sendRegister(username, password, nickname, email);
            return true;
        } catch (NetworkException e) {
            System.err.println("发送注册请求失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 发送私聊消息
     */
    public boolean sendPrivateMessage(String receiver, String content) {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.sendPrivateMessage(currentUsername, receiver, content);
            return true;
        } catch (NetworkException e) {
            System.err.println("发送私聊消息失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 发送群聊消息
     */
    public boolean sendGroupMessage(String roomId, String content) {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.sendGroupMessage(currentUsername, roomId, content);
            return true;
        } catch (NetworkException e) {
            System.err.println("发送群聊消息失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 加入聊天室
     */
    public boolean joinRoom(String roomId) {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.joinRoom(roomId);
            return true;
        } catch (NetworkException e) {
            System.err.println("加入聊天室失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 离开聊天室
     */
    public boolean leaveRoom(String roomId) {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.leaveRoom(roomId);
            return true;
        } catch (NetworkException e) {
            System.err.println("离开聊天室失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 请求聊天室列表
     */
    public boolean requestRoomList() {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.requestRoomList();
            return true;
        } catch (NetworkException e) {
            System.err.println("请求聊天室列表失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 请求在线用户列表
     */
    public boolean requestUserList() {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.requestUserList();
            return true;
        } catch (NetworkException e) {
            System.err.println("请求用户列表失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 请求历史消息
     */
    public boolean requestMessageHistory(String target, boolean isGroupChat, int limit) {
        if (!connected || !loggedIn) {
            System.err.println("未连接或未登录");
            return false;
        }

        try {
            messageSender.requestMessageHistory(target, isGroupChat, limit);
            return true;
        } catch (NetworkException e) {
            System.err.println("请求历史消息失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 启动心跳
     */
    private void startHeartbeat() {
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (connected && messageSender != null) {
                try {
                    messageSender.sendHeartbeat();
                } catch (NetworkException e) {
                    System.err.println("发送心跳失败: " + e.getMessage());
                    handleDisconnect();
                }
            }
        }, HEARTBEAT_INTERVAL, HEARTBEAT_INTERVAL, TimeUnit.SECONDS);
    }

    /**
     * 停止心跳
     */
    private void stopHeartbeat() {
        if (heartbeatExecutor != null && !heartbeatExecutor.isShutdown()) {
            heartbeatExecutor.shutdown();
            try {
                if (!heartbeatExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    heartbeatExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                heartbeatExecutor.shutdownNow();
            }
        }
    }

    /**
     * 处理接收到的消息
     */
    private void handleMessage(ChatMessage message) {
        MessageType type = message.getType();

        switch (type) {
            case LOGIN_RESPONSE:
                handleLoginResponse(message);
                break;

            case REGISTER_RESPONSE:
                handleRegisterResponse(message);
                break;

            default:
                // 其他消息类型直接传递给消息监听器
                if (messageListener != null) {
                    messageListener.onMessageReceived(message);
                }
                break;
        }
    }

    /**
     * 处理登录响应
     */
    private void handleLoginResponse(ChatMessage message) {
        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            loggedIn = true;
            // 这里应该从登录响应中获取用户名，暂时使用发送时的用户名
            System.out.println("登录成功");
        } else {
            System.err.println("登录失败: " + content.substring(6));
        }

        if (messageListener != null) {
            messageListener.onMessageReceived(message);
        }
    }

    /**
     * 处理注册响应
     */
    private void handleRegisterResponse(ChatMessage message) {
        String content = message.getContent();
        if (content.startsWith("SUCCESS:")) {
            System.out.println("注册成功");
        } else {
            System.err.println("注册失败: " + content.substring(6));
        }

        if (messageListener != null) {
            messageListener.onMessageReceived(message);
        }
    }

    /**
     * 处理连接断开
     */
    private void handleDisconnect() {
        if (connected) {
            System.out.println("与服务器断开连接");
            cleanup();
            connected = false;
            loggedIn = false;
            currentUsername = null;

            if (connectionListener != null) {
                connectionListener.onDisconnected();
            }
        }
    }

    /**
     * 清理资源
     */
    private void cleanup() {
        // 停止心跳
        stopHeartbeat();

        // 停止消息接收器
        if (messageReceiver != null) {
            messageReceiver.stop();
        }

        // 关闭消息发送器
        if (messageSender != null) {
            messageSender.close();
        }

        // 关闭socket
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("关闭socket失败: " + e.getMessage());
        }

        // 停止接收线程
        if (receiverThread != null && receiverThread.isAlive()) {
            receiverThread.interrupt();
        }
    }

    // Getters and Setters

    public boolean isConnected() {
        return connected;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    public String getServerHost() {
        return serverHost;
    }

    public int getServerPort() {
        return serverPort;
    }

    // 事件监听器接口

    public interface ConnectionListener {
        void onConnected();
        void onDisconnected();
    }

    public interface MessageListener {
        void onMessageReceived(ChatMessage message);
    }

    public void setConnectionListener(ConnectionListener listener) {
        this.connectionListener = listener;
    }

    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
    }
}