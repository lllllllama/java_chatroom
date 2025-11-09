package server;

import exception.AuthenticationException;
import exception.DatabaseException;
import exception.NetworkException;
import model.ChatMessage;
import model.MessageType;
import model.User;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;

/**
 * 客户端处理器
 * 处理单个客户端的连接和消息
 */
public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final MessageRouter messageRouter;
    private final DatabaseManager databaseManager;

    private ObjectInputStream input;
    private ObjectOutputStream output;
    private String currentUsername;
    private User currentUser;
    private volatile boolean running;

    // 心跳相关
    private long lastHeartbeatTime;
    private static final long HEARTBEAT_TIMEOUT = 300000; // 5分钟
    private static final long HEARTBEAT_INTERVAL = 30000; // 30秒

    public ClientHandler(Socket socket, MessageRouter router, DatabaseManager dbManager) {
        this.clientSocket = socket;
        this.messageRouter = router;
        this.databaseManager = dbManager;
        this.running = false;
        this.lastHeartbeatTime = System.currentTimeMillis();
    }

    @Override
    public void run() {
        running = true;
        System.out.println("客户端连接建立: " + clientSocket.getRemoteSocketAddress());

        try {
            // 初始化流
            initializeStreams();

            // 设置socket超时
            clientSocket.setSoTimeout(5000); // 5秒读取超时

            // 主循环处理消息
            while (running && !clientSocket.isClosed()) {
                try {
                    Object receivedObject = input.readObject();

                    if (receivedObject instanceof ChatMessage) {
                        ChatMessage message = (ChatMessage) receivedObject;
                        handleMessage(message);
                    }

                    // 更新心跳时间
                    lastHeartbeatTime = System.currentTimeMillis();

                } catch (SocketTimeoutException e) {
                    // 检查心跳超时
                    checkHeartbeatTimeout();
                } catch (EOFException e) {
                    System.out.println("客户端 " + currentUsername + " 断开连接");
                    break;
                } catch (ClassNotFoundException e) {
                    System.err.println("接收到无效的消息类型: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("处理客户端 " + currentUsername + " 时发生IO错误: " + e.getMessage());
            }
        } finally {
            cleanup();
        }
    }

    /**
     * 初始化输入输出流
     */
    private void initializeStreams() throws IOException {
        // 注意：先创建输出流，再创建输入流，避免死锁
        output = new ObjectOutputStream(clientSocket.getOutputStream());
        output.flush();

        input = new ObjectInputStream(clientSocket.getInputStream());
    }

    /**
     * 处理接收到的消息
     */
    private void handleMessage(ChatMessage message) {
        try {
            MessageType type = message.getType();

            switch (type) {
                case USER_LOGIN:
                    handleUserLogin(message);
                    break;

                case USER_LOGOUT:
                    handleUserLogout(message);
                    break;

                case USER_REGISTER:
                    handleUserRegister(message);
                    break;

                case PRIVATE_MESSAGE:
                    handlePrivateMessage(message);
                    break;

                case GROUP_MESSAGE:
                    handleGroupMessage(message);
                    break;

                case JOIN_ROOM:
                    handleJoinRoom(message);
                    break;

                case LEAVE_ROOM:
                    handleLeaveRoom(message);
                    break;

                case ROOM_LIST_REQUEST:
                    handleRoomListRequest(message);
                    break;

                case USER_LIST_REQUEST:
                    handleUserListRequest(message);
                    break;

                case MESSAGE_HISTORY_REQUEST:
                    handleMessageHistoryRequest(message);
                    break;

                case HEARTBEAT:
                    handleHeartbeat(message);
                    break;

                default:
                    System.err.println("未处理的消息类型: " + type);
                    sendErrorResponse("不支持的消息类型: " + type);
            }
        } catch (Exception e) {
            System.err.println("处理消息时发生错误: " + e.getMessage());
            sendErrorResponse("处理消息失败: " + e.getMessage());
        }
    }

    /**
     * 处理用户登录
     */
    private void handleUserLogin(ChatMessage message) {
        try {
            String[] credentials = message.getContent().split(":");
            if (credentials.length != 2) {
                sendLoginResponse(false, "登录信息格式错误");
                return;
            }

            String username = credentials[0];
            String password = credentials[1];

            // 验证用户
            currentUser = databaseManager.authenticateUser(username, password);
            currentUsername = username;

            // 检查是否已经在线
            if (messageRouter.isUserOnline(username)) {
                sendLoginResponse(false, "该用户已在其他地方登录");
                return;
            }

            // 用户上线
            messageRouter.userOnline(username, currentUser, this);

            // 发送登录成功响应
            sendLoginResponse(true, "登录成功");

            // 发送在线用户列表
            sendOnlineUsersList();

            System.out.println("用户登录成功: " + username);

        } catch (AuthenticationException e) {
            sendLoginResponse(false, e.getErrorMessage());
            System.err.println("用户登录失败: " + e.getErrorMessage());
        } catch (DatabaseException e) {
            sendLoginResponse(false, "数据库错误，请稍后重试");
            System.err.println("登录时数据库错误: " + e.getMessage());
        }
    }

    /**
     * 处理用户注册
     */
    private void handleUserRegister(ChatMessage message) {
        try {
            String[] userInfo = message.getContent().split(":");
            if (userInfo.length < 3) {
                sendRegisterResponse(false, "注册信息格式错误");
                return;
            }

            String username = userInfo[0];
            String password = userInfo[1];
            String nickname = userInfo.length > 2 ? userInfo[2] : username;
            String email = userInfo.length > 3 ? userInfo[3] : null;

            // 注册用户
            boolean success = databaseManager.registerUser(username, password, nickname, email);
            sendRegisterResponse(success, success ? "注册成功" : "注册失败");

            System.out.println("用户注册: " + username + " - " + (success ? "成功" : "失败"));

        } catch (AuthenticationException | DatabaseException e) {
            sendRegisterResponse(false, e.getErrorMessage());
            System.err.println("用户注册失败: " + e.getErrorMessage());
        }
    }

    /**
     * 处理用户登出
     */
    private void handleUserLogout(ChatMessage message) {
        if (currentUsername != null) {
            messageRouter.userOffline(currentUsername);
            System.out.println("用户登出: " + currentUsername);
        }
        stop();
    }

    /**
     * 处理私聊消息
     */
    private void handlePrivateMessage(ChatMessage message) {
        if (currentUsername == null) {
            sendErrorResponse("请先登录");
            return;
        }

        String receiver = message.getReceiver();
        if (receiver == null || receiver.trim().isEmpty()) {
            sendErrorResponse("接收者不能为空");
            return;
        }

        // 设置发送者
        message.setSender(currentUsername);

        // 路由消息
        messageRouter.routePrivateMessage(message);

        // 发送消息送达确认
        ChatMessage deliveryConfirm = new ChatMessage();
        deliveryConfirm.setType(MessageType.MESSAGE_DELIVERED);
        deliveryConfirm.setSender("server");
        deliveryConfirm.setReceiver(currentUsername);
        deliveryConfirm.setContent("消息已送达" + (messageRouter.isUserOnline(receiver) ? "" : "（对方离线，消息已保存）"));
        sendMessage(deliveryConfirm);
    }

    /**
     * 处理群聊消息
     */
    private void handleGroupMessage(ChatMessage message) {
        if (currentUsername == null) {
            sendErrorResponse("请先登录");
            return;
        }

        String roomId = message.getRoom();
        if (roomId == null || roomId.trim().isEmpty()) {
            sendErrorResponse("聊天室ID不能为空");
            return;
        }

        // 检查用户是否在聊天室中
        if (!messageRouter.getRoomMembers(roomId).contains(currentUsername)) {
            sendErrorResponse("您不在此聊天室中");
            return;
        }

        // 设置发送者
        message.setSender(currentUsername);

        // 路由消息
        messageRouter.routeGroupMessage(message);
    }

    /**
     * 处理加入聊天室
     */
    private void handleJoinRoom(ChatMessage message) {
        if (currentUsername == null) {
            sendErrorResponse("请先登录");
            return;
        }

        String roomId = message.getContent();
        if (roomId == null || roomId.trim().isEmpty()) {
            sendErrorResponse("聊天室ID不能为空");
            return;
        }

        try {
            // 加入聊天室
            boolean success = databaseManager.addUserToRoom(currentUsername, roomId, model.ChatRoom.MemberRole.MEMBER);
            if (success) {
                messageRouter.joinRoom(currentUsername, roomId);
                sendJoinRoomResponse(true, "成功加入聊天室");
            } else {
                sendJoinRoomResponse(false, "加入聊天室失败");
            }
        } catch (DatabaseException e) {
            sendJoinRoomResponse(false, "数据库错误：" + e.getErrorMessage());
        }
    }

    /**
     * 处理离开聊天室
     */
    private void handleLeaveRoom(ChatMessage message) {
        if (currentUsername == null) {
            sendErrorResponse("请先登录");
            return;
        }

        String roomId = message.getContent();
        if (roomId == null || roomId.trim().isEmpty()) {
            sendErrorResponse("聊天室ID不能为空");
            return;
        }

        try {
            // 获取用户ID
            User user = databaseManager.getUserByUsername(currentUsername);
            if (user != null) {
                boolean success = databaseManager.removeUserFromRoom(user.getId(), roomId);
                if (success) {
                    messageRouter.leaveRoom(currentUsername, roomId);
                    sendLeaveRoomResponse(true, "成功离开聊天室");
                } else {
                    sendLeaveRoomResponse(false, "离开聊天室失败");
                }
            }
        } catch (DatabaseException e) {
            sendLeaveRoomResponse(false, "数据库错误：" + e.getErrorMessage());
        }
    }

    /**
     * 处理聊天室列表请求
     */
    private void handleRoomListRequest(ChatMessage message) {
        try {
            java.util.List<model.ChatRoom> rooms = databaseManager.getChatRooms();
            sendRoomListResponse(rooms);
        } catch (DatabaseException e) {
            sendErrorResponse("获取聊天室列表失败：" + e.getErrorMessage());
        }
    }

    /**
     * 处理用户列表请求
     */
    private void handleUserListRequest(ChatMessage message) {
        java.util.List<String> onlineUsers = messageRouter.getOnlineUsers();
        sendUserListResponse(onlineUsers);
    }

    /**
     * 处理历史消息请求
     */
    private void handleMessageHistoryRequest(ChatMessage message) {
        String[] params = message.getContent().split(":");
        if (params.length < 2) {
            sendErrorResponse("历史消息请求格式错误");
            return;
        }

        String target = params[0];
        boolean isGroupChat = Boolean.parseBoolean(params[1]);
        int limit = params.length > 2 ? Integer.parseInt(params[2]) : 50;

        try {
            java.util.List<ChatMessage> history;
            if (isGroupChat) {
                history = messageRouter.getGroupHistory(target, limit);
            } else {
                history = messageRouter.getPrivateHistory(currentUsername, target, limit);
            }
            sendHistoryResponse(history);
        } catch (Exception e) {
            sendErrorResponse("获取历史消息失败：" + e.getErrorMessage());
        }
    }

    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(ChatMessage message) {
        ChatMessage heartbeatResponse = new ChatMessage();
        heartbeatResponse.setType(MessageType.HEARTBEAT_RESPONSE);
        heartbeatResponse.setSender("server");
        heartbeatResponse.setReceiver(currentUsername);
        heartbeatResponse.setContent("pong");
        sendMessage(heartbeatResponse);
    }

    /**
     * 检查心跳超时
     */
    private void checkHeartbeatTimeout() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHeartbeatTime > HEARTBEAT_TIMEOUT) {
            System.out.println("客户端 " + currentUsername + " 心跳超时，断开连接");
            stop();
        }
    }

    // 发送各种响应的方法

    private void sendLoginResponse(boolean success, String message) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.LOGIN_RESPONSE);
        response.setSender("server");
        response.setReceiver(currentUsername);
        response.setContent(success ? "SUCCESS:" + message : "ERROR:" + message);
        sendMessage(response);
    }

    private void sendRegisterResponse(boolean success, String message) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.REGISTER_RESPONSE);
        response.setSender("server");
        response.setContent(success ? "SUCCESS:" + message : "ERROR:" + message);
        sendMessage(response);
    }

    private void sendJoinRoomResponse(boolean success, String message) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.JOIN_ROOM);
        response.setSender("server");
        response.setReceiver(currentUsername);
        response.setContent(success ? "SUCCESS:" + message : "ERROR:" + message);
        sendMessage(response);
    }

    private void sendLeaveRoomResponse(boolean success, String message) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.LEAVE_ROOM);
        response.setSender("server");
        response.setReceiver(currentUsername);
        response.setContent(success ? "SUCCESS:" + message : "ERROR:" + message);
        sendMessage(response);
    }

    private void sendRoomListResponse(java.util.List<model.ChatRoom> rooms) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.ROOM_LIST_RESPONSE);
        response.setSender("server");
        response.setReceiver(currentUsername);

        // 将聊天室列表转换为字符串
        StringBuilder sb = new StringBuilder();
        for (model.ChatRoom room : rooms) {
            if (sb.length() > 0) sb.append(";");
            sb.append(room.getId()).append(",")
              .append(room.getName()).append(",")
              .append(room.getDescription()).append(",")
              .append(room.getMaxMembers()).append(",")
              .append(room.isPrivate());
        }
        response.setContent(sb.toString());
        sendMessage(response);
    }

    private void sendUserListResponse(java.util.List<String> users) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.USER_LIST_RESPONSE);
        response.setSender("server");
        response.setReceiver(currentUsername);
        response.setContent(String.join(",", users));
        sendMessage(response);
    }

    private void sendHistoryResponse(java.util.List<ChatMessage> history) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.MESSAGE_HISTORY_RESPONSE);
        response.setSender("server");
        response.setReceiver(currentUsername);

        // 将历史消息转换为字符串
        StringBuilder sb = new StringBuilder();
        for (ChatMessage msg : history) {
            if (sb.length() > 0) sb.append("|");
            sb.append(msg.getSender()).append(":")
              .append(msg.getContent()).append(":")
              .append(msg.getSendTime().getTime());
        }
        response.setContent(sb.toString());
        sendMessage(response);
    }

    private void sendOnlineUsersList() {
        java.util.List<String> onlineUsers = messageRouter.getOnlineUsers();
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.ONLINE_USERS);
        message.setSender("server");
        message.setReceiver(currentUsername);
        message.setContent(String.join(",", onlineUsers));
        sendMessage(message);
    }

    private void sendErrorResponse(String error) {
        ChatMessage response = new ChatMessage();
        response.setType(MessageType.ERROR_MESSAGE);
        response.setSender("server");
        response.setReceiver(currentUsername);
        response.setContent(error);
        sendMessage(response);
    }

    /**
     * 发送消息给客户端
     */
    public synchronized void sendMessage(ChatMessage message) throws NetworkException {
        if (output != null && !clientSocket.isClosed()) {
            try {
                output.writeObject(message);
                output.flush();
            } catch (IOException e) {
                throw new NetworkException(NetworkException.SEND_FAILED, message.getContent(), e);
            }
        }
    }

    /**
     * 停止客户端处理器
     */
    public void stop() {
        running = false;
        if (currentUsername != null) {
            messageRouter.userOffline(currentUsername);
        }
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("关闭客户端连接失败: " + e.getMessage());
        }
    }

    /**
     * 清理资源
     */
    private void cleanup() {
        running = false;

        // 用户下线
        if (currentUsername != null) {
            messageRouter.userOffline(currentUsername);
        }

        // 关闭流
        try {
            if (input != null) input.close();
            if (output != null) output.close();
        } catch (IOException e) {
            System.err.println("关闭流失败: " + e.getMessage());
        }

        // 关闭socket
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("关闭socket失败: " + e.getMessage());
        }

        System.out.println("客户端处理器已清理: " + currentUsername);
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public boolean isRunning() {
        return running;
    }
}