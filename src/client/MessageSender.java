package client;

import exception.NetworkException;
import model.ChatMessage;
import model.MessageType;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * 消息发送器
 * 负责向服务器发送消息
 */
public class MessageSender {
    private final Socket socket;
    private final ObjectOutputStream output;
    private volatile boolean connected;

    public MessageSender(Socket socket) throws IOException {
        this.socket = socket;
        this.output = new ObjectOutputStream(socket.getOutputStream());
        this.output.flush(); // 立即刷新输出流
        this.connected = true;
    }

    /**
     * 发送登录消息
     */
    public void sendLogin(String username, String password) throws NetworkException {
        ChatMessage loginMessage = new ChatMessage();
        loginMessage.setType(MessageType.USER_LOGIN);
        loginMessage.setContent(username + ":" + password);
        sendMessage(loginMessage);
    }

    /**
     * 发送注册消息
     */
    public void sendRegister(String username, String password, String nickname, String email) throws NetworkException {
        StringBuilder content = new StringBuilder();
        content.append(username).append(":").append(password);
        if (nickname != null && !nickname.trim().isEmpty()) {
            content.append(":").append(nickname);
        }
        if (email != null && !email.trim().isEmpty()) {
            content.append(":").append(email);
        }

        ChatMessage registerMessage = new ChatMessage();
        registerMessage.setType(MessageType.USER_REGISTER);
        registerMessage.setContent(content.toString());
        sendMessage(registerMessage);
    }

    /**
     * 发送登出消息
     */
    public void sendLogout() throws NetworkException {
        ChatMessage logoutMessage = new ChatMessage();
        logoutMessage.setType(MessageType.USER_LOGOUT);
        sendMessage(logoutMessage);
    }

    /**
     * 发送私聊消息
     */
    public void sendPrivateMessage(String sender, String receiver, String content) throws NetworkException {
        ChatMessage message = new ChatMessage(sender, receiver, content);
        message.setType(MessageType.PRIVATE_MESSAGE);
        sendMessage(message);
    }

    /**
     * 发送群聊消息
     */
    public void sendGroupMessage(String sender, String roomId, String content) throws NetworkException {
        ChatMessage message = new ChatMessage(sender, roomId, content, true);
        message.setType(MessageType.GROUP_MESSAGE);
        sendMessage(message);
    }

    /**
     * 请求加入聊天室
     */
    public void joinRoom(String roomId) throws NetworkException {
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.JOIN_ROOM);
        message.setContent(roomId);
        sendMessage(message);
    }

    /**
     * 请求离开聊天室
     */
    public void leaveRoom(String roomId) throws NetworkException {
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.LEAVE_ROOM);
        message.setContent(roomId);
        sendMessage(message);
    }

    /**
     * 请求聊天室列表
     */
    public void requestRoomList() throws NetworkException {
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.ROOM_LIST_REQUEST);
        sendMessage(message);
    }

    /**
     * 请求在线用户列表
     */
    public void requestUserList() throws NetworkException {
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.USER_LIST_REQUEST);
        sendMessage(message);
    }

    /**
     * 请求历史消息
     */
    public void requestMessageHistory(String target, boolean isGroupChat, int limit) throws NetworkException {
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.MESSAGE_HISTORY_REQUEST);
        message.setContent(target + ":" + isGroupChat + ":" + limit);
        sendMessage(message);
    }

    /**
     * 发送心跳消息
     */
    public void sendHeartbeat() throws NetworkException {
        ChatMessage heartbeat = new ChatMessage();
        heartbeat.setType(MessageType.HEARTBEAT);
        heartbeat.setContent("ping");
        sendMessage(heartbeat);
    }

    /**
     * 发送消息
     */
    public synchronized void sendMessage(ChatMessage message) throws NetworkException {
        if (!connected || socket.isClosed()) {
            throw new NetworkException(NetworkException.CONNECTION_LOST, "连接已断开");
        }

        try {
            output.writeObject(message);
            output.flush();
        } catch (IOException e) {
            connected = false;
            throw new NetworkException(NetworkException.SEND_FAILED, message.getContent(), e);
        }
    }

    /**
     * 检查连接状态
     */
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }

    /**
     * 关闭发送器
     */
    public void close() {
        connected = false;
        try {
            if (output != null) {
                output.close();
            }
        } catch (IOException e) {
            System.err.println("关闭消息发送器失败: " + e.getMessage());
        }
    }
}